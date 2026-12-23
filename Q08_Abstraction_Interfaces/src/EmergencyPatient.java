public class EmergencyPatient extends Patient {
    private final int severity;

    public EmergencyPatient(String name, String phone, int severity) {
        super(name, phone);
        this.severity = severity;
    }

    @Override
    public int calculatePriority() { return 100 + severity; }
}
