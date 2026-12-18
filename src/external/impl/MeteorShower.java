package external.impl;

import command.CommandCenter;
import external.ExternalObject;
import module.Module;

public class MeteorShower extends ExternalObject {
    public MeteorShower(int strength) {
        super("Meteor Shower", strength);
    }

    @Override
    public void interact(CommandCenter center, Module module) {
        if (center == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        System.out.println("Meteor Shower affect to station");

        for (Module stationModule : center.getStation()) {
            stationModule.takeDamage(getStrength());
        }
    }
}
