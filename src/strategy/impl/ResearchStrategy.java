package strategy.impl;

import module.Module;
import module.types.research.ResearchModule;
import strategy.InteractionStrategy;

public class ResearchStrategy implements InteractionStrategy {
    private final int strength;

    public ResearchStrategy(int strength) {
        if (strength < 0)
            throw new IllegalArgumentException("Strength cannot be negative");

        this.strength = strength;
    }

    @Override
    public void apply(Module module) {
        if (!(module instanceof ResearchModule))
            throw new IllegalArgumentException("Module is not a ResearchModule");

        int loss = Math.min(strength, module.getEfficiency());
        if (loss > 0) module.changeEfficiency(-loss);

        module.takeDamage(strength / 2);
    }
}
