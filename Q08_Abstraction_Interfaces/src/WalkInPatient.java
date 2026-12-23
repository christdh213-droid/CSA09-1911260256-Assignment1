public class WalkInPatient extends Patient {
    public WalkInPatient(String name, String phone) { super(name, phone); }

    @Override
    public int calculatePriority() { return 10; }
}
