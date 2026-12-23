import java.math.BigDecimal;

public class Bill {
    private final Patient patient;
    private final BigDecimal amount;
    private boolean paid;                        // false until markPaid()

    public Bill(Appointment appointment) {
        this(appointment.getPatient(), appointment.getDoctor().getFee());
    }

    public Bill(Patient patient, BigDecimal amount) {
        if (patient == null || amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("bill needs a patient and an amount of 0 or more");
        }
        this.patient = patient;
        this.amount = amount;
    }

    public void markPaid() {
        if (paid) {
            throw new IllegalStateException("bill is already paid");
        }
        paid = true;
    }

    @Override
    public String toString() {
        return "Bill for " + patient.getName() + ": Rs " + amount + (paid ? " PAID" : " UNPAID");
    }
}
