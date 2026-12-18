package module.moduleData;

public class Durability {
    private int value;
    private int maxDurability;

    public Durability() {
        this.value = 1;
        this.maxDurability = 1;
    }

    public Durability(int durability) {
        if (durability <= 0)
            throw new IllegalArgumentException("Durability must be a positive integer");

        this.value = durability;
        this.maxDurability = durability;
    }

    public Durability(int value, int maxDurability) {
        if (maxDurability <= 0 || value < 0 || value > maxDurability)
            throw new IllegalArgumentException("Invalid durability values");

        this.value = value;
        this.maxDurability = maxDurability;
    }

    public int getValue() {
        return value;
    }

    public int getMaxDurability() {
        return maxDurability;
    }

    public void setValue(int durability) {
        if (durability > maxDurability)
            throw new IllegalArgumentException("Durability cannot be greater than maxDurability");
        if (durability < 0)
            throw new IllegalArgumentException("Durability cannot be negative");

        this.value = durability;

    }

    public void decrease(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
        if ((value - amount) < 0)
            throw new IllegalArgumentException("Value cannot be negative");

        this.value -= amount;
    }

    public void repair(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
        else if ((this.value + amount) > maxDurability)
            throw new IllegalArgumentException("Max durability exceeded");

        this.value += amount;
    }
}
