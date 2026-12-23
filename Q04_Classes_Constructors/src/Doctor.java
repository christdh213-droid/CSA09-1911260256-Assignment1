import java.math.BigDecimal;

public class Doctor extends Person {
    public static final BigDecimal DEFAULT_FEE = new BigDecimal("300.00");

    private final String specialisation;
    private final BigDecimal fee;

    public Doctor(String id, String name, String specialisation) {
        this(id, name, specialisation, DEFAULT_FEE);
    }

    public Doctor(String id, String name, String specialisation, BigDecimal fee) {
        super(id, name);
        if (fee == null || fee.signum() < 0) {
            throw new IllegalArgumentException("fee must not be negative");
        }
        this.specialisation = specialisation;
        this.fee = fee;
    }

    public String getSpecialisation() { return specialisation; }
    public BigDecimal getFee() { return fee; }
}
