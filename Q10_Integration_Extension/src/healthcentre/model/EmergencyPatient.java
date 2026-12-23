package healthcentre.model;

public class EmergencyPatient extends Patient {
    private final int severity;

    public EmergencyPatient(String id, String name, int age, String phone, int severity) {
        super(id, name, age, phone);
        if (severity < 1 || severity > 5) {
            throw new IllegalArgumentException("severity must be 1 to 5, got " + severity);
        }
        this.severity = severity;
    }

    /** Severity alone decides; the senior bonus is left out on purpose. */
    @Override
    public int calculatePriority() { return URGENT_FROM + severity; }

    @Override
    public String getCategory() { return "EMERGENCY"; }
}
