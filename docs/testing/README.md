# Test data

Each folder has its own `data/` folder with the four input files and an `output.txt` file with the result of the run. The `***` lines and the entered menu choices in the output files were added for readability.

| Folder | What is tested | Result |
| --- | --- | --- |
| invalid-input | Invalid records in all four input files | 9 warnings, invalid records skipped |
| rule-conflicts | Scheduling rules | 9 sessions: 3 scheduled, 6 unscheduled |

## How to run

From the repository root:

    javac -d out src/*.java
    cd docs/testing/rule-conflicts
    java -cp ../../../out Main

Select option 1, then option 2. Use the folder name `invalid-input` for the other test; option 1 is enough there.

## Rule conflicts

| Case | Session | Input | Expected result |
| --- | --- | --- | --- |
| Valid assignment | TEST101-T | Monday 09-11, 30 students | Placed in A101 for the full block |
| HC-01 Instructor overlap | TEST201-T | Monday 10-12, same instructor as TEST101-T | Rejected |
| HC-02 Room overlap | TEST401-T | Tuesday 09-11, 80 students, H101 is used by TEST301-T | Rejected |
| HC-03 Year group overlap | TEST102-T | Monday 10-12, same year as TEST101-T | Rejected |
| HC-05 Room capacity | TEST202-T | 120 students, largest room has 100 seats | NO ROOM |
| HC-06 Room type | TEST302-L | Laboratory session, no laboratory in the room list | NO ROOM |
| All candidates exhausted | TEST402-T | 2 hours, instructor is only available on Monday 09-10 | Unscheduled with HC-07 |

## Invalid input

| File | Line | Problem |
| --- | --- | --- |
| rooms.csv | 6 | Negative capacity |
| rooms.csv | 7 | Unknown room type |
| instructors.txt | 7 | Empty name |
| instructors.txt | 8 | Hours outside 09-17 |
| courses.csv | 12 | Text instead of a number |
| courses.csv | 13 | Unknown instructor |
| courses.csv | 14 | Missing fields |
| constraints.txt | 6 | Unknown course |
| constraints.txt | 7 | Hours outside 09-17 |
