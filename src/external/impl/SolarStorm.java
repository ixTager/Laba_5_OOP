package external.impl;

import command.CommandCenter;
import external.ExternalObject;
import module.Module;
import strategy.InteractionStrategies;

public class SolarStorm extends ExternalObject {
    public SolarStorm(int strength) {
        super("Solar Storm", strength);
    }

    @Override
    public void interact(CommandCenter center, Module module) {
        if (center == null)
            throw new NullPointerException("CommandCenter is null");
        if (module == null)
            throw new NullPointerException("Module is null");

        InteractionStrategies.forModule(module, getStrength()).apply(module);

        System.out.println("Solar storm affected module: " + module.getId());
    }
}
