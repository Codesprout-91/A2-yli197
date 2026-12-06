# A2-yli197 - Theme Park Management Backbone

This project implements the eight parts of the PROG2004 Assessment 2 brief.
It is a console-based Java simulation with no graphical user interface.

GitHub repository:
`https://github.com/Codesprout-91/A2-yli197`

## Before submission

1. Read and understand every class before recording the five-minute video.
2. Commit future changes to GitHub in meaningful stages.
3. Add the GitHub link, video link and GenAI declaration to the submission comments.

## Requirements

- Java 17 or later
- No external libraries

## Compile and run

From the project folder:

```powershell
New-Item -ItemType Directory -Force build\classes
$sources = Get-ChildItem -LiteralPath src -Filter *.java | ForEach-Object FullName
javac --release 17 -encoding UTF-8 -Xlint:all -d build\classes $sources
java "-Dfile.encoding=UTF-8" -cp build\classes AssignmentTwo
```

The repository includes the `data` folder through `data/.gitkeep`. The Part 7
demonstration writes its backup files into that existing folder. Run the
commands from the project root. If the folder or its files cannot be created,
Part 7 reports the failure and stops only that scenario so Part 8 still runs.

## Keyboard management menu

After compiling, run the keyboard menu through the required main class:

```powershell
java "-Dfile.encoding=UTF-8" -cp build\classes AssignmentTwo menu
```

The menu supports:

- staff and visitor create, read, update and delete;
- ride/show create, read, update and delete;
- operator assignment and removal;
- visitor queueing and attraction cycle execution;
- complete system backup and restore.

Every keyboard prompt is printed with `println` before input is requested.
All Java source strings and menu prompts are English, so the application does
not depend on the terminal's Chinese code page.

## Run the acceptance tests

```powershell
New-Item -ItemType Directory -Force build\classes
$sources = @(Get-ChildItem -LiteralPath src -Filter *.java | ForEach-Object FullName)
$sources += @(Get-ChildItem -LiteralPath tests -Filter *.java | ForEach-Object FullName)
javac --release 17 -encoding UTF-8 -Xlint:all -d build\classes $sources
java "-Dfile.encoding=UTF-8" -ea -cp build\classes AssignmentTwoSelfTest
```

The current suite performs 103 checks covering the eight parts, CRUD,
file corruption, backup replacement safety, stable ID ordering, ride
inspection-state recovery, concurrent registration and failure reporting, and
English keyboard prompts.

## Source layout

| File | Responsibility |
|---|---|
| `AssignmentTwo.java` | Main method and eight-part console demonstration |
| `Person.java` | Shared person state and validation |
| `Visitor.java` | Visitor details, age ordering and identity equality |
| `Staff.java` | Staff details, operator role and inspections |
| `Inspectable.java` | Shared contract for rides and toilets |
| `Attraction.java` | Shared queue, history, operator and cycle machinery |
| `Ride.java` | Ride-specific run rule and inspection state |
| `Show.java` | Show-specific run rule |
| `Toilet.java` | Non-attraction facility implementing `Inspectable` |
| `Park.java` | Attraction lookup, counts, distinct visitors and concurrency |
| `ParkBackupService.java` | Resilient text-file backup and restore |
| `InputValidator.java` | Reusable validation for numeric IDs and text |
| `PersonRegistry.java` | Staff/visitor registration and CRUD |
| `ParkManagementSystem.java` | Application facade and cross-object business rules |
| `ParkManagementMenu.java` | Scanner-driven CRUD and operations menu |
| `VisitorNameTicketComparator.java` | Taught `Comparator` ordering by name and ticket |

## Required functionality

- Part 1: staff and visitors; numeric IDs, validation, readable printing, age ordering and identity equality.
- Part 2: abstract attraction family, ride/show differences, operator assignment, and an interface shared by rides and toilets.
- Part 3: FIFO waiting line with unlimited capacity and operation logging.
- Part 4: repeatable visit history, membership checks, count, age order and name/ticket order.
- Part 5: batch cycles, ride refusal rules, empty-show performances and per-attraction cycle totals.
- Part 6: `HashMap` lookup by ID, per-attraction seat totals and distinct park-wide visitors.
- Part 7: complete text backup, failed-save protection, ride inspection-state recovery, fresh-park restore, missing-file handling and malformed-line recovery.
- Part 8: worker-pool concurrency with `execute(Runnable)`, registered-attraction validation, waiting for completion and a `synchronized` total.

## Design notes

The single supplemental design document is `docs/设计思路.md`.
It explains the class responsibilities, OOP pillars, collections, CRUD,
file persistence and concurrency. It supports the Chinese teacher's request
for a Chinese design walkthrough and is not a separate assessment submission.
