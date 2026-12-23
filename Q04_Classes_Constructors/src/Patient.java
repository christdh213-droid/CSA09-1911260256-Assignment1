public class Patient extends Person {
    private final int age;
    private final String phone;

    /** Patient without a phone number. Delegates to the full constructor. */
    public Patient(String id, String name, int age) {
        this(id, name, age, "not given");
    }

    public Patient(String id, String name, int age, String phone) {
        super(id, name);                         // Person checks ID and name first
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("age must be 0 to 120, got " + age);
        }
        this.age = age;
        this.phone = phone;
    }

    public int getAge() { return age; }
    public String getPhone() { return phone; }
    public boolean isSenior() { return age >= 60; }
}
