package mediator;

import command.CommandCenter;
import log.ILogger;
import log.LogEvent;
import log.impl.logger.NullLogger;
import module.Module;
import module.events.ModuleEvent;
import module.fabric.ModuleFactory;
import module.types.energyRelated.EnergyModule;
import serialization.StationMemento;
import station.Station;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DefaultStationMediator implements StationMediator {
    private final Station station;
    private final ILogger logger;
    private final CommandCenter commandCenter;
    private final ModuleFactory moduleFactory;
    private int damageNotifications = 0;

    public DefaultStationMediator(Station station, CommandCenter commandCenter, ModuleFactory moduleFactory) {
        this(station, commandCenter, moduleFactory, new NullLogger());
    }

    public DefaultStationMediator(Station station, CommandCenter commandCenter,
                                  ModuleFactory moduleFactory, ILogger logger) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (commandCenter == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (moduleFactory == null)
            throw new IllegalArgumentException("ModuleFactory cannot be null");
        if (logger == null)
            throw new IllegalArgumentException("Logger cannot be null");
        if (commandCenter.getStation() != station)
            throw new IllegalArgumentException("CommandCenter must use the same Station");

        this.station = station;
        this.commandCenter = commandCenter;
        this.moduleFactory = moduleFactory;
        this.logger = logger;
        this.commandCenter.setLogger(logger);
        this.station.setLogger(logger);

        attachModules();
        this.station.addRestoreListener(this::attachModules);
    }

    private void attachModules() {
        for (Module module : station) {
            module.setLogger(logger);
            module.subscribe(this);
        }
    }

    private void log(String level, String message) {
        logger.log(new LogEvent(level, "MEDIATOR", message));
    }

    private String printModuleStat(Module module, int index) {
        return
                "Index: " + index
                        + ", ID: " + module.getId()
                        + ", Type: " + module.getType()
                        + ", Name: " + module.getName()
                        + ", State: " + module.getState()
                        + ", Efficiency: " + module.getEfficiency()
                        + ", Durability: " + module.getDurability().getValue()
                        + ", Energy: " + module.getEnergyReserve()
                        + "/" + module.getCapacity().getValue();
    }

    private void handleDamage(ModuleEvent event) {
        Module module = station.findById(event.getModuleId());

        if (module == null) return;

        damageNotifications++;

        commandCenter.reportAlert("Module damaged: " + module.getName() + " (ID: " + module.getId()
                + "), damage: " + event.getAmount());

        log("WARNING", "Module damaged: " + module.getName()
                + " (ID: " + module.getId()
                + "), damage: " + event.getAmount()
                + ", durability: " + module.getDurability().getValue()
                + "/" + module.getDurability().getMaxDurability());

        if (module instanceof EnergyModule || module.getDurability().getValue() == 0)
            return;

        int capacity = module.getCapacity().getValue();
        int free = capacity - module.getEnergyReserve();
        int amount = Math.min(Math.max(1, capacity / 4), free);

        if (amount > 0)
            supplyEnergy(module, amount);
    }

    private void handleDestroyed(ModuleEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        Module module = station.findById(event.getModuleId());

        String message = "Module destroyed: ID " + event.getModuleId()
                + (module != null ? ", name: " + module.getName() : "");

        commandCenter.reportAlert(message);
        log("ERROR", message);

        if (module != null)
            module.unsubscribe(this);
    }

    private boolean supplyEnergy(Module target, int amount) {
        if (target == null)
            throw new IllegalArgumentException("Target cannot be null");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        int free = target.getCapacity().getValue() - target.getEnergyReserve();

        if (amount > free) {
            log("WARNING", "Module #" + target.getId()
                    + " cannot accept " + amount
                    + " energy (free capacity: " + free + ")");
            return false;
        }

        for (Module source : station) {
            if (source == target || !(source instanceof EnergyModule)) continue;
            if (source.getEnergyReserve() < amount) continue;

            commandCenter.transferEnergy(source, target, amount);

            log("INFO", "Module #" + target.getId()
                    + " received " + amount
                    + " energy from module #" + source.getId());
            return true;
        }

        if (station.getEnergyReserve() >= amount) {
            station.consumeEnergy(amount);
            target.addEnergy(amount);

            log("INFO", "Module #" + target.getId()
                    + " received " + amount + " energy from station reserve");
            return true;
        }

        log("WARNING", "No available energy for module #" + target.getId());
        return false;
    }

    @Override
    public Module findModule(int moduleIndex) {
        List<Module> modules = getModules();

        if (moduleIndex < 0 || moduleIndex >= modules.size())
            throw new IllegalArgumentException("Invalid module index: " + moduleIndex);

        return modules.get(moduleIndex);
    }

    @Override
    public void activateModule(int moduleIndex) {
        Module module = findModule(moduleIndex);
        module.activate();

        log("INFO", "Module activated: " + module.getName()
                + " (ID: " + module.getId() + ")");
    }

    @Override
    public void deactivateModule(int moduleIndex) {
        Module module = findModule(moduleIndex);
        module.deactivate();

        log("INFO", "Module deactivated: " + module.getName()
                + " (ID: " + module.getId() + ")");
    }

    @Override
    public void moveModule(int fromIndex, int toIndex) {
        station.moveModule(fromIndex, toIndex);

        log("INFO", "Module moved from position "
                + fromIndex + " to position " + toIndex);
    }

    @Override
    public boolean repairModule(int moduleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Repair amount must be positive");

        Module module = findModule(moduleIndex);

        boolean repaired = commandCenter.repairModule(module, amount);

        if (repaired) {
            log("INFO", "Module repaired: " + module.getName()
                    + " (ID: " + module.getId()
                    + "), amount: " + amount);
        }
        else {
            log("WARNING", "Module repair failed: " + module.getName()
                    + " (ID: " + module.getId() + ")");
        }

        return repaired;
    }

    @Override
    public boolean distributeEnergy(int moduleIndex, int percent) {
        if (percent < 1 || percent > 100)
            throw new IllegalArgumentException("Percent must be between 1 and 100");

        Module target = findModule(moduleIndex);

        int capacity = target.getCapacity().getValue();
        int amount = (int) ((long) capacity * percent / 100);

        if (amount <= 0) {
            log("WARNING", "Energy distribution failed: calculated amount is zero");
            return false;
        }

        if (station.getEnergyReserve() < amount) {
            log("WARNING", "Energy distribution failed: insufficient station reserve");
            return false;
        }

        int freeCapacity = capacity - target.getEnergyReserve();

        if (amount > freeCapacity) {
            log("WARNING", "Energy distribution failed: insufficient module capacity");
            return false;
        }

        station.consumeEnergy(amount);
        target.addEnergy(amount);

        log("INFO", "Energy distributed to module: " + target.getName()
                + " (ID: " + target.getId()
                + "), amount: " + amount);

        return true;
    }

    @Override
    public void transferEnergy(int fromModuleIndex, int toModuleIndex, int amount) {
        Module source = findModule(fromModuleIndex);
        Module target = findModule(toModuleIndex);

        commandCenter.transferEnergy(source, target, amount);

        log("INFO", "Energy transferred from "
                + source.getName() + " to " + target.getName()
                + ", amount: " + amount);
    }

    @Override
    public boolean requestEnergy(int moduleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Energy amount must be positive");

        Module module = findModule(moduleIndex);

        boolean success = supplyEnergy(module, amount);

        if (success) {
            log("INFO", "Energy supplied to module: "
                    + module.getName() + " (ID: " + module.getId()
                    + "), amount: " + amount);
        }
        else {
            log("WARNING", "Energy request failed for module: "
                    + module.getName() + " (ID: " + module.getId()
                    + "), amount: " + amount);
        }

        return success;
    }

    @Override
    public boolean conductResearch(int moduleIndex, int efficiencyBonus) {
        Module module = findModule(moduleIndex);

        boolean success = commandCenter.conductResearch(module, efficiencyBonus);

        if (success) {
            log("INFO", "Research completed in module: "
                    + module.getName() + " (ID: " + module.getId()
                    + "), efficiency bonus: " + efficiencyBonus);
        }
        else {
            log("WARNING", "Research failed in module: "
                    + module.getName() + " (ID: " + module.getId() + ")");
        }

        return success;
    }

    @Override
    public StationMemento createMemento() {
        return commandCenter.createMemento();
    }

    @Override
    public void restore(StationMemento memento) {
        commandCenter.restoreStation(memento);
    }

    @Override
    public void triggerEvent(String type, int strength, long duration, int moduleIndex) {
        commandCenter.triggerEvent(type, strength, duration, moduleIndex);
        log("INFO", "Event triggered: " + type + ", module index " + moduleIndex);
    }

    @Override
    public Module buildModule(String type, String name) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be empty");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Module name cannot be empty");

        String templateString = type.trim().toLowerCase();

        Module module;

        switch (templateString) {
            case "crew":
            case "residential":
                module = moduleFactory.createResidentialModule();
                break;

            case "solar":
            case "energy":
                module = moduleFactory.createEnergyModule();
                break;

            case "biology":
            case "research":
                module = moduleFactory.createResearchModule("biologyLab");
                break;

            default:
                throw new IllegalArgumentException("Unknown module type: " + type);
        }

        module.setName(name);
        module.setLogger(logger);
        commandCenter.add(module);
        module.subscribe(this);

        log("INFO", "Module built: " + module.getName()
                + " (ID: " + module.getId()
                + "), type: " + module.getType());

        return module;
    }

    @Override
    public List<Module> getModules() {
        List<Module> result = new ArrayList<>();

        for (Module module : station) {
            result.add(module);
        }

        return List.copyOf(result);
    }

    @Override
    public String getStatus(Integer moduleIndex) {
        int index = 0;

        if (moduleIndex != null)
            return printModuleStat(findModule(moduleIndex), moduleIndex);

        StringBuilder result = new StringBuilder();

        result.append("Station status\n");
        result.append("Modules: ").append(station.getStationSize()).append("\n");

        result.append("Energy reserve: ").append(station.getEnergyReserve()).append("\n");

        int oxygen = commandCenter.getOxygenLevel();
        result.append("Oxygen: ").append(oxygen < 0 ? "(no residential modules)" : oxygen + "%").append("\n");
        result.append("Safety: ").append(commandCenter.getSafetyLevel())
                .append("% (").append(commandCenter.getSafetyStatus()).append(")\n");

        for (Module module : station) {
            result.append(printModuleStat(module, index)).append("\n");
            index++;
        }

        return result.toString();
    }

    @Override
    public void applyEnvironment(long tick) {
        commandCenter.applyEnvironment(tick);
    }

    @Override
    public void consumeEnergyForTick() {
        commandCenter.consumeEnergyForTick();
    }

    @Override
    public int getDamageNotifications() {
        return damageNotifications;
    }

    @Override
    public void damageModule(int moduleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Damage amount must be positive");

        Module module = findModule(moduleIndex);
        module.takeDamage(amount);

        log("WARNING", "Module damaged: index=" + moduleIndex
                + ", amount=" + amount);
    }

    @Override
    public void onModuleEvent(ModuleEvent event) {
        switch (event.getType()) {
            case DAMAGED -> handleDamage(event);
            case DESTROYED -> handleDestroyed(event);
            default -> { }
        }
    }
}