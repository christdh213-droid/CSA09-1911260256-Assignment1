package healthcentre.model;

import java.math.BigDecimal;

public interface Payable {
    BigDecimal getAmountDue();
    void markPaid();
    boolean isPaid();
}
