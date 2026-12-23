/** One counter for the whole JVM: every caller shares it. */
public final class TokenGenerator {
    private static int nextToken = 1;

    private TokenGenerator() { }                 // no objects needed

    public static int next() {
        return nextToken++;
    }
}
