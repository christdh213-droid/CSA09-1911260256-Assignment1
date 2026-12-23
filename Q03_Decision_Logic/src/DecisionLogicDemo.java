/** Q3: runs the two pseudocode algorithms on small arrays, including the boundary cases. */
public class DecisionLogicDemo {
    static final String[] SPEC = {"General", "Cardiology", "General"};
    static final int[][] SLOT = { {540, 570, 600}, {660}, {555, 585} };   // minutes after midnight
    static final String[][] BOOKED = { new String[3], new String[1], new String[2] };

    /** Returns {doctor, slot}, or null when every suitable slot is taken. */
    static int[] allocate(String patient, String spec, int notBefore) {
        int bestD = -1;
        int bestS = -1;
        boolean departmentExists = false;
        for (int d = 0; d < SPEC.length; d++) {
            if (!SPEC[d].equals(spec)) {
                continue;
            }
            departmentExists = true;
            for (int s = 0; s < SLOT[d].length; s++) {
                if (SLOT[d][s] < notBefore || BOOKED[d][s] != null) {
                    continue;
                }
                if (bestD == -1 || SLOT[d][s] < SLOT[bestD][bestS]) {
                    bestD = d;
                    bestS = s;
                }
                break;
            }
        }
        if (!departmentExists) {
            throw new IllegalArgumentException("no doctor has specialisation " + spec);
        }
        if (bestD == -1) {
            return null;
        }
        BOOKED[bestD][bestS] = patient;
        return new int[] {bestD, bestS};
    }

    static int priority(String category, int age, int severity) {
        int score;
        switch (category) {
            case "EMERGENCY":
                return 100 + severity;
            case "APPOINTMENT":
                score = 20;
                break;
            case "WALK_IN":
                score = 10;
                break;
            default:
                throw new IllegalArgumentException("unknown category " + category);
        }
        if (age >= 60) {
            score += 30;
        }
        return score;
    }

    /** Returns the index of the patient to call, or -1 when nobody is waiting. */
    static int selectNext(int[] score, boolean[] waiting) {
        int best = -1;
        for (int i = 0; i < score.length; i++) {
            if (!waiting[i]) {
                continue;
            }
            if (best == -1 || score[i] > score[best]) {
                best = i;
            }
        }
        return best;
    }

    static void book(String patient, String spec, int notBefore) {
        int[] r = allocate(patient, spec, notBefore);
        if (r == null) {
            System.out.println(patient + " " + spec + ": no slot, moved to waiting list");
        } else {
            int m = SLOT[r[0]][r[1]];
            System.out.printf("%s %s: doctor %d at %02d:%02d%n", patient, spec, r[0], m / 60, m % 60);
        }
    }

    public static void main(String[] args) {
        System.out.println("--- (a) Slot allocation ---");
        book("P1", "General", 540);
        book("P2", "General", 540);
        book("P3", "General", 600);
        book("P4", "General", 600);
        book("P5", "Cardiology", 0);
        book("P6", "Cardiology", 0);
        try {
            book("P7", "Dental", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("P7 rejected: " + e.getMessage());
        }

        System.out.println("--- (b) Queue selection ---");
        String[] name = {"Ravi walk-in 34", "Asha appointment 28", "Mohan walk-in 60", "Divya walk-in 59",
                         "Kumar emergency 45 sev 3", "Sita emergency 70 sev 5"};
        int[] score = {priority("WALK_IN", 34, 0), priority("APPOINTMENT", 28, 0), priority("WALK_IN", 60, 0),
                       priority("WALK_IN", 59, 0), priority("EMERGENCY", 45, 3), priority("EMERGENCY", 70, 5)};
        boolean[] waiting = {true, true, true, true, true, true};
        int next = selectNext(score, waiting);
        while (next != -1) {
            System.out.println("call " + name[next] + " (score " + score[next] + ")");
            waiting[next] = false;
            next = selectNext(score, waiting);
        }
        System.out.println("queue empty, loop ends");
    }
}
