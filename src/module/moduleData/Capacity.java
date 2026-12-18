package module.moduleData;

public class Capacity {
    private int value;

    public Capacity() {
        this.value = 0;
    }

    public Capacity(int capacity) {
        if (capacity < 0)
            throw new IllegalArgumentException("Capacity mustn't be a negative integer");

        this.value = capacity;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int capacity) {
        if (capacity < 0)
            throw new IllegalArgumentException("Capacity mustn't be a negative integer");

        this.value = capacity;
    }
}
