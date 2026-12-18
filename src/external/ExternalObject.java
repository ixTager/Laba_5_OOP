package external;

import command.CommandCenter;
import module.Module;

public abstract class ExternalObject {
    private final String type;
    private final int strength;

    public ExternalObject(String type, int strength) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Type cannot be null or blank");

        if (strength < 0)
            throw new IllegalArgumentException("Strength cannot be negative");

        this.type = type;
        this.strength = strength;
    }

    public String getType() {
        return type;
    }

    public int getStrength() {
        return strength;
    }

    public abstract void interact(CommandCenter center, Module module);
}