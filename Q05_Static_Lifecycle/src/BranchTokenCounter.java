/** The fix: each branch owns a counter object, and the branch code is part of the token. */
public class BranchTokenCounter {
    private final String branchCode;
    private int next = 1;

    public BranchTokenCounter(String branchCode) { this.branchCode = branchCode; }

    public String next() { return String.format("%s-%03d", branchCode, next++); }
}
