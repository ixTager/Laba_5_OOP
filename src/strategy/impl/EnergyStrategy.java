package strategy.impl;

import module.Module;
import module.types.energyRelated.EnergyModule;
import strategy.InteractionStrategy;

public class EnergyStrategy implements InteractionStrategy {
    private final int strength;

    public EnergyStrategy(int strength) {
        if (strength < 0)
            throw new IllegalArgumentException("Strength must be a positive integer");

        this.strength = strength;
    }

    @Override
    public void apply(Module module) {
        if (!(module instanceof EnergyModule))
            throw new IllegalArgumentException("Module is not a EnergyModule");

        int drained = Math.min(strength, module.getEnergyReserve());
        if (drained > 0) module.consumeEnergy(drained);

        module.takeDamage(strength / 2);
    }
}
