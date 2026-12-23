package healthcentre.model;

import java.math.BigDecimal;
import java.time.LocalTime;

public class Doctor extends Person {
    private final String specialisation;
    private final LocalTime[] slots;
    private BigDecimal fee;

    public Doctor(String id, String name, String phone, String specialisation, BigDecimal fee, LocalTime[] slots) {
        super(id, name, phone);
        this.specialisation = requireText(specialisation, "specialisation");
        changeFee(fee);
        if (slots == null || slots.length == 0) {
            throw new IllegalArgumentException("a doctor needs at least one slot");
        }
        this.slots = slots.clone();              // the caller cannot change our copy
        for (int i = 1; i < this.slots.length; i++) {
            if (!this.slots[i].isAfter(this.slots[i - 1])) {
                throw new IllegalArgumentException("slots must be in ascending order without repeats");
            }
        }
    }

    public final void changeFee(BigDecimal newFee) {
        if (newFee == null || newFee.signum() < 0) {
            throw new IllegalArgumentException("fee must not be negative: " + newFee);
        }
        this.fee = newFee;
    }

    public String getSpecialisation() { return specialisation; }
    public BigDecimal getFee() { return fee; }
    public int getSlotCount() { return slots.length; }
    public LocalTime getSlot(int index) { return slots[index]; }
}
