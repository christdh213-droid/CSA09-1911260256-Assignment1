package healthcentre.test;

import healthcentre.model.*;
import healthcentre.service.*;
import java.math.BigDecimal;
import java.time.LocalTime;

/** 16 checks for tele-consultation and the subsidised fee. */
public class ExtensionTests {
    static final LocalTime T9 = LocalTime.of(9, 0);
    static final LocalTime T930 = LocalTime.of(9, 30);

    public static void main(String[] args) {
        booking();
        fees();
        Check.finish();
    }

    static void booking() {
        AppointmentService s = BaselineTests.service(BaselineTests.doctor("D1", "General", T9, T930));
        Appointment tele = s.bookNextAvailable(BaselineTests.appt("P1", 30), "General", T9, true);
        Check.equal("E01", "Normal", "Tele booking takes the next free slot", T9, tele.getTime());
        Check.equal("E02", "Normal", "The object is a TeleAppointment with a room code", "TELE-A1", ((TeleAppointment) tele).getRoomCode());
        Check.rejects("E03", "Invalid", "In-person booking in a slot used by tele", "already booked", () -> s.book(BaselineTests.appt("P2", 30), "D1", T9));
        Check.equal("E04", "Normal", "Old three-argument call still books in person", false,
                s.bookNextAvailable(BaselineTests.appt("P2", 30), "General", T9) instanceof TeleAppointment);
        Patient urgent = new EmergencyPatient("P3", "E3", 40, BaselineTests.PH, 5);
        Check.rejects("E05", "Invalid", "Emergency patient asks for tele when the day is full", "cannot use tele", () -> s.bookNextAvailable(urgent, "General", T9, true));
        Check.equal("E06", "Invalid", "The rejected emergency was not wait-listed", 0, s.countWaiting());
        s.bookNextAvailable(BaselineTests.appt("P4", 30), "General", T9, true);
        Appointment promoted = s.cancel(tele.getId());
        Check.equal("E07", "Boundary", "Wait-listed tele patient is still tele after promotion", true, promoted instanceof TeleAppointment);
        Check.equal("E08", "Normal", "One tele appointment is active", 1, s.countTele());
    }

    static void fees() {
        SubsidyRegister reg = new SubsidyRegister();
        Patient poor = BaselineTests.appt("P1", 30);
        Patient poorSenior = BaselineTests.appt("P2", 70);
        Patient poorUrgent = new EmergencyPatient("P3", "E3", 40, BaselineTests.PH, 3);
        reg.approve(poor);
        reg.approve(poorSenior);
        reg.approve(poorUrgent);
        Check.equal("E09", "Normal", "Tele, standard patient: 300 x 0.75", "225.00", fee(reg, BaselineTests.appt("P9", 30), "300.00", true));
        Check.equal("E10", "Normal", "Tele, senior: 300 x 0.75 x 0.80", "180.00", fee(reg, BaselineTests.appt("P8", 60), "300.00", true));
        Check.equal("E11", "Normal", "In person, subsidised: 300 x 0.50", "150.00", fee(reg, poor, "300.00", false));
        Check.equal("E12", "Normal", "Tele, subsidised: 300 x 0.75 x 0.50", "112.50", fee(reg, poor, "300.00", true));
        Check.equal("E13", "Boundary", "Subsidised senior gets one concession, not two", "150.00", fee(reg, poorSenior, "300.00", false));
        Check.equal("E14", "Boundary", "Rounded once, at the end: 99.99 x 0.75 x 0.50 = 37.49625", "37.50", fee(reg, poor, "99.99", true));
        Check.equal("E15", "Boundary", "Subsidised emergency pays half and no surcharge", "150.00", fee(reg, poorUrgent, "300.00", false));
        Check.rejects("E16", "Invalid", "Approve the same patient twice", "already approved", () -> reg.approve(poor));
    }

    static BigDecimal fee(SubsidyRegister reg, Patient p, String doctorFee, boolean tele) {
        Doctor d = BaselineTests.doctor("D1", "General", T9);
        d.changeFee(new BigDecimal(doctorFee));
        AppointmentService s = BaselineTests.service(d);
        QueueService q = new QueueService("MAIN", 5);
        q.issueToken(s.bookNextAvailable(p, "General", T9, tele));
        BillingService b = new BillingService(new SubsidisedFeePolicy(reg), new EmergencyFeePolicy(),
                new SeniorFeePolicy(), new StandardFeePolicy());
        return b.generateBill(q.callNext(d)).getAmount();
    }
}
