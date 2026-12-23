public abstract class Patient {
    public static final int SENIOR_AGE = 60;
    private final String id;
    private final String name;
    private final int age;

    protected Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
        System.out.println("  1. Patient constructor for " + name);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public final boolean isSenior() { return age >= SENIOR_AGE; }

    /** Rule shared by all non-emergency patients; subclasses add to it with super. */
    public int calculatePriority() { return isSenior() ? 30 : 0; }

    public String describe() { return id + " " + name + " priority=" + calculatePriority(); }
}
