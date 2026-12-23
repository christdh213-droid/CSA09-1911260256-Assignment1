public class Patient {
    public static final int SENIOR_AGE = 60;     // same rule for every patient
    private static int registeredCount = 0;      // belongs to the class

    private final String name;                   // belongs to each object

    public Patient(String name) {
        this.name = name;
        registeredCount++;
    }

    /** A static method has no "this", so it cannot read name. */
    public static int getRegisteredCount() { return registeredCount; }
    public String getName() { return name; }
}
