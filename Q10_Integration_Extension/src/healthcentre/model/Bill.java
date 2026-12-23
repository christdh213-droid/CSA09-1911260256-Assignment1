package healthcentre.model;

import java.math.BigDecimal;

public class Bill implements Payable {
    private final Token token;
    private final String policyName;
    private final BigDecimal amount;
    private boolean paid;

    public Bill(Token token, String policyName, BigDecimal amount) {
        if (token == null || amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("bill needs a token and an amount of 0 or more");
        }
        this.token = token;
        this.policyName = policyName;
        this.amount = amount;
    }

    @Override
    public BigDecimal getAmountDue() { return paid ? BigDecimal.ZERO : amount; }

    @Override
    public void markPaid() {
        if (paid) {
            throw new IllegalStateException("bill for token " + token.getNumber() + " is already paid");
        }
        paid = true;
    }

    @Override
    public boolean isPaid() { return paid; }

    public Token getToken() { return token; }
    public BigDecimal getAmount() { return amount; }
    public String getPolicyName() { return policyName; }

    @Override
    public String toString() {
        return token.getNumber() + " " + token.getPatient().getName() + " Rs " + amount + " (" + policyName + ")";
    }
}
