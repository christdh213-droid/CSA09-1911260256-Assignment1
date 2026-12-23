package healthcentre.model;

public interface Notifiable {
    String getPhone();

    default String notifyWith(String message) { return "SMS to " + getPhone() + ": " + message; }

    static boolean isValidPhone(String phone) { return phone != null && phone.matches("[6-9]\\d{9}"); }
}
