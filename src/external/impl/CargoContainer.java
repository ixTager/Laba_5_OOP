package external.impl;

import command.CommandCenter;
import external.ExternalObject;
import module.Module;

public class CargoContainer extends ExternalObject {
    public CargoContainer(int energyAmount) {
        super("Cargo Container", energyAmount);
    }

    @Override
    public void interact(CommandCenter center, Module module) {
        if (center == null)
            throw new IllegalArgumentException("Center is null");
        if (module == null)
            throw new IllegalArgumentException("Module is null");

        center.getStation().addEnergy(getStrength());

        System.out.println("Cargo container delivered: " + getStrength() + " energy");
    }

}
