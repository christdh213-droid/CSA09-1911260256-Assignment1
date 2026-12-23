public class AppointmentPatient extends Patient {
    public AppointmentPatient(String id, String name, int age) { super(id, name, age); }

    @Override
    public int calculatePriority() { return isSenior() ? 50 : 20; }
}
