package ca.uregina.library.model;

/**
 * A library member. Only the data needed to run loans is stored:
 * ID, name and email (constraint C6, data minimization).
 * Money is stored in cents (long) to avoid floating-point rounding errors.
 */
public class Member {

    private final int id;
    private final String name;
    private final String email;
    private boolean active;
    private long fineBalanceCents;

    /** Creates a new active member with no fines. */
    public Member(int id, String name, String email) {
        this(id, name, email, true, 0);
    }

    /** Creates a member with a given status and balance; used when loading saved data. */
    public Member(int id, String name, String email, boolean active, long fineBalanceCents) {
        if (id <= 0) {
            throw new IllegalArgumentException("Member ID must be positive");
        }
        String checkedEmail = Validation.requireText(email, "Email");
        if (!checkedEmail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email address is not valid");
        }
        if (fineBalanceCents < 0) {
            throw new IllegalArgumentException("Fine balance cannot be negative");
        }
        this.id = id;
        this.name = Validation.requireText(name, "Name");
        this.email = checkedEmail;
        this.active = active;
        this.fineBalanceCents = fineBalanceCents;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public boolean isActive() { return active; }
    public long getFineBalanceCents() { return fineBalanceCents; }

    /** Deactivates the account so the member can no longer borrow (R4). */
    public void deactivate() { active = false; }

    /** Adds a charge (overdue fine or lost-book fee) to the member's balance. */
    public void addCharge(long cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Charge cannot be negative");
        }
        fineBalanceCents += cents;
    }

    /**
     * Records a payment towards the member's fines.
     *
     * @throws IllegalArgumentException if the amount is zero, negative or more than owed
     */
    public void pay(long cents) {
        if (cents <= 0) {
            throw new IllegalArgumentException("Payment must be more than $0.00");
        }
        if (cents > fineBalanceCents) {
            throw new IllegalArgumentException("Payment is more than the amount owed ("
                    + Money.format(fineBalanceCents) + ")");
        }
        fineBalanceCents -= cents;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " <" + email + ">" + (active ? "" : " [INACTIVE]")
                + " owes " + Money.format(fineBalanceCents);
    }
}
