# Q1 - Problem analysis

The full discussion is in the report. This file is the short version used while coding.

| Class | Kind | Main responsibility |
|---|---|---|
| Person (abstract) | entity | name and phone shared by patients and doctors |
| Patient (abstract) + 3 subclasses | entity | identity, age, arrival category, priority |
| Doctor | entity | specialisation, fee, list of slots |
| Appointment | entity | one patient + one doctor + one date/time |
| Token | entity | place of one visit in the queue |
| Bill | entity | amount due and payment status of one visit |
| FeePolicy + implementations | rule | how a base fee becomes an amount due |
| PatientService, AppointmentService, QueueService, BillingService, SummaryService | service | rules that need more than one object |

## Business rules

- BR1 Patient ID is unique; age is 0 to 120; ID and name are not blank.
- BR2 A token number is unique within one branch on one day.
- BR3 One doctor cannot have two appointments in one slot.
- BR4 One patient cannot have two appointments at the same time, even with different doctors.
- BR5 Emergency (101 to 105) comes before senior (+30), then appointment (20), then walk-in (10).
- BR6 Equal priority is served in token order.
- BR7 No free slot: the patient goes to the doctor's waiting list. A cancelled slot is offered to that list.
- BR8 Exactly one fee policy applies: emergency +Rs 200, senior 20% off, otherwise the standard fee.
- BR9 A bill cannot be negative and cannot be paid twice.
