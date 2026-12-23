# CSA09 Assignment 1 - Health-Centre Appointment and Queue Management

| | |
|---|---|
| Student | CHRIS GEORGE |
| Register number | 1911260256 |
| Course | CSA09 Programming in Java, CO1 |
| Java version | Java 11 or later. The saved outputs were produced with OpenJDK 21. |
| Report | [report/CSA09_1911260256_Assignment1_Report.docx](report/CSA09_1911260256_Assignment1_Report.docx) |

No external library is needed.

## How to compile and run

Open a terminal **inside the question folder**, then run the two commands. They work in PowerShell, cmd, Linux and macOS.

| Folder | Compile | Run |
|---|---|---|
| Q02_Data_Types | `javac -d out src/*.java` | `java -cp out DataRepresentation input/sample.txt` |
| Q03_Decision_Logic | `javac -d out src/*.java` | `java -cp out DecisionLogicDemo` |
| Q04_Classes_Constructors | `javac -d out src/*.java` | `java -cp out Q4Demo` |
| Q05_Static_Lifecycle | `javac -d out src/*.java` | `java -cp out Q5Demo` |
| Q06_Inheritance | `javac -d out src/*.java` | `java -cp out Q6Demo` |
| Q07_Polymorphism | `javac -d out src/*.java` | `java -cp out Q7Demo` |
| Q08_Abstraction_Interfaces | `javac -d out src/*.java` | `java -cp out Q8Demo` |

Q09 and Q10 use packages. The compile command is the same for both:

```
javac -d out src/healthcentre/model/*.java src/healthcentre/service/*.java src/healthcentre/app/*.java src/healthcentre/test/*.java
```

```
java -cp out healthcentre.app.HealthCentreApp input/day.txt
java -cp out healthcentre.test.BaselineTests
```

Q10 also has:

```
java -cp out healthcentre.app.HealthCentreApp input/day_extended.txt
java -cp out healthcentre.test.ExtensionTests
```

## Result of each question

| Q | Result |
|---|---|
| 1 | Classes, responsibilities, nine business rules and assumptions ([analysis.md](Q01_Problem_Analysis/analysis.md)) |
| 2 | Seven input lines read: 2 accepted, 5 rejected with a reason. `double` gives 0.9999999999999999 where `BigDecimal` gives 1.00 |
| 3 | Pseudocode for slot allocation and queue selection, plus a runnable version |
| 4 | Patient, Doctor, Appointment, Bill with overloaded constructors; four invalid objects or actions rejected |
| 5 | Two separate JVMs both issue token 1, which shows the limit of a static counter |
| 6 | Three-level constructor chain and overridden priority |
| 7 | One call on a parent-type array gives 10, 50 and 104 |
| 8 | One abstract class and three interfaces; Patient implements two |
| 9 | Packaged system, 32 of 32 baseline tests pass |
| 10 | Tele-consultation and subsidy added. The same 32 tests and 16 new ones pass. 20 of 25 original files unchanged |

Each `output` folder holds the console text of a real run.
