/** Abstract: "a patient" with no category never walks into the centre. */
public abstract class Patient implements QueueEligible, Notifiable {
    private final String name;
    private final String phone;

    protected Patient(String name, String phone) {
        if (!Notifiable.isValidPhone(phone)) {
            throw new IllegalArgumentException("invalid phone number: " + phone);
        }
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }

    @Override
    public String getPhone() { return phone; }
    // calculatePriority() stays abstract: each category must supply it
}
