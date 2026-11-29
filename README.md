# Department Course Timetable Management System
A Java application that automatically generates and manages a department’s weekly course timetables.

## Team
| Name | GitHub |
| --- | --- |
| Unay Şenocak | [@Dotokafu](https://github.com/Dotokafu) |
| Furkan Kalkan | [@F-Kalkan](https://github.com/F-Kalkan) |

## Requirements
- Java 21 or later
- External libraries: none

## How to Compile and Run
From the repository root:

    javac -d out src/*.java
    java -cp out Main

For VS Code users: 
1. Install the **Extension Pack for Java** extension.
2. Open the repository root folder (File → Open Folder).
3. Open `src/Main.java` and click **Run** above the `main` method.

## Input Files
The application reads four files from the `data/` folder (formats are described in SRS v2, Section 5):

| File | Format | Fields |
| --- | --- | --- |
| data/courses.csv | CSV, separated by `,` | code, title, year, instructorId, theoryHours, labHours, students |
| data/instructors.txt | TXT, separated by `;` | instructorId; name; unavailableSlots; preferredSlots |
| data/rooms.csv | CSV, separated by `,` | roomId, type, capacity, unavailableSlots |
| data/constraints.txt | TXT, separated by `;` | targetCode; requestType; priority; value |

Time slots are written as `DAY:START-END` (e.g. `MONDAY:09-12`); several slots are separated by `|`, and `None` means no slots. Invalid lines are skipped with a warning that shows the file name and line number.

## Using the Application
| Menu option | What it does |
| --- | --- |
| 1 | Load input data |
| 2 | Generate timetable automatically |
| 3 | View weekly timetable by year group |
| 4 | View all scheduled sessions |
| 5 | View unscheduled sessions and warnings |
| 6 | Modify or remove an assignment |
| 7 | Generate classroom request email |
| 8 | Save timetable and reports to files |
| 0 | Exit |

## Outputs
To be added in a later version.

## Repository Structure
    docs/requirements/   SRS versions
    docs/design/         SDD versions and diagram source files
    docs/testing/        Test results
    docs/checkpoints/    Checkpoint reports
    data/                Input files
    src/                 Java source code
    output/              Generated timetables and emails

## Versions
| Version | Tag | Date | Summary |
| --- | --- | --- | --- |
| Code v1 | code-v1 | 08.11.2026 | Project skeleton and main menu |
| Code v2 | code-v2 | 22.11.2026 | Input file processing and object management |
| Code v3 | code-v3 | 29.11.2026 | Initial automatic scheduling algorithm and conflict detection |

## Known Limitations
- Code v3 loads the input files (option 1) and generates the timetable (option 2); options 3 to 8 still print "not implemented yet".
- Soft constraints (SC-01 to SC-03) are not checked yet; they are planned for Code v4.

## Documents
- SRS: docs/requirements/
- SDD: docs/design/
- Test results: docs/testing/Test-Results.pdf