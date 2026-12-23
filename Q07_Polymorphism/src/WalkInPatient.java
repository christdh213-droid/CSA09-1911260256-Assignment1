public class WalkInPatient extends Patient {
    public WalkInPatient(String id, String name, int age) { super(id, name, age); }

    @Override
    public int calculatePriority() { return isSenior() ? 40 : 10; }
}
