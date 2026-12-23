package healthcentre.service;

import healthcentre.model.Patient;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** One rule that turns a base fee into the amount due. */
public interface FeePolicy {
    String getName();
    boolean appliesTo(Patient patient);
    BigDecimal apply(BigDecimal baseFee);

    /** Money is always kept to two decimals. */
    static BigDecimal toMoney(BigDecimal value) { return value.setScale(2, RoundingMode.HALF_UP); }
}
