import java.time.LocalTime;

public class AppointmentPatient extends Patient {
    private final LocalTime preferredTime;       // specialised field

    public AppointmentPatient(String id, String name, int age, LocalTime preferredTime) {
        super(id, name, age);
        this.preferredTime = preferredTime;
        System.out.println("  2. AppointmentPatient constructor");
    }

    @Override
    public int calculatePriority() { return super.calculatePriority() + 20; }

    @Override
    public String describe() { return super.describe() + " prefers " + preferredTime; }
}
