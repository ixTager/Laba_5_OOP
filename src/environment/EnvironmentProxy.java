package environment;

import module.Module;

public class EnvironmentProxy implements Environment {
    private final Environment environment;

    public EnvironmentProxy(Environment environment) {
        if (environment == null)
            throw new IllegalArgumentException("Environment cannot be null");

        this.environment = environment;
    }

    @Override
    public String getName() {
        return environment.getName();
    }

    @Override
    public int getHazardLevel() {
        return environment.getHazardLevel();
    }

    @Override
    public double getTemperature() {
        return environment.getTemperature();
    }

    @Override
    public double getRadiationLevel() {
        return environment.getRadiationLevel();
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        return environment.getConsumptionMultiplier(module);
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (action == null)
            throw new IllegalArgumentException("Action cannot be null");

        return environment.allows(module, action);
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");
        if (tick < 0)
            throw new IllegalArgumentException("Tick cannot be negative");

        if (!(allows(module, EnvironmentAction.APPLY_EFFECT))) {
            System.out.println("Environment effect denied for module " + module.getId());
            return;
        }

        environment.applyEffect(module, tick);
    }

}