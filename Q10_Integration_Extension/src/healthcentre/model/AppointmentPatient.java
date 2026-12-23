package healthcentre.model;

public class AppointmentPatient extends Patient {
    public AppointmentPatient(String id, String name, int age, String phone) { super(id, name, age, phone); }

    @Override
    public int calculatePriority() { return super.calculatePriority() + 20; }

    @Override
    public String getCategory() { return "APPOINTMENT"; }
}
