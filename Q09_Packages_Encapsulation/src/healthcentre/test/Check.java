package healthcentre.test;

/** Minimal test helper, so the project needs no external library. */
final class Check {
    private static int run;
    private static int failed;

    private Check() { }

    static void equal(String id, String type, String what, Object expected, Object actual) {
        boolean ok = String.valueOf(expected).equals(String.valueOf(actual));
        run++;
        if (!ok) {
            failed++;
        }
        System.out.println(id + " | " + type + " | " + what + " | " + expected + " | " + actual + " | " + (ok ? "PASS" : "FAIL"));
    }

    /** The action must throw, and the message must contain the given text. */
    static void rejects(String id, String type, String what, String messagePart, Runnable action) {
        String actual = "accepted";
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            actual = e.getMessage().contains(messagePart) ? "rejected" : "wrong reason: " + e.getMessage();
        }
        equal(id, type, what, "rejected", actual);
    }

    static void finish() {
        System.out.println("TOTAL " + run + ", PASSED " + (run - failed) + ", FAILED " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
