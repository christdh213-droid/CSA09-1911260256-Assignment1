package healthcentre.service;

import healthcentre.model.Patient;
import java.math.BigDecimal;

public class SeniorFeePolicy implements FeePolicy {
    private static final BigDecimal PAYS = new BigDecimal("0.80");

    @Override
    public String getName() { return "senior 20% off"; }

    @Override
    public boolean appliesTo(Patient patient) { return patient.isSenior(); }

    @Override
    public BigDecimal apply(BigDecimal baseFee) { return FeePolicy.toMoney(baseFee.multiply(PAYS)); }
}
