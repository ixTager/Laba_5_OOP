package command;

import environment.Environment;
import environment.EnvironmentAction;
import environment.EnvironmentProxy;
import external.ExternalObject;
import log.ILogger;
import log.LogEvent;
import log.impl.logger.NullLogger;
import module.ModuleState;
import module.events.IObserver;
import module.events.ModuleEvent;
import module.types.research.ResearchModule;
import module.types.residential.ResidentialModule;
import serialization.StationMemento;
import station.Station;
import module.Module;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CommandCenter implements IObserver {
    private final Station station;
    private EnvironmentProxy proxy;
    private ILogger logger = new NullLogger();

    private int totalDamage = 0;
    private int damageEvents = 0;
    private int activations = 0;
    private int moduleEnergyConsumed = 0;
    private int stationEnergyConsumed = 0;

    private final Set<Integer> destroyedModuleIds = new LinkedHashSet<>();
    private final List<Module> pendingRemoval = new ArrayList<>();

    public CommandCenter(Station station) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        this.station = station;
    }

    private int durabilityPercent(Module module) {
        int max = module.getDurability().getMaxDurability();

        if (max <= 0) return 0;

        return module.getDurability().getValue() * 100 / max;
    }

    public int getTotalDamage() {
        return totalDamage;
    }

    public int getOxygenLevel() {
        int sum = 0;
        int count = 0;

        for (Module module : station) {
            if (!(module instanceof ResidentialModule)) continue;
            count++;

            if (module.getState() == ModuleState.ON)
                sum += durabilityPercent(module);
        }

        return count == 0 ? -1 : sum / count;
    }

    public String getSafetyStatus() {
        int level = getSafetyLevel();

        if (level >= 70) return "NORMAL";
        if (level >= 40) return "WARNING";
        return "CRITICAL";
    }

    public int getSafetyLevel() {
        int sum = 0;
        int count = 0;

        for (Module module : station) {
            sum += durabilityPercent(module);
            count++;
        }

        return count == 0 ? 100 : sum / count;
    }

    public int getDamageEvents() {
        return damageEvents;
    }

    public int getActivations() {
        return activations;
    }

    public int getModuleEnergyConsumed() {
        return moduleEnergyConsumed;
    }

    public int getStationEnergyConsumed() {
        return stationEnergyConsumed;
    }

    public Set<Integer> getDestroyedModuleIds() {
        return destroyedModuleIds;
    }

    public Station getStation() {
        return station;
    }

    public EnvironmentProxy getProxy() {
        return proxy;
    }

    public void setEnvironment(Environment environment) {
        if (environment == null)
            throw new IllegalArgumentException("Environment cannot be null");

        setEnvironmentProxy(new EnvironmentProxy(environment));
    }

    public void setLogger(ILogger logger) {
        if (logger == null)
            throw new IllegalArgumentException("Logger cannot be null");

        this.logger = logger;
    }

    public void setEnvironmentProxy(EnvironmentProxy proxy) {
        if (proxy == null)
            throw new IllegalArgumentException("Proxy cannot be null");

        this.proxy = proxy;
    }

    public void reportAlert(String message) {
        if (message == null || message.isBlank())
            throw new IllegalArgumentException("Alert message cannot be empty or null");

        logger.log(new LogEvent("ALERT", "STATION", message));
    }

    void restoreStatistics(int totalDamage, int damageEvents, int activations, int moduleEnergyConsumed,
                           int stationEnergyConsumed, Set<Integer> destroyedIds) {
        this.totalDamage = totalDamage;
        this.damageEvents = damageEvents;
        this.activations = activations;
        this.moduleEnergyConsumed = moduleEnergyConsumed;
        this.stationEnergyConsumed = stationEnergyConsumed;

        this.destroyedModuleIds.clear();
        this.destroyedModuleIds.addAll(destroyedIds);
    }

    public void restoreStation(StationMemento memento) {
        station.restore(memento);
        subscribeToModules();

        System.out.println("Station restored");
    }

    public void add(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        station.addModule(module);
        module.subscribe(this);
    }

    public void remove(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        module.unsubscribe(this);
        station.removeById(module.getId());
    }

    public boolean isActionAllowed(Module module, EnvironmentAction action) {
        if (module == null || action == null) return false;
        if (proxy == null)
            throw new IllegalStateException("Environment proxy is not set");

        return proxy.allows(module, action);
    }

    public void applyEnvironment(long tick) {
        if (tick < 0)
            throw new IllegalArgumentException("Tick cannot be negative");

        for (Module module : station) {
            proxy.applyEffect(module, tick);
        }

        flushDestroyed();

        logger.log(new LogEvent(
                "INFO", "STATION", "Environment effects applied at tick " + tick));
    }

    public void consumeEnergyForTick() {
        for (Module module : station) {
            if (module.getState() != ModuleState.ON) continue;

            int base = module.getEnergyConsumption().getValue();
            int effective = (int) Math.ceil(base * proxy.getConsumptionMultiplier(module));

            if (effective == 0) continue;

            if (effective > station.getEnergyReserve()) {
                System.out.println("Not enough station energy for module " + module.getId() +
                        " (needs " + effective + ")");
                continue;
            }

            station.consumeEnergy(effective);
            stationEnergyConsumed += effective;
        }
    }

    public void flushDestroyed() {
        List<Module> toRemove = new ArrayList<>(pendingRemoval);
        pendingRemoval.clear();

        for (Module module : toRemove) {
            remove(module);
        }
    }

    public void printStats() {
        System.out.println("Статистика командного центра\n");
        System.out.println("Окружение: " + proxy.getName());
        System.out.println("Модулей на станции: " + station.getStationSize());
        System.out.println("Энергия станции: " + station.getEnergyReserve());
        System.out.println("Кислород: " + (getOxygenLevel() < 0 ? "н/д (нет жилых модулей)" : getOxygenLevel() + "%"));
        System.out.println("Безопасность: " + getSafetyLevel() + "% (" + getSafetyStatus() + ")");
        System.out.println("Суммарный урон: " + totalDamage + " (событий: " + damageEvents + ")");
        System.out.println("Уничтожено модулей: " + destroyedModuleIds.size() + " " + destroyedModuleIds);
        System.out.println("Активаций: " + activations);
        System.out.println("Энергия, потраченная модулями: " + moduleEnergyConsumed);
        System.out.println("Энергия станции, потраченная за такты: " + stationEnergyConsumed);
        for (Module module : station) {
            System.out.println(
                    "#" + module.getId() + " " + module.getType()
                        + " прочность " + module.getDurability().getValue() + "/" + module.getDurability().getMaxDurability()
                        + ", эффективность " + module.getEfficiency()
                        + ", состояние " + module.getState());
        }
    }

    public boolean conductResearch(Module module, int efficiencyBonus) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException("Efficiency bonus must be positive");
        if (!(module instanceof ResearchModule))
            throw new IllegalArgumentException("Module is not a research module");

        if (!isActionAllowed(module, EnvironmentAction.RESEARCH)) return false;

        module.changeEfficiency(efficiencyBonus);

        logger.log(new LogEvent("INFO", "STATION", "Research completed for module "
                + module.getId() + ", efficiency increased by " + efficiencyBonus));

        System.out.println("Research completed for module " + module.getId()
                + ", efficiency increased by " + efficiencyBonus);

        return true;
    }

    public boolean repairModule(Module module, int amount) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (amount <= 0)
            throw new IllegalArgumentException("Repair amount must be positive");
        if (!isActionAllowed(module, EnvironmentAction.REPAIR))
            return false;

        int current = module.getDurability().getValue();
        int maximum = module.getDurability().getMaxDurability();

        if (current >= maximum) return false;

        int actualRepair = Math.min(amount, maximum - current);

        module.getDurability().repair(actualRepair);

        System.out.println("Module " + module.getId() + " repaired by " + actualRepair);

        return true;
    }

    public void transferEnergy(Module source, Module target, int amount) {
        if (source == null)
            throw new IllegalArgumentException("Source module cannot be null");
        if (target == null)
            throw new IllegalArgumentException("Target module cannot be null");
        if (source == target)
            throw new IllegalArgumentException("Cannot transfer energy to the same module");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        if (!isActionAllowed(source, EnvironmentAction.ENERGY_TRANSFER)
                || !isActionAllowed(target, EnvironmentAction.ENERGY_TRANSFER))
            throw new IllegalStateException("Energy transfer is not allowed");

        source.consumeEnergy(amount);

        try {
            target.addEnergy(amount);
        }
        catch (IllegalArgumentException exception) {
            source.addEnergy(amount);
            throw exception;
        }

        System.out.println("Transferred " + amount + " energy from module "
                + source.getId() + " to module " + target.getId());
    }

    public void subscribeToModules() {
        for (Module module : station) {
            module.subscribe(this);
        }
    }

    public void interact(ExternalObject object, Module module) {
        if (object == null || module == null)
            throw new IllegalArgumentException("Object or module cannot be null");

        object.interact(this, module);
        flushDestroyed();
    }

    @Override
    public void onModuleEvent(ModuleEvent event) {
        System.out.format("Module event: %s, module Id: %d, amount: %d%n",
                event.getType(),
                event.getModuleId(),
                event.getAmount());

        switch (event.getType()) {
            case DAMAGED -> {
                totalDamage += event.getAmount();
                damageEvents++;
            }
            case DESTROYED -> {
                if (destroyedModuleIds.add(event.getModuleId())) {
                    Module module = station.findById(event.getModuleId());
                    if (module != null) pendingRemoval.add(module);
                }
            }
            case ACTIVATED -> activations++;
            case ENERGY_CONSUMED -> moduleEnergyConsumed += event.getAmount();
            case ENERGY_RECEIVED -> {}
            case RESTORED -> System.out.println("Station restored");
        }
    }

    @Override
    public String toString() {
        return "CommandCenter{"
                + "stationModules=" + station.getStationSize()
                + ", stationEnergy=" + station.getEnergyReserve()
                + ", environment='" + (proxy == null ? "не задано" : proxy.getName()) + '\''
                + ", safetyLevel=" + getSafetyLevel()
                + ", safetyStatus='" + getSafetyStatus() + '\''
                + ", oxygenLevel=" + getOxygenLevel()
                + ", totalDamage=" + totalDamage
                + ", damageEvents=" + damageEvents
                + ", activations=" + activations
                + ", moduleEnergyConsumed=" + moduleEnergyConsumed
                + ", stationEnergyConsumed=" + stationEnergyConsumed
                + ", destroyedModuleIds=" + destroyedModuleIds
                + '}';
    }
}
