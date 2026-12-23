import java.math.BigDecimal;

public class Bill implements Payable {
    private final BigDecimal amount;
    private boolean paid;

    public Bill(BigDecimal amount) { this.amount = amount; }

    @Override
    public BigDecimal getAmountDue() { return paid ? BigDecimal.ZERO : amount; }

    @Override
    public void markPaid() { paid = true; }

    @Override
    public boolean isPaid() { return paid; }
}
