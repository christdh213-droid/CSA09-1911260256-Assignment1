public class WalkInPatient extends Patient {
    public WalkInPatient(String id, String name, int age) {
        super(id, name, age);
        System.out.println("  2. WalkInPatient constructor");
    }

    @Override
    public int calculatePriority() { return super.calculatePriority() + 10; }
}
