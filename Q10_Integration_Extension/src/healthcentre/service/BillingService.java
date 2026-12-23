package healthcentre.service;

import healthcentre.model.Bill;
import healthcentre.model.Token;
import java.math.BigDecimal;
import java.util.Arrays;

public class BillingService {
    private final FeePolicy[] policies;
    private Bill[] bills = new Bill[0];

    /** Policies are tried in order and the first match is used, so the last one should match everybody. */
    public BillingService(FeePolicy... policies) { this.policies = policies.clone(); }

    public Bill generateBill(Token token) {
        if (token.getStatus() != Token.Status.CALLED) {
            throw new IllegalStateException("token " + token.getNumber() + " has not been called yet");
        }
        if (find(token.getNumber()) != null) {
            throw new IllegalStateException("token " + token.getNumber() + " is already billed");
        }
        for (FeePolicy p : policies) {
            if (p.appliesTo(token.getPatient())) {
                Bill bill = new Bill(token, p.getName(), p.apply(token.getBaseFee()));
                bills = Arrays.copyOf(bills, bills.length + 1);
                bills[bills.length - 1] = bill;
                return bill;
            }
        }
        throw new IllegalStateException("no fee policy applies");
    }

    /** Returns null when the token has no bill. */
    public Bill find(String tokenNumber) {
        for (Bill b : bills) {
            if (b.getToken().getNumber().equals(tokenNumber)) {
                return b;
            }
        }
        return null;
    }

    public int getCount() { return bills.length; }

    public int countPolicy(String policyName) {
        int n = 0;
        for (Bill b : bills) {
            if (b.getPolicyName().equals(policyName)) {
                n++;
            }
        }
        return n;
    }

    public BigDecimal totalBilled() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Bill b : bills) {
            sum = sum.add(b.getAmount());
        }
        return sum;
    }

    public BigDecimal totalDue() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Bill b : bills) {
            sum = sum.add(b.getAmountDue());
        }
        return sum;
    }
}
