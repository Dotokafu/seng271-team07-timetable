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
To be added in a later version.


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

## Known Limitations
- Code v1 is a skeleton: the main menu runs, but options 1–8 only print "not implemented yet".

## Documents
- SRS: docs/requirements/
- SDD: docs/design/
- Test results: docs/testing/Test-Results.pdf