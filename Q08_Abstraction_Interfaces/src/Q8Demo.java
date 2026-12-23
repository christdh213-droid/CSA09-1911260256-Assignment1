import java.math.BigDecimal;

public class Q8Demo {
    /** Works with any QueueEligible; it does not know that Patient exists. */
    static String label(QueueEligible q) { return q.isUrgent() ? "URGENT" : "normal"; }

    public static void main(String[] args) {
        Patient[] patients = { new WalkInPatient("Ravi", "9876500001"), new EmergencyPatient("Kumar", "9876500003", 4) };
        for (Patient p : patients) {
            System.out.println(p.getName() + " queue: " + label(p));             // seen as QueueEligible
            System.out.println("  " + p.notifyWith("your token is ready"));       // seen as Notifiable
        }
        Payable bill = new Bill(new BigDecimal("300.00"));
        System.out.println("due before payment: " + bill.getAmountDue());
        bill.markPaid();
        System.out.println("due after payment : " + bill.getAmountDue());
        try {
            new WalkInPatient("Divya", "12345");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
