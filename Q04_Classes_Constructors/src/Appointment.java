import java.time.LocalDate;
import java.time.LocalTime;

/** Association: refers to a Patient and a Doctor that exist on their own. */
public class Appointment {
    private final Patient patient;
    private final Doctor doctor;
    private final LocalDate date;
    private final LocalTime time;

    public Appointment(Patient patient, Doctor doctor, LocalDate date, LocalTime time) {
        if (patient == null || doctor == null || date == null || time == null) {
            throw new IllegalArgumentException("patient, doctor, date and time are all required");
        }
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
    }

    public Patient getPatient() { return patient; }
    public Doctor getDoctor() { return doctor; }

    @Override
    public String toString() {
        return patient.getName() + " with " + doctor.getName() + " on " + date + " at " + time;
    }
}
