package station;

import java.time.Instant;
import java.util.*;

import log.ILogger;
import log.impl.logger.NullLogger;
import module.Module;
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

    public StationMemento createMemento() {
        List<ModuleData> modulesData = new ArrayList<>();

        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);

            modulesData.add(new ModuleData(module.getId(), module.getType(), module.getName(),
                    module.getEfficiency(), module.getEnergyReserve(), module.getState(),
                    module.getDurability().getValue(), module.getDurability().getMaxDurability(),
                    module.getEnergyConsumption().getValue(), module.getCapacity().getValue(),
                    i));
        }

        ResourcesData resourcesData = new ResourcesData(energyReserve, -1, 0);

        StationStateData stateData = new StationStateData(maxModules, modules.size(), 0,
                0, 0, 0, 0, Set.of(),
                Instant.now());

        return new StationMemento(modulesData, resourcesData, stateData, List.<ActiveEventData>of(),
                null, 1, null);
    }

    public void restore(StationMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("Memento cannot be null");
        }

        if (memento.getVersion() != 1) {
            throw new IllegalArgumentException("Unsupported memento version");
        }

        if (memento.getResourcesData() == null || memento.getStateData() == null) {
            throw new IllegalArgumentException("Memento does not contain station data");
        }

        StationStateData stateData = memento.getStateData();
        ResourcesData resourcesData = memento.getResourcesData();

        if (stateData.currentModules() != memento.getModulesData().size()) {
            throw new IllegalArgumentException("Module count does not match saved data");
        }

        List<Module> restoredModules = new ArrayList<>();

        for (ModuleData moduleData : memento.getModulesData()) {
            restoredModules.add(Module.restoreFromData(moduleData));
        }

        restoredModules.sort(
                Comparator.comparingInt(module ->
                        memento.getModulesData().stream()
                                .filter(data -> data.getId() == module.getId())
                                .findFirst()
                                .orElseThrow()
                                .position()
                )
        );

        if (restoredModules.size() > stateData.maxModules())
            throw new IllegalArgumentException("Saved module count exceeds maximum");

        this.modules = restoredModules;
        this.maxModules = stateData.maxModules();
        this.energyReserve = resourcesData.stationEnergy();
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
