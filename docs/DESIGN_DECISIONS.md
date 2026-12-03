# Design Decisions

## Object-oriented design

| Pillar | Where it appears | Why it is used |
|---|---|---|
| Abstraction | `Person`, `Attraction`, `Inspectable` | Keeps shared contracts and behavior separate from concrete details. |
| Encapsulation | Private fields and validated constructors across the model | Prevents external code from creating an invalid person or attraction state. |
| Inheritance | `Visitor`/`Staff` extend `Person`; `Ride`/`Show` extend `Attraction` | Avoids duplicate shared state and behavior. |
| Polymorphism | `Attraction.runCycle()` invokes the Ride or Show rule; `Staff` inspects through `Inspectable` | Lets client code work through common types while each concrete class follows its own behavior. |

`Show` does not implement `Inspectable`. This is intentional: a show is an
attraction, but only rides and independent facilities such as toilets currently
need the inspection contract.

## System responsibilities

The console demonstration and the application system are separated:

- `AssignmentTwo` remains the graded eight-part scripted demonstration.
- `ParkManagementSystem` is the application facade used by the keyboard menu.
- `PersonRegistry` owns staff and visitor CRUD.
- `Park` owns attraction CRUD, queues, histories and statistics.
- `ParkManagementMenu` contains presentation and Scanner input only.

This division prevents the menu from becoming a God Class and allows the
management service to be tested without simulating the keyboard.

Person and attraction updates are performed in place. This preserves object
identity, so an attraction's operator reference and a queue/history visitor
reference automatically observe the updated information.

## Collection choices

| Requirement | Collection | Reason |
|---|---|---|
| FIFO waiting line | `ArrayDeque<Visitor>` | Constant-time removal from the front and addition at the back. |
| Visit history with repeats | `ArrayList<Visitor>` | Retains every visitation in order and permits duplicate visitor identities. |
| Attraction lookup by ID | `HashMap<String, Attraction>` | Direct key lookup using the exact Map implementation taught in Module 4. |
| Park-wide distinct visitors | `HashSet<Visitor>` | Removes duplicates using `Visitor.equals()` and `hashCode()`. |
| Temporary display ordering | Copied `ArrayList` | Sorting does not alter the stored history order. |

`Visitor` implements `Comparable<Visitor>` for natural age ordering. The second
history report uses a separate `Comparator<Visitor>` based on name and ticket
type, so it is independent of the natural age ordering.

## Backup design

The backup uses one pipe-delimited record per line:

- `PARK`: park name
- `ATTRACTION`: kind, ID, capacity and cycle count
- `OPERATOR`: staff details linked to an attraction
- `QUEUE`: one waiting visitor
- `HISTORY`: one served visitation

The file is read with `BufferedReader` and written with `BufferedWriter` inside
try-with-resources blocks. A malformed line is reported and skipped while the
remaining records continue loading. Numeric IDs and text values are validated
before restored objects are created.

## Concurrency design

`Park.runConcurrentCycles` uses `ExecutorService.execute(Runnable)` from the
Module 6 thread-pool topic. After `shutdown()`, the method waits until the pool
is terminated. Each attraction protects its queue, history and cycle count with
synchronized methods, and synchronized Park methods update the shared total.

The console output includes worker thread names to make the overlap observable.

## Limitations and assumptions

- The model represents one operating day and does not implement ticketing or a GUI.
- A visitor's identity is the numeric ID, so two `Visitor` objects with the same ID represent one person.
- The backup stores current queue/history/operator/cycle state but does not persist a temporary in-progress inspection. The day simulation can continue after restart without a partially completed inspection.
- Text values cannot contain the `|` delimiter or line breaks because these characters are reserved by the backup format.
