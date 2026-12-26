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

The program reads the `data/` folder of the directory it is started from. To run a test data set, compile from the repository root and start the program inside the test folder:

    cd docs/testing/rule-conflicts
    java -cp ../../../out Main

## Input Files
The application reads four files from the `data/` folder (formats are described in SRS Final, Section 5):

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
Generated files are saved in `output/` (the folder is created if it does not exist, and older files are replaced):

| File | Content | Menu option |
| --- | --- | --- |
| timetable_year1.txt ... timetable_year4.txt | Weekly timetable of each year group | 8 |
| scheduled_sessions.csv | All scheduled sessions with day, time, instructor and room | 8 |
| unscheduled_report.txt | Unscheduled sessions with their reasons, and soft constraint warnings | 8 |
| classroom_request_SESSION.txt | Email draft to the Student Affairs Office for a session without a suitable room, e.g. classroom_request_SENG101-L.txt | 7 |

The files in the repository were generated with the input files in `data/`.

## Repository Structure
    docs/requirements/   SRS versions
    docs/design/         SDD versions and diagram source files
    docs/testing/        Test data, outputs and test results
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
| Code v4 | code-v4 | 02.12.2026 | Weekly timetable by year group, unscheduled sessions report and rule tests |
| Code v5 | code-v5 | 13.12.2026 | Soft constraints, moving and removing assignments, list of all scheduled sessions |
| Code v6 | code-v6 | 23.12.2026 | Classroom request emails, saving timetables and reports to files, more tests |
| Final | final | 27.12.2026 | Final report, updated test results and demo video |

## Known Limitations
- The algorithm does not go back and move sessions it has already placed, so a session can stay unscheduled even if a valid timetable exists.
- Changing the time of a fixed-time session is not possible with option 6; its request must be changed in `data/constraints.txt`.
- If no place without a warning is found, the session is placed at the first valid place, not at the one with the fewest warnings.
- A removed session can only be placed again by generating the timetable again (option 2), which also resets the other manual changes.
- The number of warnings after option 2 can differ from the list under option 5: option 2 counts them while the sessions are being placed, option 5 checks the finished timetable.
- The reason shown for an unscheduled session is one of the broken rules, so it is not always the main cause.
- Fixed-time and fixed-room requests can only be MANDATORY. A PREFERRED one is skipped with a warning.

## Documents
- SRS: docs/requirements/ (final version: SRS-final.pdf)
- SDD: docs/design/ (final version: SDD-final.pdf)
- Checkpoint reports: docs/checkpoints/ (final report: Checkpoint-3-Report.pdf)
- Demo video: [docs/demo-video.mp4](docs/demo-video.mp4)
- Test data and outputs: docs/testing/ (see docs/testing/README.md)
- Test results: docs/testing/Test-Results.pdf