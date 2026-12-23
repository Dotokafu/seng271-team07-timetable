# Test data

Each folder has its own `data/` folder with the four input files and an `output.txt` file with the result of the run. The `***` lines and the entered menu choices in the output files were added for readability.

| Folder | What is tested | Result |
| --- | --- | --- |
| invalid-input | Invalid records in all four input files | 9 warnings, invalid records skipped |
| rule-conflicts | Scheduling rules | 9 sessions: 3 scheduled, 6 unscheduled |
| soft-constraints | Soft constraints (SC-01 to SC-03) | 11 sessions: 11 scheduled, 3 warnings |
| manual-changes | Moving and removing assignments (option 6) | 1 session moved, 1 session removed |
| time-and-room-rules | Working hours, fixed times and room availability (HC-04, HC-08, HC-09) | 4 sessions: 2 scheduled, 2 unscheduled, 2 moved |
| output-files | Saving the timetable and reports to files (option 8) | 6 files saved in `output-files/output/` |
| classroom-request | Classroom request email (option 7) | 5 sessions: 1 scheduled, 4 unscheduled, 2 emails saved |

## How to run

From the repository root:

    javac -d out src/*.java
    cd docs/testing/rule-conflicts
    java -cp ../../../out Main

Select option 1, then option 2. Use the other folder names for the other tests. Option 1 is enough for `invalid-input`; the entered answers for `manual-changes`, `time-and-room-rules`, `output-files` and `classroom-request` are in their output files.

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

## Soft constraints

| Case | Session | Input | Expected result |
| --- | --- | --- | --- |
| SC-01 Lab before theory | TEST301-L | Fixed on Monday 09-11, its theory can only be placed later | SC-01 warning |
| SC-01 Lab before theory allowed | TEST302-L | Fixed on Monday 11-13, LAB_BEFORE_THEORY request for the course | No warning |
| SC-02 Preferred hours available | TEST401-T | 2 hours, instructor prefers Tuesday 13-15 | Placed on Tuesday 13-15, no warning |
| SC-02 Preferred hours too short | TEST402-T | 2 hours, instructor only prefers Monday 09-10 | Placed at the first valid place with an SC-02 warning |
| SC-03 Long gap | TEST101-T, TEST102-T | Same year, Monday 09-10 and 13-14 | SC-03 warning for a 3-hour gap |
| SC-03 Short gaps | TEST201-T, TEST202-T, TEST203-T | Same year, Tuesday 09-10, 11-12 and 13-14 | No warning, each gap is 1 hour |

## Manual changes

| Case | Session | Input | Expected result |
| --- | --- | --- | --- |
| Conflicting move | TEST102-T | Monday 09:00, A101, used by TEST101-T of the same year | Rejected with HC-02 and HC-03 |
| Room too small | TEST102-T | Monday 11:00, A102, 45 students and 30 seats | Rejected with HC-05 |
| Valid move | TEST102-T | Monday 11:00, A101 | Moved without a warning |
| Move with a warning, declined | TEST102-T | Monday 14:00, A101, answer n | SC-03 warning, assignment kept |
| Move with a warning, accepted | TEST102-T | Monday 14:00, A101, answer y | SC-03 warning, moved |
| Remove | TEST201-L | Option 2, answer y | Listed as REMOVED under option 5 |
| Change a removed session | TEST201-L | Selected again after the removal | Message that it is not scheduled |

## Time and room rules

| Case | Session | Input | Expected result |
| --- | --- | --- | --- |
| HC-08 Fixed time | TEST101-T | Fixed on Wednesday 13-16 | Placed on Wednesday 13-16 |
| HC-08 Move to another time | TEST101-T | Thursday 09:00, A101 | Rejected with HC-08 |
| HC-08 Move to another room | TEST101-T | Wednesday 13:00, A101, same time | Moved |
| HC-09 Another slot is found | TEST201-L | B201 is closed on Monday and on Tuesday 09-11 | Placed on Wednesday 09-11 |
| HC-09 Fixed time in a closed room | TEST301-L | Fixed on Monday 09-11, B201 is the only laboratory | Unscheduled with HC-09 |
| HC-09 Move to a closed room | TEST201-L | Monday 09:00, B201 | Rejected with HC-09 |
| HC-04 Session longer than a day | TEST401-T | 9 hours | Unscheduled with HC-04 |
| HC-04 Move past 17:00 | TEST201-L | Friday 16:00, 2 hours | Rejected with HC-04 |
| HC-04 Move ending at 17:00 | TEST201-L | Friday 15:00, 2 hours | Moved |

## Output files

| Case | Input | Expected result |
| --- | --- | --- |
| No timetable yet | Option 8 before option 2 | Message, no file is saved |
| First save | Option 8 after option 2 | Four year timetables, `scheduled_sessions.csv` and `unscheduled_report.txt` are saved |
| Save after a change | TEST101-T is removed with option 6, then option 8 | Files are replaced, TEST101-T is listed as REMOVED in the report |
| Comma in a CSV value | Instructor name "Demir, Ayse" | Name is written in quotes in the CSV file |

## Classroom request

| Case | Session | Input | Expected result |
| --- | --- | --- | --- |
| No timetable yet | - | Option 7 before option 2 | Message, no email |
| List of sessions | TEST101-L, TEST201-T, TEST301-L | Option 7 after option 2 | Only NO ROOM sessions are listed, TEST401-T (CONSTRAINT) is not |
| Cancel | - | Answer 0 | No email |
| Suggested time | TEST101-L | Theory of the same course is on Monday 09-11 | Tuesday 09:00-11:00 is suggested |
| Suggested time, instructor unavailable | TEST201-T | 3 hours, instructor is unavailable on Monday | Tuesday 09:00-12:00 is suggested |
| Fixed time | TEST301-L | Fixed on Thursday 13-15 | Thursday 13:00-15:00 is suggested |
| Not saved | TEST101-L | Answer n | No file is saved |
| Saved | TEST201-T, TEST301-L | Answer y | Email is saved in `classroom-request/output/` |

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
