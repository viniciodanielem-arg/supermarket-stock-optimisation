package uk.ac.stmarys.cps5001.supermarket.model;

public enum RequestPriority {

    LOW(1),
    MEDIUM(2),
    HIGH(3),
    URGENT(4);

    private final int weight;

    RequestPriority(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }
}
