package studio.domain;

/** The balance is private so that no other class can overdraw it. */
public class Customer {
    private final String name;
    private int balanceCents;

    public Customer(String name, int balanceCents) {
        this.name = name;
        this.balanceCents = balanceCents;
    }

    public boolean charge(int cents) {
        if (cents < 0 || cents > balanceCents) return false;
        balanceCents -= cents;
        return true;
    }

    public void refund(int cents) {
        if (cents < 0) throw new IllegalArgumentException("refund cannot be negative");
        balanceCents += cents;
    }

    public String name() { return name; }

    public int balanceCents() { return balanceCents; }
}
