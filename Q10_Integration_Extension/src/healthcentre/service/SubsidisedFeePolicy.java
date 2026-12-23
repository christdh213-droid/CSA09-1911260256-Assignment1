package healthcentre.service;

import healthcentre.model.Patient;
import java.math.BigDecimal;

/** Approved patients pay half. Must be listed before the other policies. */
public class SubsidisedFeePolicy implements FeePolicy {
    public static final String NAME = "subsidised 50% off";
    private static final BigDecimal PAYS = new BigDecimal("0.50");
    private final SubsidyRegister register;

    public SubsidisedFeePolicy(SubsidyRegister register) { this.register = register; }

    @Override
    public String getName() { return NAME; }

    @Override
    public boolean appliesTo(Patient patient) { return register.isApproved(patient); }

    @Override
    public BigDecimal apply(BigDecimal baseFee) { return FeePolicy.toMoney(baseFee.multiply(PAYS)); }
}
