import java.lang.ref.WeakReference;

public class Q5Demo {
    public static void main(String[] args) {
        String branch = args.length > 0 ? args[0] : "MAIN";
        System.out.println("[JVM of branch " + branch + "] first two static tokens: "
                + TokenGenerator.next() + ", " + TokenGenerator.next());
        if (args.length > 1) {
            return;                              // short run, used to compare two JVMs
        }

        System.out.println("--- Two branches in ONE JVM share the static counter ---");
        System.out.println("Adyar   gets " + TokenGenerator.next());
        System.out.println("Tambaram gets " + TokenGenerator.next() + " (its first token should be 1)");

        System.out.println("--- One counter object per branch ---");
        BranchTokenCounter adyar = new BranchTokenCounter("ADY");
        BranchTokenCounter tambaram = new BranchTokenCounter("TAM");
        System.out.println(adyar.next() + " " + adyar.next() + " " + tambaram.next());

        System.out.println("--- References and lifetime ---");
        Patient a = new Patient("Ravi");
        Patient b = a;                           // second reference, same object
        new Patient("Asha");                     // unreachable as soon as it is built
        System.out.println("objects registered = " + Patient.getRegisteredCount() + ", a == b is " + (a == b));
        WeakReference<Patient> watch = new WeakReference<>(a);
        a = null;
        System.gc();
        System.out.println("a = null, b still refers: " + (watch.get() != null ? watch.get().getName() + " is alive" : "collected"));
        b = null;                                // no strong reference left: eligible
        System.gc();                             // only a request, the JVM decides
        System.out.println("b = null as well: " + (watch.get() != null ? "not collected yet" : "collected in this run"));
        System.out.println("count after collection = " + Patient.getRegisteredCount() + " (static field is unaffected)");
    }
}
