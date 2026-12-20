package environment.classes;

import environment.Environment;
import environment.EnvironmentAction;
import module.Module;
import strategy.InteractionStrategies;

public class AsteroidField implements Environment {
    private static final int DAMAGE_AMOUNT = 2;

    @Override
    public String getName() {
        return "Asteroid Field";
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        return 1.0;
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (action == null)
            throw new IllegalArgumentException("Action cannot be null");

        if (action == EnvironmentAction.RESEARCH) return false;
        return true;
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (tick < 0)
            throw new IllegalArgumentException("Tick cannot be negative");

        InteractionStrategies.forModule(module, DAMAGE_AMOUNT).apply(module);
    }

    @Override
    public int getHazardLevel() {
        return 40;
    }

    @Override
    public double getTemperature() {
        return -100.0;
    }

    @Override
    public double getRadiationLevel() {
        return 1.0;
    }
}
