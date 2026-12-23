public class Q7Demo {
    public static void main(String[] args) {
        Patient[] queue = {
            new WalkInPatient("P101", "Ravi", 34),
            new AppointmentPatient("P102", "Asha", 67),
            new EmergencyPatient("P103", "Kumar", 45, 4)
        };
        System.out.println("--- Runtime polymorphism: one call, three results ---");
        for (Patient p : queue) {
            System.out.println(p.getName() + " (" + p.getClass().getSimpleName() + ") -> " + p.calculatePriority());
        }
        System.out.println("--- Overloading: version with a waiting time ---");
        System.out.println("Ravi after 95 minutes -> " + queue[0].calculatePriority(95));

        System.out.println("--- equals() and hashCode() ---");
        Patient again = new AppointmentPatient("P101", "Ravi", 34);
        System.out.println("same object (==)  : " + (queue[0] == again));
        System.out.println("same patient      : " + queue[0].equals(again));
        System.out.println("same hash code    : " + (queue[0].hashCode() == again.hashCode()));
        System.out.println("different patient : " + queue[0].equals(queue[1]));
    }
}
