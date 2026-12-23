package healthcentre.model;

import java.math.BigDecimal;

public class Token {
    public enum Status { WAITING, CALLED }

    private final String number;
    private final Patient patient;
    private final Doctor doctor;
    private final BigDecimal baseFee;
    private Status status = Status.WAITING;

    /** Visit without an appointment. */
    public Token(String number, Patient patient, Doctor doctor) {
        this(number, patient, doctor, doctor.getFee());
    }

    /** Visit that comes from an appointment. */
    public Token(String number, Appointment appointment) {
        this(number, appointment.getPatient(), appointment.getDoctor(), appointment.getConsultationFee());
    }

    private Token(String number, Patient patient, Doctor doctor, BigDecimal baseFee) {
        this.number = number;
        this.patient = patient;
        this.doctor = doctor;
        this.baseFee = baseFee;
    }

    public void call() {
        if (status != Status.WAITING) {
            throw new IllegalStateException("token " + number + " was already called");
        }
        status = Status.CALLED;
    }

    public String getNumber() { return number; }
    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }
    public BigDecimal getBaseFee() { return baseFee; }
    public Status getStatus() { return status; }
}
