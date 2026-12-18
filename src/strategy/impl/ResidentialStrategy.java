package strategy.impl;

import module.Module;
import module.types.residential.ResidentialModule;
import strategy.InteractionStrategy;

public class ResidentialStrategy implements InteractionStrategy {
    private final int strength;

    public ResidentialStrategy(int strength) {
        if (strength < 0)
            throw new IllegalArgumentException("Strength cannot be negative");

        this.strength = strength;
    }

    @Override
    public void apply(Module module) {
        if (!(module instanceof ResidentialModule))
            throw new IllegalArgumentException("Module is not a ResidentialModule");

        module.takeDamage(strength);
    }
}
