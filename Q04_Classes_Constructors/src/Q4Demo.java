import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Q4Demo {
    public static void main(String[] args) {
        Patient ravi = new Patient("P101", "Ravi", 34);                       // 3-argument constructor
        Patient asha = new Patient("P102", "Asha", 67, "9876500002");         // 4-argument constructor
        Doctor meena = new Doctor("D1", "Dr Meena", "General");               // default fee
        Doctor arjun = new Doctor("D2", "Dr Arjun", "Cardiology", new BigDecimal("600.00"));

        Appointment a = new Appointment(asha, arjun, LocalDate.of(2026, 12, 28), LocalTime.of(11, 0));
        Bill b1 = new Bill(a);                                                // amount from the doctor
        Bill b2 = new Bill(ravi, meena.getFee());                             // walk-in, amount given

        System.out.println(ravi.getName() + " phone: " + ravi.getPhone());
        System.out.println(a);
        System.out.println(b1);
        b2.markPaid();
        System.out.println(b2);

        try { new Patient("  ", "Nobody", 20); } catch (IllegalArgumentException e) { System.out.println("Rejected: " + e.getMessage()); }
        try { new Patient("P103", "Kiran", 130); } catch (IllegalArgumentException e) { System.out.println("Rejected: " + e.getMessage()); }
        try { new Doctor("D3", "Dr Latha", "Paediatrics", new BigDecimal("-1")); } catch (IllegalArgumentException e) { System.out.println("Rejected: " + e.getMessage()); }
        try { b2.markPaid(); } catch (IllegalStateException e) { System.out.println("Rejected: " + e.getMessage()); }
    }
}
