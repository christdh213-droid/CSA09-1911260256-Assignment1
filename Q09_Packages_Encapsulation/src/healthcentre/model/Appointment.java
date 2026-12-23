package healthcentre.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    public enum Status { BOOKED, CHECKED_IN, CANCELLED }

    private final String id;
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDate date;
    private final LocalTime time;
    private Status status = Status.BOOKED;

    public Appointment(String id, Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        if (id == null || patient == null || doctor == null || date == null || time == null) {
            throw new IllegalArgumentException("appointment is missing a required value");
        }
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
    }

    public void checkIn() { move(Status.CHECKED_IN); }
    public void cancel() { move(Status.CANCELLED); }

    /** Only BOOKED may change, so a cancelled or used appointment cannot come back. */
    private void move(Status next) {
        if (status != Status.BOOKED) {
            throw new IllegalStateException("appointment " + id + " is already " + status);
        }
        status = next;
    }

    /** Fee before any policy. A different kind of appointment may override this. */
    public BigDecimal getConsultationFee() { return doctor.getFee(); }

    public final String getId() { return id; }
    public final Patient getPatient() { return patient; }
    public final Doctor getDoctor() { return doctor; }
    public final LocalTime getTime() { return time; }
    public final Status getStatus() { return status; }

    @Override
    public String toString() {
        return id + " " + patient.getName() + " with " + doctor.getName() + " on " + date + " at " + time;
    }
}
