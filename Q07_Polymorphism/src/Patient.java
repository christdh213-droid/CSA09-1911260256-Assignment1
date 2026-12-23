import java.util.Objects;

public abstract class Patient {
    private final String id;
    private final String name;
    private final int age;

    protected Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    public abstract int calculatePriority();

    /** Overload: same name, different parameter list. Chosen by the compiler. */
    public final int calculatePriority(int minutesWaited) {
        return calculatePriority() + minutesWaited / 30;
    }

    /** final: no subclass may change what "senior" means. */
    public final boolean isSenior() { return age >= 60; }
    public String getName() { return name; }

    /** Two objects are the same patient when the ID is the same. */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Patient)) {
            return false;
        }
        return id.equals(((Patient) other).id);
    }

    /** Must use the same field as equals(). */
    @Override
    public final int hashCode() { return Objects.hash(id); }
}
