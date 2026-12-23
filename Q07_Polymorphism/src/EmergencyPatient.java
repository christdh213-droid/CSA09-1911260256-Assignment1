public class EmergencyPatient extends Patient {
    private final int severity;

    public EmergencyPatient(String id, String name, int age, int severity) {
        super(id, name, age);
        this.severity = severity;
    }

    @Override
    public int calculatePriority() { return 100 + severity; }
}
