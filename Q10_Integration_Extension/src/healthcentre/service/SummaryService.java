package healthcentre.service;

/** Builds the end-of-day text. It only reads the other services. */
public class SummaryService {
    public String build(PatientService patients, AppointmentService appointments, QueueService queue, BillingService billing) {
        return "Patients registered : " + patients.getCount()
                + " (walk-in " + patients.countCategory("WALK-IN")
                + ", appointment " + patients.countCategory("APPOINTMENT")
                + ", emergency " + patients.countCategory("EMERGENCY") + ")\n"
                + "Appointments        : " + appointments.countBooked() + " booked ("
                + appointments.countTele() + " tele), "
                + appointments.countWaiting() + " wait-listed\n"
                + "Tokens              : " + queue.getIssuedCount() + " issued, " + queue.countWaiting() + " still waiting\n"
                + "Bills               : " + billing.getCount() + " ("
                + billing.countPolicy(SubsidisedFeePolicy.NAME) + " subsidised), billed Rs " + billing.totalBilled()
                + ", collected Rs " + billing.totalBilled().subtract(billing.totalDue())
                + ", due Rs " + billing.totalDue();
    }
}
