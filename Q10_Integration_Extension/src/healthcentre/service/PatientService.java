package healthcentre.service;

import healthcentre.model.Patient;
import java.util.Arrays;

public class PatientService {
    private Patient[] patients = new Patient[4];
    private int count;

    public void register(Patient patient) {
        if (find(patient.getId()) != null) {
            throw new IllegalStateException("patient ID " + patient.getId() + " is already registered");
        }
        if (count == patients.length) {
            patients = Arrays.copyOf(patients, count * 2);
        }
        patients[count++] = patient;
    }

    /** Returns null when the ID is unknown. */
    public Patient find(String id) {
        for (int i = 0; i < count; i++) {
            if (patients[i].getId().equals(id)) {
                return patients[i];
            }
        }
        return null;
    }

    public int getCount() { return count; }

    public int countCategory(String category) {
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (patients[i].getCategory().equals(category)) {
                n++;
            }
        }
        return n;
    }
}
