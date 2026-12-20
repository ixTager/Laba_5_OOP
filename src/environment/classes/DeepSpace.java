package environment.classes;

import environment.Environment;
import environment.EnvironmentAction;
import module.Module;
import strategy.InteractionStrategies;

public class DeepSpace implements Environment {
    private static final double CONSUMPTION_MULTIPLIER = 1.5;
    private static final int DAMAGE_INTERVAL = 3;
    private static final int PERIODIC_DAMAGE = 2;

    @Override
    public String getName() {
        return "Deep Space";
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        return CONSUMPTION_MULTIPLIER;
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        return module != null && action != null;
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (tick < 0)
            throw new IllegalArgumentException("Tick cannot be negative");

        if (tick > 0 && tick % DAMAGE_INTERVAL == 0) {
            InteractionStrategies.forModule(module, PERIODIC_DAMAGE).apply(module);
        }
    }

    @Override
    public int getHazardLevel() {
        return 60;
    }

    @Override
    public double getTemperature() {
        return -270.0;
    }

    @Override
    public double getRadiationLevel() {
        return 5.0;
    }
}
