import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

/** Q2: data types, jagged arrays, type conversion, validation and numeric risks. */
public class DataRepresentation {

    public static void main(String[] args) throws FileNotFoundException {
        showArrays();
        showConversion(args.length > 0 ? args[0] : "input/sample.txt");
        showRisks();
    }

    /** Row d of every array belongs to doctor d. Rows have different lengths. */
    static void showArrays() {
        String[] doctors = {"D1 Dr Meena (General)", "D2 Dr Arjun (Cardiology)", "D3 Dr Latha (Paediatrics)"};
        String[][] slots = {
            {"09:00", "09:30", "10:00", "10:30"},
            {"11:00", "11:30"},
            {"09:00", "09:30", "10:00"}
        };
        String[][] booked = new String[slots.length][];      // null = slot is free
        for (int d = 0; d < slots.length; d++) {
            booked[d] = new String[slots[d].length];
        }
        booked[0][0] = "P101";
        booked[0][1] = "P105";
        booked[1][0] = "P103";
        booked[1][1] = "P108";
        String[][] waiting = { {}, {"P110", "P111"}, {} };   // only D2 is full

        System.out.println("--- 1. Jagged arrays ---");
        for (int d = 0; d < doctors.length; d++) {
            System.out.print(doctors[d] + " | ");
            for (int s = 0; s < slots[d].length; s++) {
                System.out.print(slots[d][s] + "=" + (booked[d][s] == null ? "free" : booked[d][s]) + " ");
            }
            System.out.println("| waiting: " + String.join(",", waiting[d]));
        }
    }

    static void showConversion(String path) throws FileNotFoundException {
        System.out.println("--- 2. Text converted to typed values ---");
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                String line = in.nextLine();
                try {
                    String[] f = line.split("\\|");
                    String id = f[0].trim();
                    if (id.isEmpty()) {
                        throw new IllegalArgumentException("patient ID is blank");
                    }
                    int age = Integer.parseInt(f[1].trim());
                    if (age < 0 || age > 120) {
                        throw new IllegalArgumentException("age " + age + " is outside 0-120");
                    }
                    LocalDate date = LocalDate.parse(f[2].trim());
                    LocalTime time = LocalTime.parse(f[3].trim());
                    BigDecimal fee = new BigDecimal(f[4].trim());
                    if (fee.signum() < 0) {
                        throw new IllegalArgumentException("fee " + fee + " is negative");
                    }
                    System.out.println("OK       " + id + " age=" + age + " " + date + " " + time + " fee=" + fee);
                } catch (NumberFormatException e) {          // subclass, so it is caught first
                    System.out.println("REJECTED " + line + "  -> not a number");
                } catch (DateTimeException e) {
                    System.out.println("REJECTED " + line + "  -> not a real date or time");
                } catch (IllegalArgumentException e) {
                    System.out.println("REJECTED " + line + "  -> " + e.getMessage());
                }
            }
        }
    }

    static void showRisks() {
        System.out.println("--- 3. Precision and overflow ---");
        double d = 0;
        BigDecimal b = BigDecimal.ZERO;
        for (int i = 0; i < 10; i++) {
            d += 0.10;
            b = b.add(new BigDecimal("0.10"));
        }
        System.out.println("0.10 added ten times, double     = " + d);
        System.out.println("0.10 added ten times, BigDecimal = " + b);
        short small = Short.MAX_VALUE;
        small++;                                             // hidden narrowing cast
        System.out.println("token stored in short after 32767 = " + small);
        int normal = Short.MAX_VALUE;
        normal++;
        System.out.println("token stored in int   after 32767 = " + normal);
    }
}
