package external.impl;

import command.CommandCenter;
import external.ExternalObject;
import module.Module;

public class SpaceAnomaly extends ExternalObject {
    public SpaceAnomaly(int strength) {
        super("Space Anomaly", strength);
    }

    @Override
    public void interact(CommandCenter center, Module module) {
        if (center == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        int change = getStrength();

        module.changeEfficiency(change);

        System.out.println("Space Anomaly changed efficiency of module: " + module.getId() + " by " + change);
    }
}
