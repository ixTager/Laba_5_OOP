package strategy;

import module.Module;
import module.types.energyRelated.EnergyModule;
import module.types.research.ResearchModule;
import module.types.residential.ResidentialModule;
import strategy.impl.EnergyStrategy;
import strategy.impl.ResearchStrategy;
import strategy.impl.ResidentialStrategy;

public final class InteractionStrategies {
    private InteractionStrategies() {}

    public static InteractionStrategy forModule(Module module, int strength) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        if (module instanceof ResidentialModule) return new ResidentialStrategy(strength);
        if (module instanceof EnergyModule) return new EnergyStrategy(strength);
        if (module instanceof ResearchModule) return new ResearchStrategy(strength);

        throw new IllegalArgumentException("Unknown module category");
    }
}
