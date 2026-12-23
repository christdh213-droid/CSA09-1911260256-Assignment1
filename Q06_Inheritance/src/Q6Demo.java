import java.time.LocalTime;

public class Q6Demo {
    public static void main(String[] args) {
        System.out.println("Constructor order:");
        Patient w = new WalkInPatient("P101", "Ravi", 34);
        Patient a = new AppointmentPatient("P102", "Asha", 67, LocalTime.of(9, 30));
        Patient e = new EmergencyPatient("P103", "Kumar", 45, 4);
        System.out.println("Inherited and specialised behaviour:");
        System.out.println("  " + w.describe());
        System.out.println("  " + a.describe());
        System.out.println("  " + e.describe());
    }
}
