package healthcentre.model;

/** Identity and contact data shared by patients and doctors. */
public abstract class Person implements Notifiable {
    private final String id;
    private final String name;
    private String phone;

    protected Person(String id, String name, String phone) {
        this.id = requireText(id, "ID");
        this.name = requireText(name, "name");
        changePhone(phone);
    }

    /** Controlled update: the old number stays if the new one is invalid. */
    public final void changePhone(String newPhone) {
        if (!Notifiable.isValidPhone(newPhone)) {
            throw new IllegalArgumentException("phone must be 10 digits starting with 6-9: " + newPhone);
        }
        this.phone = newPhone;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public final String getId() { return id; }
    public final String getName() { return name; }

    @Override
    public final String getPhone() { return phone; }
}
