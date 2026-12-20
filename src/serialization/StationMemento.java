package serialization;

import serialization.dto.*;

import java.util.List;

public final class StationMemento {
    public static final int CURRENT_VERSION = 1;

    private final List<ModuleData> modulesData;
    private final ResourcesData resourcesData;
    private final StationStateData stateData;
    private final List<ActiveEventData> activeEventsData;
    private final EnvironmentData environmentData;

    private final int version;
    private final String checksum;

    public StationMemento(List<ModuleData> modulesData, ResourcesData resourcesData,
                          StationStateData stateData, List<ActiveEventData> activeEventsData, EnvironmentData environmentData,
                          int version, String checksum) {
        if (modulesData == null || activeEventsData == null)
            throw new IllegalArgumentException("Data lists cannot be null");
        if (version <= 0)
            throw new IllegalArgumentException("Version must be positive");

        this.modulesData = List.copyOf(modulesData);
        this.resourcesData = resourcesData;
        this.stateData = stateData;
        this.activeEventsData = List.copyOf(activeEventsData);
        this.environmentData = environmentData;
        this.version = version;
        this.checksum = checksum;
    }

    public StationMemento withChecksum(String newChecksum) {
        return new StationMemento(modulesData, resourcesData, stateData, activeEventsData,
                environmentData, version, newChecksum);
    }

    public List<ModuleData> getModulesData() {
        return modulesData;
    }

    public ResourcesData getResourcesData() {
        return resourcesData;
    }

    public StationStateData getStateData() {
        return stateData;
    }

    public List<ActiveEventData> getActiveEventsData() {
        return activeEventsData;
    }

    public EnvironmentData getEnvironmentData() {
        return environmentData;
    }

    public int getVersion() {
        return version;
    }

    public String getChecksum() {
        return checksum;
    }
}
