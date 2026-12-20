package station;

import java.time.Instant;
import java.util.*;

import log.ILogger;
import log.impl.logger.NullLogger;
import module.Module;
import module.ModuleState;
import serialization.StationMemento;
import serialization.dto.ActiveEventData;
import serialization.dto.ModuleData;
import serialization.dto.ResourcesData;
import serialization.dto.StationStateData;

public class Station implements Iterable<Module> {
    private int maxModules;
    private int energyReserve = 0;
    private List<Module> modules;

    private ILogger logger = new NullLogger();

    private final List<Runnable> restoreListeners = new ArrayList<>();

    public Station() {
        this.maxModules = 1;
        this.modules = new ArrayList<>();
    }

    public Station(int maxCountModules) {
        if (maxCountModules <= 0)
            throw new IllegalArgumentException("Max count of modules must be greater than 0");

        this.maxModules = maxCountModules;
        this.modules = new ArrayList<>();
    }

    public Station(Station station) {
        if (station == null)
            throw new IllegalArgumentException("Station object is null");
        if (this == station)
            throw new IllegalArgumentException("Station already exists");

        this.energyReserve = station.energyReserve;
        this.maxModules = station.maxModules;
        this.modules = new ArrayList<>();
        if (station.modules != null) {
            for (Module module : station.modules) {
                this.modules.add(module.clone());
            }
        }
        else this.modules = new ArrayList<>();
    }

    public int getStationSize() {
        return modules.size();
    }

    public int getEnergyReserve() {
        return energyReserve;
    }

    public void setLogger(ILogger logger) {
        if (logger == null)
            throw new IllegalArgumentException("Logger cannot be null");

        this.logger = logger;
    }

    void restoreEnergyReserve(int energy) {
        if (energy < 0)
            throw new IllegalArgumentException("Energy cannot be negative");

        this.energyReserve = energy;
    }

    public Module findById(int id) {
        for (Module module : modules) {
            if (module.getId() == id) return module;
        }
        return null;
    }

    public void addModule(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (modules.contains(module))
            throw new IllegalArgumentException("Module is already in the station");
        if (modules.size() >= maxModules)
            throw new IllegalArgumentException("Maximum number of modules exceeded");

        modules.add(module);
    }

    public void addEnergy(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Energy amount cannot be negative");
        }

        energyReserve += amount;
    }

    public void consumeEnergy(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Energy amount cannot be negative");

        if (amount > energyReserve)
            throw new IllegalArgumentException("Not enough energy");

        energyReserve -= amount;
    }

    public void removeByIndex(int index) {
        if (index < 0 || index >= modules.size())
            throw new IllegalArgumentException("Incorrect index");

        modules.remove(index);
    }

    public void removeById(int id) {
        try{
            Module foundedModule = findById(id);
            if (foundedModule != null) {
                modules.remove(foundedModule);
            }
        }
        catch (IndexOutOfBoundsException e){
            throw new IllegalArgumentException("Index is out of range");
        }
    }

    public void transferFrom(Station station) {
        if (station == null)
            throw new NullPointerException("Station cannot be null");

        if (this == station)
            throw new IllegalArgumentException("Cannot transfer from a station to itself");
        else if (modules.size() + station.modules.size() > maxModules)
            throw new IllegalArgumentException("Max modules exceeded");

        modules.addAll(station.modules);

        station.modules.clear();
    }

    public void moveModule(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= modules.size())
            throw new IllegalArgumentException("Source index is out of range");
        if (toIndex < 0 || toIndex >= modules.size())
            throw new IllegalArgumentException("Destination index is out of range");

        if (fromIndex == toIndex) {
            return;
        }

        Module module = modules.remove(fromIndex);
        modules.add(toIndex, module);
    }

    public StationIterator getIterator() {
        return new StationIterator(modules);
    }

    public void sortByEfficiency() {
        modules.sort(Comparator.comparingInt(Module::getEfficiency));
    }

    public void addRestoreListener(Runnable listener) {
        if (listener == null)
            throw new IllegalArgumentException("Listener cannot be null");

        restoreListeners.add(listener);
    }

    public void notifyObservers() {
        for (Runnable listener : new ArrayList<>(restoreListeners)) {
            listener.run();
        }
    }

    public StationMemento createMemento() {
        List<ModuleData> modulesData = new ArrayList<>();

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            String name = module.getName();

            if (name == null || name.isBlank())
                name = module.getClass().getSimpleName();

            modulesData.add(new ModuleData(module.getId(), name, module.getClass().getSimpleName(),
                    module.getDurability().getValue(), module.getDurability().getMaxDurability(),
                    module.getState() == ModuleState.ON, i, module.getEfficiency(),
                    module.getCapacity().getValue(), module.getEnergyReserve(),
                    module.getEnergyConsumption().getValue()));
        }

        ResourcesData resourcesData = new ResourcesData(energyReserve, 0, 0, 0, 0);

        StationStateData stateData = new StationStateData(maxModules, modules.size(), -1, Instant.now());

        return new StationMemento(modulesData, resourcesData, stateData, List.<ActiveEventData>of(), null,
                StationMemento.CURRENT_VERSION, null);
    }

    public void restore(StationMemento memento) {
        if (memento == null)
            throw new IllegalArgumentException("Memento cannot be null");

        if (memento.getVersion() != StationMemento.CURRENT_VERSION)
            throw new IllegalArgumentException("Unsupported memento version");

        if (memento.getResourcesData() == null || memento.getStateData() == null)
            throw new IllegalArgumentException("Memento does not contain station data");

        StationStateData stateData = memento.getStateData();
        ResourcesData resourcesData = memento.getResourcesData();

        if (stateData.currentModules() != memento.getModulesData().size())
            throw new IllegalArgumentException("Module count does not match saved data");

        if (memento.getModulesData().size() > stateData.maxModules())
            throw new IllegalArgumentException("Saved module count exceeds maximum");

        List<ModuleData> sortedData = new ArrayList<>(memento.getModulesData());
        sortedData.sort(Comparator.comparingInt(ModuleData::getPositionIndex));

        Set<Integer> ids = new HashSet<>();

        for (int i = 0; i < sortedData.size(); i++) {
            ModuleData data = sortedData.get(i);

            if (data.getPositionIndex() != i)
                throw new IllegalArgumentException("Module positions must be unique and contiguous");
            if (!ids.add(data.getId()))
                throw new IllegalArgumentException("Duplicate module ID in saved data: " + data.getId());
        }

        for (ActiveEventData event : memento.getActiveEventsData()) {
            if (event.affectedModuleIndex() >= sortedData.size())
                throw new IllegalArgumentException("Active event refers to a missing module");
        }

        List<Module> restoredModules = new ArrayList<>();

        for (ModuleData moduleData : sortedData) {
            restoredModules.add(Module.restoreFromData(moduleData));
        }

        this.modules = restoredModules;
        this.maxModules = stateData.maxModules();
        this.energyReserve = resourcesData.energy();

        notifyObservers();
    }

    @Override
    public Iterator<Module> iterator() {
        return new StationIterator(modules);
    }


    @Override
    public String toString() {
        return "Station{"
                + "modules=" + modules
                + ", moduleCount=" + modules.size()
                + ", maxModules=" + maxModules
                + ", energyReserve=" + energyReserve
                + '}';
    }

}