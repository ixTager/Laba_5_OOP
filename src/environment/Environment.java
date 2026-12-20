package environment;

import module.Module;

public interface Environment {
    String getName();
    double getConsumptionMultiplier(Module module);
    boolean allows(Module module, EnvironmentAction action);
    void applyEffect(Module module, long tick);

    default int getHazardLevel() {
        return 0;
    }

    default double getTemperature() {
        return 0.0;
    }

    default double getRadiationLevel() {
        return 0.0;
    }
}

