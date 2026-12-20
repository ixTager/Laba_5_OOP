package environment.classes;

import environment.Environment;
import environment.EnvironmentAction;
import module.Module;

public class EarthOrbit implements Environment {
    @Override
    public String getName() {
        return "Earth Orbit";
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        return 1.0;
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        return true;
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
    }

    @Override
    public int getHazardLevel() {
        return 10;
    }

    @Override
    public double getTemperature() {
        return 20.0;
    }

    @Override
    public double getRadiationLevel() {
        return 0.1;
    }
}
