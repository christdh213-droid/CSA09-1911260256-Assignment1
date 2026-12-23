package healthcentre.service;

import healthcentre.model.Patient;
import java.math.BigDecimal;

public class EmergencyFeePolicy implements FeePolicy {
    private static final BigDecimal SURCHARGE = new BigDecimal("200.00");

    @Override
    public String getName() { return "emergency +200"; }

    @Override
    public boolean appliesTo(Patient patient) { return patient.isUrgent(); }

    @Override
    public BigDecimal apply(BigDecimal baseFee) { return FeePolicy.toMoney(baseFee.add(SURCHARGE)); }
}
