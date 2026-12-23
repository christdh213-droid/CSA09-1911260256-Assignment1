package healthcentre.service;

import healthcentre.model.Patient;
import java.util.Arrays;

/** Patients approved for the subsidy. Approval can change, so it is not a field of Patient. */
public class SubsidyRegister {
    private String[] approvedIds = new String[0];

    public void approve(Patient patient) {
        if (isApproved(patient)) {
            throw new IllegalStateException(patient.getName() + " is already approved for the subsidy");
        }
        approvedIds = Arrays.copyOf(approvedIds, approvedIds.length + 1);
        approvedIds[approvedIds.length - 1] = patient.getId();
    }

    public boolean isApproved(Patient patient) {
        for (String id : approvedIds) {
            if (id.equals(patient.getId())) {
                return true;
            }
        }
        return false;
    }
}
