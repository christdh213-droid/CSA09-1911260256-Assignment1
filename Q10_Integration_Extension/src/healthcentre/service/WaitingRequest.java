package healthcentre.service;

import healthcentre.model.Patient;
import java.time.LocalTime;

/** What a wait-listed patient asked for. Package-private: only AppointmentService needs it. */
class WaitingRequest {
    final Patient patient;
    final LocalTime notBefore;
    final boolean tele;

    WaitingRequest(Patient patient, LocalTime notBefore, boolean tele) {
        this.patient = patient;
        this.notBefore = notBefore;
        this.tele = tele;
    }
}
