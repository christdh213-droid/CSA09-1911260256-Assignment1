/** Anyone who can be sent a message. */
public interface Notifiable {
    String getPhone();

    default String notifyWith(String message) { return "SMS to " + getPhone() + ": " + message; }

    /** Static method: a check that needs no object. */
    static boolean isValidPhone(String phone) { return phone != null && phone.matches("[6-9]\\d{9}"); }
}
