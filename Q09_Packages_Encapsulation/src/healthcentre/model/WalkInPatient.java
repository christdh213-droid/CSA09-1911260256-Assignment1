package healthcentre.model;

public class WalkInPatient extends Patient {
    public WalkInPatient(String id, String name, int age, String phone) { super(id, name, age, phone); }

    @Override
    public int calculatePriority() { return super.calculatePriority() + 10; }

    @Override
    public String getCategory() { return "WALK-IN"; }
}
