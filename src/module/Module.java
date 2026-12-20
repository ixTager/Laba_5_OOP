package module;

import log.ILogger;
import log.LogEvent;
import log.impl.logger.NullLogger;
import module.events.IObservable;
import module.events.IObserver;
import module.events.ModuleEvent;
import module.events.ModuleEventType;
import module.fabric.AdvancedModuleFactory;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;
import module.moduleData.Capacity;
import module.moduleData.Durability;
import module.moduleData.EnergyConsumption;
import module.types.energyRelated.EnergyModule;
import module.types.energyRelated.impl.SolarModule;
import module.types.research.ResearchModule;
import module.types.research.impl.BiologyLab;
import module.types.residential.ResidentialModule;
import serialization.dto.ModuleData;

import java.util.ArrayList;
import java.util.List;

public abstract class Module implements IObservable {
    private int id;
    private String name;
    private int efficiency;
    private int energyReserve;
    private ModuleState state;
    private Durability durability;
    private EnergyConsumption energyConsumption;
    private Capacity capacity;

    private final List<IObserver> IObservers = new ArrayList<>();
    private ILogger logger = new NullLogger();

    private static int nextId = 0;
    private final static int MAX_EFFICIENCY = 100;

    public Module(int efficiency, String name) {
        if (!checkValidEfficiency(efficiency))
            throw new IllegalArgumentException("Invalid efficiency");

        this.id = ++nextId;
        this.name = name;
        this.efficiency = efficiency;
        this.energyReserve = 0;
        this.state = ModuleState.ON;
        this.durability = new Durability();
        this.energyConsumption = new EnergyConsumption();
        this.capacity = new Capacity();
    }

    public Module(int efficiency, String name, ModuleState state, Durability durability,
                  EnergyConsumption energyConsumption, Capacity capacity) {
        if (!checkValidEfficiency(efficiency)) throw new IllegalArgumentException("Invalid efficiency");

        this.id = ++nextId;
        this.name = name;
        this.efficiency = efficiency;
        this.energyReserve = 0;
        this.state = state;
        this.durability = new Durability(durability.getValue());
        this.energyConsumption = new EnergyConsumption(energyConsumption.getValue());
        this.capacity = new Capacity(capacity.getValue());
    }

    public Module(Module module) {
        this.id = ++nextId;
        this.name = module.name;
        this.efficiency = module.efficiency;
        this.energyReserve = module.energyReserve;
        this.state = module.state;
        this.durability = new Durability(module.durability.getValue());
        this.energyConsumption = new EnergyConsumption(module.energyConsumption.getValue());
        this.capacity = new Capacity(module.capacity.getValue());
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getEfficiency() {
        return this.efficiency;
    }

    public ModuleState getState() {
        return this.state;
    }

    public Durability getDurability() {
        return this.durability;
    }

    public EnergyConsumption getEnergyConsumption() {
        return this.energyConsumption;
    }

    public Capacity getCapacity() {
        return this.capacity;
    }

    public int getEnergyReserve() {
        return energyReserve;
    }

    public void setLogger(ILogger logger) {
        if (logger == null)
            throw new IllegalArgumentException("Logger cannot be null");

        this.logger = logger;
    }

    private void log(String level, String message) {
        logger.log(new LogEvent(level, "MODULE:" + getType(), message));
    }

    private static Module createModule(String type) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be null or blank");

        StandardModuleFactory standardModuleFactory = new StandardModuleFactory();
        AdvancedModuleFactory advancedModuleFactory = new AdvancedModuleFactory();

        switch (type) {
            case "SolarModule":
                return standardModuleFactory.createEnergyModule();
            case "ReactorModule":
                return advancedModuleFactory.createEnergyModule();
            case "BiologyLab":
                return standardModuleFactory.createResearchModule("BiologyLab");
            case "PhysicsLab":
                return advancedModuleFactory.createResearchModule("PhysicsLab");
            case "CrewCabin":
                return standardModuleFactory.createResidentialModule();
            case "MedicalCabin":
                return advancedModuleFactory.createResidentialModule();
            default:
                throw new IllegalArgumentException("Unknown module type: " + type);
        }
    }

    void restoreId(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("Module ID must be positive");

        this.id = id;
        nextId = Math.max(nextId, id);
    }

    void restoreDurability(int value, int maxDurability) {
        this.durability = new Durability(value, maxDurability);
    }

    public static Module restoreFromData(ModuleData data) {
        if (data == null)
            throw new IllegalArgumentException("Module data cannot be null");

        Module module = createModule(data.getType());

        if (!module.checkValidEfficiency(data.getEfficiency()))
            throw new IllegalArgumentException("Invalid efficiency in saved data");

        module.restoreId(data.getId());
        module.setName(data.getName());
        module.efficiency = data.getEfficiency();
        module.restoreDurability(data.getHealth(), data.getMaxHealth());
        module.setState(data.isActive() ? ModuleState.ON : ModuleState.OFF);
        module.getCapacity().setValue(data.getCapacity());
        module.getEnergyConsumption().setValue(data.getEnergyConsumption());

        if (data.getEnergyReserve() > module.getCapacity().getValue())
            throw new IllegalArgumentException("Saved module energy exceeds capacity");

        module.energyReserve = data.getEnergyReserve();

        return module;
    }

    public boolean checkValidEfficiency(int efficiency) {
        return efficiency >= 0 && efficiency <= MAX_EFFICIENCY;
    }

    public void addEnergy(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
        if ((energyReserve + amount) > capacity.getValue())
            throw new IllegalArgumentException("Module energy capacity exceeded");

        energyReserve += amount;
        log("INFO", "Energy received: " + amount + ", current reserve: " + energyReserve);
        emitEvent(ModuleEventType.ENERGY_RECEIVED, amount);
    }

    public void consumeEnergy(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
        if (amount > energyReserve)
            throw new IllegalArgumentException("Not enough module energy");

        energyReserve -= amount;
        log("INFO", "Energy consumed: " + amount + ", current reserve: " + energyReserve);
        emitEvent(ModuleEventType.ENERGY_CONSUMED, amount);
    }

    public abstract Module clone();

    public abstract String getType();

    public void activate() {
        if (this.state != ModuleState.ON) {
            this.state = ModuleState.ON;
            log("INFO", "Module activated: " + getName());
            emitEvent(ModuleEventType.ACTIVATED, 0);
        }
    }

    public void deactivate() {
        if (this.state != ModuleState.OFF) {
            this.state = ModuleState.OFF;
            log("INFO", "Module deactivated: " + getName());
        }
    }

    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Module name cannot be blank");

        this.name = name.trim();
    }

    public void takeDamage(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Damage cannot be negative");
        if (amount == 0 || durability.getValue() == 0)
            return;

        int actualDamage = Math.min(amount, durability.getValue());
        durability.decrease(actualDamage);
        emitEvent(ModuleEventType.DAMAGED, actualDamage);

        if (durability.getValue() == 0)
            emitEvent(ModuleEventType.DESTROYED, actualDamage);
    }

    public void changeEfficiency(int delta) {
        int newEfficiency = efficiency + delta;

        if (newEfficiency < 0)
            throw new IllegalArgumentException("Efficiency cannot be negative");

        efficiency = newEfficiency;
    }

    public void setState(ModuleState state) {
        if (state == null) throw new IllegalArgumentException("ModuleState cannot be null");
        this.state = state;
    }

    protected void emitEvent(ModuleEventType type, int damage) {
        ModuleEvent event = new ModuleEvent(type, this.getId(), damage);
        notifyObservers(event);
    }

    @Override
    public void subscribe(IObserver observer) {
        if (observer != null && !IObservers.contains(observer)) {
            IObservers.add(observer);
        }
    }

    @Override
    public void unsubscribe(IObserver observer) {
        IObservers.remove(observer);
    }

    @Override
    public void notifyObservers(ModuleEvent event) {
        for (IObserver IObserver : new ArrayList<>(IObservers)) {
            IObserver.onModuleEvent(event);
        }
    }

    @Override
    public String toString() {
        return "Module{"
                + "id=" + id
                + ", type='" + getType() + '\''
                + ", name='" + name + '\''
                + ", state=" + state
                + ", efficiency=" + efficiency
                + ", durability=" + durability.getValue()
                + "/" + durability.getMaxDurability()
                + ", energy=" + energyReserve
                + "/" + capacity.getValue()
                + '}';
    }
}
