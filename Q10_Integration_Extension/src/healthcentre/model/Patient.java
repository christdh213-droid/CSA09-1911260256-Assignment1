package healthcentre.model;

public abstract class Patient extends Person implements QueueEligible {
    public static final int MAX_AGE = 120;
    public static final int SENIOR_AGE = 60;
    private int age;

    protected Patient(String id, String name, int age, String phone) {
        super(id, name, phone);
        updateAge(age);
    }

    /** Controlled update used by the constructor too, so the rule exists once. */
    public final void updateAge(int newAge) {
        if (newAge < 0 || newAge > MAX_AGE) {
            throw new IllegalArgumentException("age must be 0 to " + MAX_AGE + ", got " + newAge);
        }
        this.age = newAge;
    }

    public final int getAge() { return age; }
    public final boolean isSenior() { return age >= SENIOR_AGE; }

    /** Senior bonus; categories add their own score. */
    @Override
    public int calculatePriority() { return isSenior() ? 30 : 0; }

    public abstract String getCategory();

    @Override
    public final boolean equals(Object other) {
        return this == other || (other instanceof Patient && getId().equals(((Patient) other).getId()));
    }

    @Override
    public final int hashCode() { return getId().hashCode(); }
}
