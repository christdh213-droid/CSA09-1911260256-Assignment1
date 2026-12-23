package healthcentre.service;

import healthcentre.model.Appointment;
import healthcentre.model.Doctor;
import healthcentre.model.Patient;
import healthcentre.model.Token;

/** Token queue of one branch for one day. The counter is an instance field, not static. */
public class QueueService {
    private final String branchCode;
    private final Token[] tokens;
    private int count;

    public QueueService(String branchCode, int capacity) {
        if (branchCode == null || branchCode.trim().isEmpty() || capacity < 1) {
            throw new IllegalArgumentException("branch code and a capacity of 1 or more are required");
        }
        this.branchCode = branchCode.trim();
        this.tokens = new Token[capacity];
    }

    /** Walk-in or emergency visit. */
    public Token issueToken(Patient patient, Doctor doctor) {
        checkCanIssue(patient);
        return add(new Token(nextNumber(), patient, doctor));
    }

    /** Appointment visit: also checks the appointment in. */
    public Token issueToken(Appointment appointment) {
        checkCanIssue(appointment.getPatient());
        appointment.checkIn();
        return add(new Token(nextNumber(), appointment));
    }

    /** Highest priority first, earlier token on a tie. Returns null when nobody waits for the doctor. */
    public Token callNext(Doctor doctor) {
        Token best = null;
        for (int i = 0; i < count; i++) {
            Token t = tokens[i];
            if (t.getStatus() != Token.Status.WAITING || t.getDoctor() != doctor) {
                continue;
            }
            if (best == null || t.getPatient().calculatePriority() > best.getPatient().calculatePriority()) {
                best = t;
            }
        }
        if (best != null) {
            best.call();
        }
        return best;
    }

    public int getIssuedCount() { return count; }

    public int countWaiting() {
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (tokens[i].getStatus() == Token.Status.WAITING) {
                n++;
            }
        }
        return n;
    }

    private void checkCanIssue(Patient patient) {
        if (count == tokens.length) {
            throw new IllegalStateException("queue is full (" + tokens.length + " tokens)");
        }
        for (int i = 0; i < count; i++) {
            if (tokens[i].getPatient().equals(patient) && tokens[i].getStatus() == Token.Status.WAITING) {
                throw new IllegalStateException(patient.getName() + " is already waiting with " + tokens[i].getNumber());
            }
        }
    }

    private String nextNumber() { return String.format("%s-%03d", branchCode, count + 1); }

    private Token add(Token token) {
        tokens[count++] = token;
        return token;
    }
}
