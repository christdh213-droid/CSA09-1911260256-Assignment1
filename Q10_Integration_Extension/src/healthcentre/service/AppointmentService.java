package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.Doctor;
import healthcentre.model.Patient;
import healthcentre.model.TeleAppointment;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;

/** Schedule of one branch for one day. Row d of each array belongs to doctors[d]. */
public class AppointmentService {
    private final LocalDate date;
    private Doctor[] doctors = new Doctor[0];
    private Appointment[][] schedule = new Appointment[0][];       // jagged, null = free
    private WaitingRequest[][] waiting = new WaitingRequest[0][];  // jagged
    private int nextId = 1;

    public AppointmentService(LocalDate date) { this.date = date; }

    public void addDoctor(Doctor doctor) {
        for (Doctor d : doctors) {
            if (d.getId().equals(doctor.getId())) {
                throw new IllegalStateException("doctor ID " + doctor.getId() + " already exists");
            }
        }
        int n = doctors.length;
        doctors = Arrays.copyOf(doctors, n + 1);
        schedule = Arrays.copyOf(schedule, n + 1);
        waiting = Arrays.copyOf(waiting, n + 1);
        doctors[n] = doctor;
        schedule[n] = new Appointment[doctor.getSlotCount()];
        waiting[n] = new WaitingRequest[0];
    }

    public Doctor findDoctor(String id) { return doctors[indexOf(id)]; }

    /** Books one exact slot, or throws when it would cause a conflict. */
    public Appointment book(Patient patient, String doctorId, LocalTime time) {
        int d = indexOf(doctorId);
        for (int s = 0; s < schedule[d].length; s++) {
            if (!doctors[d].getSlot(s).equals(time)) {
                continue;
            }
            if (schedule[d][s] != null) {
                throw new IllegalStateException(doctors[d].getName() + " is already booked at " + time);
            }
            if (isBusy(patient, time)) {
                throw new IllegalStateException(patient.getName() + " already has an appointment at " + time);
            }
            return store(patient, d, s, false);
        }
        throw new IllegalArgumentException(doctors[d].getName() + " has no slot at " + time);
    }

    /** Earliest free slot in the department. Returns null after wait-listing the patient. */
    public Appointment bookNextAvailable(Patient patient, String specialisation, LocalTime notBefore) {
        return bookNextAvailable(patient, specialisation, notBefore, false);
    }

    /** Same search for a video consultation when tele is true. */
    public Appointment bookNextAvailable(Patient patient, String specialisation, LocalTime notBefore, boolean tele) {
        if (tele) {
            TeleAppointment.requireSuitable(patient);    // before the waiting list, not only at booking
        }
        int bestD = -1;
        int bestS = -1;
        int firstMatch = -1;
        for (int d = 0; d < doctors.length; d++) {
            if (!doctors[d].getSpecialisation().equalsIgnoreCase(specialisation)) {
                continue;
            }
            if (firstMatch == -1) {
                firstMatch = d;
            }
            for (int s = 0; s < schedule[d].length; s++) {
                LocalTime t = doctors[d].getSlot(s);
                if (t.isBefore(notBefore) || schedule[d][s] != null || isBusy(patient, t)) {
                    continue;
                }
                if (bestD == -1 || t.isBefore(doctors[bestD].getSlot(bestS))) {
                    bestD = d;
                    bestS = s;
                }
                break;
            }
        }
        if (firstMatch == -1) {
            throw new IllegalArgumentException("no doctor has specialisation " + specialisation);
        }
        if (bestD == -1) {
            int n = waiting[firstMatch].length;
            waiting[firstMatch] = Arrays.copyOf(waiting[firstMatch], n + 1);
            waiting[firstMatch][n] = new WaitingRequest(patient, notBefore, tele);
            return null;
        }
        return store(patient, bestD, bestS, tele);
    }

    /** Frees the slot, then offers it to the waiting list. Returns the new appointment or null. */
    public Appointment cancel(String appointmentId) {
        for (int d = 0; d < schedule.length; d++) {
            for (int s = 0; s < schedule[d].length; s++) {
                Appointment a = schedule[d][s];
                if (a != null && a.getId().equals(appointmentId)) {
                    a.cancel();                  // throws if already checked in
                    schedule[d][s] = null;
                    return promote(d, s);
                }
            }
        }
        throw new IllegalArgumentException("no active appointment " + appointmentId);
    }

    /** Finds the active appointment of a patient, or null. */
    public Appointment findByPatient(String patientId) {
        for (Appointment[] row : schedule) {
            for (Appointment a : row) {
                if (a != null && a.getPatient().getId().equals(patientId)) {
                    return a;
                }
            }
        }
        return null;
    }

    public int countBooked() {
        int n = 0;
        for (Appointment[] row : schedule) {
            for (Appointment a : row) {
                if (a != null) {
                    n++;
                }
            }
        }
        return n;
    }

    public int countTele() {
        int n = 0;
        for (Appointment[] row : schedule) {
            for (Appointment a : row) {
                if (a instanceof TeleAppointment) {
                    n++;
                }
            }
        }
        return n;
    }

    public int countWaiting() {
        int n = 0;
        for (WaitingRequest[] row : waiting) {
            n += row.length;
        }
        return n;
    }

    private Appointment promote(int d, int s) {
        LocalTime time = doctors[d].getSlot(s);
        int best = -1;
        for (int i = 0; i < waiting[d].length; i++) {
            WaitingRequest r = waiting[d][i];
            if (time.isBefore(r.notBefore) || isBusy(r.patient, time)) {
                continue;
            }
            if (best == -1 || r.patient.calculatePriority() > waiting[d][best].patient.calculatePriority()) {
                best = i;
            }
        }
        if (best == -1) {
            return null;
        }
        WaitingRequest chosen = waiting[d][best];
        WaitingRequest[] rest = new WaitingRequest[waiting[d].length - 1];
        System.arraycopy(waiting[d], 0, rest, 0, best);
        System.arraycopy(waiting[d], best + 1, rest, best, rest.length - best);
        waiting[d] = rest;
        return store(chosen.patient, d, s, chosen.tele);
    }

    private Appointment store(Patient patient, int d, int s, boolean tele) {
        String id = "A" + nextId++;
        LocalTime time = doctors[d].getSlot(s);
        schedule[d][s] = tele
                ? new TeleAppointment(id, patient, doctors[d], date, time)
                : new Appointment(id, patient, doctors[d], date, time);
        return schedule[d][s];
    }

    private boolean isBusy(Patient patient, LocalTime time) {
        for (Appointment[] row : schedule) {
            for (Appointment a : row) {
                if (a != null && a.getPatient().equals(patient) && a.getTime().equals(time)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int indexOf(String doctorId) {
        for (int d = 0; d < doctors.length; d++) {
            if (doctors[d].getId().equals(doctorId)) {
                return d;
            }
        }
        throw new IllegalArgumentException("no doctor with ID " + doctorId);
    }
}
