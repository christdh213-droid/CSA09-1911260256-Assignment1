package healthcentre.test;

import healthcentre.model.*;
import healthcentre.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** 32 checks written for the original requirements. Q10 runs this same file again, unchanged. */
public class BaselineTests {
    static final String PH = "9876500001";
    static final LocalTime T9 = LocalTime.of(9, 0);
    static final LocalTime T930 = LocalTime.of(9, 30);
    static final LocalTime T10 = LocalTime.of(10, 0);

    static Patient walkIn(String id, int age) { return new WalkInPatient(id, "W" + id, age, PH); }
    static Patient appt(String id, int age) { return new AppointmentPatient(id, "A" + id, age, PH); }
    static Doctor doctor(String id, String spec, LocalTime... slots) {
        return new Doctor(id, "Dr " + id, PH, spec, new BigDecimal("300.00"), slots);
    }
    static AppointmentService service(Doctor... doctors) {
        AppointmentService s = new AppointmentService(LocalDate.of(2026, 12, 28));
        for (Doctor d : doctors) {
            s.addDoctor(d);
        }
        return s;
    }
    static BillingService billing() {
        return new BillingService(new EmergencyFeePolicy(), new SeniorFeePolicy(), new StandardFeePolicy());
    }

    public static void main(String[] args) {
        registration();
        appointments();
        queue();
        billingRules();
        Check.finish();
    }

    static void registration() {
        PatientService ps = new PatientService();
        ps.register(walkIn("P1", 34));
        Check.equal("B01", "Normal", "Register a walk-in, then find by ID", "WP1", ps.find("P1").getName());
        Check.rejects("B02", "Invalid", "Register the same ID again", "already registered", () -> ps.register(walkIn("P1", 50)));
        Check.equal("B03", "Boundary", "Age 0 is accepted", 0, walkIn("P2", 0).getAge());
        Check.equal("B04", "Boundary", "Age 120 is accepted", 120, walkIn("P3", 120).getAge());
        Check.rejects("B05", "Invalid", "Age -1", "age must be", () -> walkIn("P4", -1));
        Check.rejects("B06", "Invalid", "Age 121", "age must be", () -> walkIn("P4", 121));
        Check.rejects("B07", "Invalid", "Blank patient ID", "ID must not be blank", () -> walkIn("  ", 20));
        Check.rejects("B08", "Invalid", "Phone 12345", "phone must be", () -> new WalkInPatient("P5", "X", 20, "12345"));
        Patient p = walkIn("P6", 40);
        try {
            p.updateAge(500);
        } catch (IllegalArgumentException e) {
            // expected; the next check is about the state left behind
        }
        Check.equal("B09", "Invalid", "Old age is kept after a rejected update", 40, p.getAge());
        LocalTime[] mine = {T9, T930};
        Doctor d = doctor("D1", "General", mine);
        mine[0] = LocalTime.MIDNIGHT;
        Check.equal("B10", "Boundary", "Changing the caller's array does not change the doctor", T9, d.getSlot(0));
        Check.rejects("B11", "Invalid", "Doctor fee -1", "fee must not be negative", () -> d.changeFee(new BigDecimal("-1")));
    }

    static void appointments() {
        AppointmentService s = service(doctor("D1", "General", T930, T10), doctor("D2", "General", T9));
        Check.equal("B12", "Normal", "Earliest slot across two doctors", T9, s.bookNextAvailable(appt("P1", 30), "General", T9).getTime());
        Check.equal("B13", "Boundary", "notBefore equal to a slot time", T930, s.bookNextAvailable(appt("P2", 30), "General", T930).getTime());
        Check.rejects("B14", "Invalid", "Same doctor, same slot", "already booked", () -> s.book(appt("P3", 30), "D1", T930));
        Check.rejects("B15", "Invalid", "Time that is not a slot", "no slot at", () -> s.book(appt("P3", 30), "D1", LocalTime.of(9, 45)));
        Check.rejects("B16", "Invalid", "Unknown specialisation", "no doctor has", () -> s.bookNextAvailable(appt("P3", 30), "Dental", T9));

        AppointmentService two = service(doctor("D1", "General", T9), doctor("D2", "Cardiology", T9));
        Patient same = appt("P1", 30);
        two.book(same, "D1", T9);
        Check.rejects("B17", "Invalid", "Same patient, same time, other doctor", "already has an appointment", () -> two.book(same, "D2", T9));

        AppointmentService one = service(doctor("D1", "General", T9));
        Appointment first = one.bookNextAvailable(appt("P1", 30), "General", T9);
        Check.equal("B18", "Boundary", "No free slot returns null", null, one.bookNextAvailable(appt("P2", 30), "General", T9));
        one.bookNextAvailable(appt("P3", 70), "General", T9);
        one.bookNextAvailable(appt("P4", 80), "General", T10);
        Check.equal("B19", "Normal", "Three patients on the waiting list", 3, one.countWaiting());
        Appointment promoted = one.cancel(first.getId());
        Check.equal("B20", "Normal", "Cancelled slot goes to the senior who can come at 09:00", "P3", promoted.getPatient().getId());
        promoted.checkIn();
        Check.rejects("B21", "Invalid", "Cancel after check-in", "already CHECKED_IN", () -> one.cancel(promoted.getId()));
    }

    static void queue() {
        Doctor d = doctor("D1", "General", T9);
        Doctor other = doctor("D2", "General", T9);
        QueueService q = new QueueService("MAIN", 5);
        Check.equal("B22", "Boundary", "Empty queue returns null", null, q.callNext(d));
        q.issueToken(walkIn("P1", 59), d);
        q.issueToken(walkIn("P2", 60), d);
        q.issueToken(new EmergencyPatient("P3", "E3", 30, PH, 1), d);
        q.issueToken(walkIn("P4", 25), d);
        Check.rejects("B23", "Invalid", "Second token while still waiting", "already waiting", () -> q.issueToken(walkIn("P1", 59), d));
        q.issueToken(walkIn("P5", 90), other);
        Check.rejects("B24", "Boundary", "Sixth token in a queue of five", "queue is full", () -> q.issueToken(walkIn("P6", 30), d));
        StringBuilder order = new StringBuilder();
        Token t = q.callNext(d);
        while (t != null) {
            order.append(t.getPatient().getId()).append(' ');
            t = q.callNext(d);
        }
        Check.equal("B25", "Normal", "Emergency, senior (60), then token order; other doctor skipped", "P3 P2 P1 P4", order.toString().trim());
        Check.equal("B26", "Normal", "Two branches both start at 001 without a clash", "ADY-001 TAM-001",
                new QueueService("ADY", 5).issueToken(walkIn("P1", 30), d).getNumber() + " "
                + new QueueService("TAM", 5).issueToken(walkIn("P2", 30), d).getNumber());
    }

    static void billingRules() {
        Check.equal("B27", "Normal", "Standard fee on Rs 300", "300.00", billFor(walkIn("P1", 59)).getAmount());
        Check.equal("B28", "Boundary", "Senior fee starts at age 60", "240.00", billFor(walkIn("P2", 60)).getAmount());
        Check.equal("B29", "Normal", "Emergency adds Rs 200, even for a senior", "500.00", billFor(new EmergencyPatient("P3", "E", 70, PH, 5)).getAmount());
        BillingService b = billing();
        Doctor d = doctor("D1", "General", T9);
        Token waitingToken = new QueueService("MAIN", 5).issueToken(walkIn("P1", 30), d);
        Check.rejects("B30", "Invalid", "Bill before the patient is called", "not been called", () -> b.generateBill(waitingToken));
        waitingToken.call();
        Bill bill = b.generateBill(waitingToken);
        Check.rejects("B31", "Invalid", "Second bill for one token", "already billed", () -> b.generateBill(waitingToken));
        bill.markPaid();
        Check.rejects("B32", "Invalid", "Pay the same bill twice", "already paid", bill::markPaid);
    }

    static Bill billFor(Patient p) {
        Doctor d = doctor("D1", "General", T9);
        QueueService q = new QueueService("MAIN", 5);
        q.issueToken(p, d);
        return billing().generateBill(q.callNext(d));
    }
}
