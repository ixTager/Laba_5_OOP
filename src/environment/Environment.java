package environment;

import module.Module;

public interface Environment {
    String getName();
    double getConsumptionMultiplier(Module module);
    boolean allows(Module module, EnvironmentAction action);
    void applyEffect(Module module, long tick);
}

