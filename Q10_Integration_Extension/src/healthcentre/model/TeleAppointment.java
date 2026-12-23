package healthcentre.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** A video consultation. It uses a normal doctor slot but costs 75% of the doctor's fee. */
public class TeleAppointment extends Appointment {
    private static final BigDecimal TELE_RATE = new BigDecimal("0.75");

    public TeleAppointment(String id, Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        super(id, patient, doctor, date, time);
        requireSuitable(patient);
    }

    /** Safety rule: an emergency must be seen in person. */
    public static void requireSuitable(Patient patient) {
        if (patient.isUrgent()) {
            throw new IllegalArgumentException("emergency patient " + patient.getName() + " cannot use tele-consultation");
        }
    }

    @Override
    public BigDecimal getConsultationFee() { return super.getConsultationFee().multiply(TELE_RATE); }

    public String getRoomCode() { return "TELE-" + getId(); }

    @Override
    public String toString() { return super.toString() + " by video, room " + getRoomCode(); }
}
