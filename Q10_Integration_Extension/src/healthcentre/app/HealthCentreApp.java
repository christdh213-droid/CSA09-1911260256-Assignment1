package healthcentre.app;

import healthcentre.model.*;
import healthcentre.service.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

/** Reads one command per line from a file and prints the result. A bad line never stops the day. */
public class HealthCentreApp {
    private final PatientService patients = new PatientService();
    private final AppointmentService appointments = new AppointmentService(LocalDate.of(2026, 12, 28));
    private final QueueService queue = new QueueService("MAIN", 100);
    private final SubsidyRegister subsidies = new SubsidyRegister();
    private final BillingService billing = new BillingService(
            new SubsidisedFeePolicy(subsidies), new EmergencyFeePolicy(), new SeniorFeePolicy(), new StandardFeePolicy());

    public static void main(String[] args) throws FileNotFoundException {
        HealthCentreApp app = new HealthCentreApp();
        try (Scanner in = new Scanner(new File(args.length > 0 ? args[0] : "input/day.txt"))) {
            int lineNo = 0;
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                lineNo++;
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    System.out.println(app.execute(line.split("\\|", -1)));
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("REJECTED line " + lineNo + ": a field is missing");
                } catch (NumberFormatException e) {
                    System.out.println("REJECTED line " + lineNo + ": not a number");
                } catch (DateTimeException e) {
                    System.out.println("REJECTED line " + lineNo + ": not a valid time");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("REJECTED line " + lineNo + ": " + e.getMessage());
                }
            }
        }
    }

    private String execute(String[] f) {
        switch (f[0]) {
            case "DOCTOR":
                String[] times = f[6].split(",");
                LocalTime[] slots = new LocalTime[times.length];
                for (int i = 0; i < times.length; i++) {
                    slots[i] = LocalTime.parse(times[i]);
                }
                appointments.addDoctor(new Doctor(f[1], f[2], f[3], f[4], new BigDecimal(f[5]), slots));
                return "Doctor " + f[2] + " added with " + slots.length + " slots";
            case "WALKIN":
                return admit(new WalkInPatient(f[1], f[2], Integer.parseInt(f[3]), f[4]), f[5]);
            case "EMERGENCY":
                return admit(new EmergencyPatient(f[1], f[2], Integer.parseInt(f[3]), f[4], Integer.parseInt(f[6])), f[5]);
            case "APPT":
            case "TELE":
                Patient p = new AppointmentPatient(f[1], f[2], Integer.parseInt(f[3]), f[4]);
                LocalTime notBefore = LocalTime.parse(f[6]);
                patients.register(p);
                Appointment a = appointments.bookNextAvailable(p, f[5], notBefore, f[0].equals("TELE"));
                return a == null ? p.getName() + ": no slot, added to waiting list" : p.notifyWith("booked " + a);
            case "SUBSIDY":
                Patient approved = patients.find(f[1]);
                if (approved == null) {
                    throw new IllegalArgumentException("no patient with ID " + f[1]);
                }
                subsidies.approve(approved);
                return "Subsidy approved for " + approved.getName();
            case "CANCEL":
                Appointment moved = appointments.cancel(activeAppointment(f[1]).getId());
                return "Cancelled for " + f[1]
                        + (moved == null ? "" : "; " + moved.getPatient().notifyWith("slot free, booked " + moved));
            case "CHECKIN":
                Token t = queue.issueToken(activeAppointment(f[1]));
                return "Token " + t.getNumber() + " for " + t.getPatient().getName();
            case "NEXT":
                Doctor doctor = appointments.findDoctor(f[1]);
                Token next = queue.callNext(doctor);
                if (next == null) {
                    return "Nobody is waiting for " + doctor.getName();
                }
                return doctor.getName() + " calls " + next.getPatient().getCategory() + " | bill " + billing.generateBill(next);
            case "PAY":
                Bill bill = billing.find(f[1]);
                if (bill == null) {
                    throw new IllegalArgumentException("no bill for token " + f[1]);
                }
                bill.markPaid();
                return "Paid " + bill;
            case "SUMMARY":
                return "===== DAILY SUMMARY =====\n" + new SummaryService().build(patients, appointments, queue, billing);
            default:
                throw new IllegalArgumentException("unknown command " + f[0]);
        }
    }

    private String admit(Patient patient, String doctorId) {
        Doctor doctor = appointments.findDoctor(doctorId);       // fail before anything is stored
        patients.register(patient);
        Token t = queue.issueToken(patient, doctor);
        return "Token " + t.getNumber() + " for " + patient.getName() + " (priority " + patient.calculatePriority() + ")";
    }

    private Appointment activeAppointment(String patientId) {
        Appointment a = appointments.findByPatient(patientId);
        if (a == null) {
            throw new IllegalArgumentException("no appointment for patient " + patientId);
        }
        return a;
    }
}
