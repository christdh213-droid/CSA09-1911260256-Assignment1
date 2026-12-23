package healthcentre.service;

import healthcentre.model.Patient;
import java.math.BigDecimal;

public class StandardFeePolicy implements FeePolicy {
    @Override
    public String getName() { return "standard"; }

    @Override
    public boolean appliesTo(Patient patient) { return true; }

    @Override
    public BigDecimal apply(BigDecimal baseFee) { return FeePolicy.toMoney(baseFee); }
}
