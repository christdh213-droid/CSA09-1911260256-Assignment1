import java.math.BigDecimal;

/** Anything that can be paid. */
public interface Payable {
    BigDecimal getAmountDue();
    void markPaid();
    boolean isPaid();
}
