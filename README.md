# A2-tengzixuan — PROG2004 Assessment 2

Theme park attraction and visitor management system built in Java.

## Project structure

```
A2-tengzixuan/
├── src/com/scu/park/
│   ├── AssignmentTwo.java        # main method, eight demonstrated parts
│   ├── Staff.java                # park staff
│   ├── Visitor.java              # park visitor (Comparable, equals/hashCode)
│   ├── Attraction.java           # abstract base for rides and shows
│   ├── Ride.java                  # inspectable ride
│   ├── Show.java                  # non-inspectable show
│   ├── Toilet.java                # inspectable facility (not an attraction)
│   ├── Inspectable.java           # shared inspection contract (interface)
│   ├── Park.java                  # manages all attractions park-wide
│   ├── ParkBackup.java            # file backup / restore with error handling
│   └── ConcurrentParkRunner.java   # pooled concurrent execution + safe total
├── data/                          # runtime backup files (created on run)
└── out/                           # compiled classes (generated, git-ignored)
```

## How to compile and run

With a JDK (17+):

```
javac -encoding UTF-8 -d out src/com/scu/park/*.java
java -cp out com.scu.park.AssignmentTwo
```

In an IDE, open the project, set the source folder to `src`, and run
`AssignmentTwo` (its `main` method).

## Design summary by part

| Part | Concept used | Where |
|------|--------------|-------|
| 1 | Encapsulation, `toString`, overloaded constructors, `Comparable`, `equals`/`hashCode` | `Staff`, `Visitor` |
| 2 | Abstract class, inheritance, interface (`Inspectable`), polymorphism | `Attraction`, `Ride`, `Show`, `Toilet`, `Staff.performInspection` |
| 3 | FIFO queue (`LinkedList`) preserving arrival order | `Attraction.waitingLine` |
| 4 | Resizable `ArrayList`, enhanced-for traversal, `Comparable` + `Comparator` ordering | `Attraction.history` |
| 5 | Template method (`runCycle`), subclass-specific rules, batch size, cycle count | `Attraction`, `Ride`, `Show` |
| 6 | `HashMap` for ID lookup, `HashSet` for distinct visitors | `Park` |
| 7 | File I/O, try-with-resources, checked/unchecked error tolerance, delimited text | `ParkBackup` |
| 8 | Thread pool (`ExecutorService`), `CountDownLatch`, `AtomicInteger` | `ConcurrentParkRunner` |

## Collections chosen

- **`LinkedList` (Queue)** — waiting line: strict first-in-first-out, no fixed capacity.
- **`ArrayList`** — history: grows over time, traversed often, repeats allowed.
- **`HashMap`** — attractions: one-step lookup by unique ID.
- **`HashSet`** — all admitted visitors: enforces uniqueness by visitor ID.

## Submission checklist (to complete yourself)

- [ ] Rename project / zip to your MySCU username: `A2-<username>.zip`
- [ ] Push source to a private GitHub repo; invite tutor + unit assessor as collaborators
- [ ] Attach WakaTime time-tracking report: `A2-<username>-WakaTime.[png/jpg/pdf]`
- [ ] Record ≤5 min video (four OOP pillars + collections used), upload to SCU OneDrive, add shareable link
- [ ] Add GitHub link and video link in submission comments
- [ ] GenAI declaration statement (choose the matching version from the brief)
