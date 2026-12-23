public class EmergencyPatient extends Patient {
    private final int severity;                  // specialised field, 1 (low) to 5 (critical)

    public EmergencyPatient(String id, String name, int age, int severity) {
        super(id, name, age);
        this.severity = severity;
        System.out.println("  2. EmergencyPatient constructor");
    }

    /** Replaces the parent rule: severity alone decides, so age cannot outrank a worse case. */
    @Override
    public int calculatePriority() { return 100 + severity; }

    @Override
    public String describe() { return super.describe() + " severity=" + severity; }
}
