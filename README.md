# TicketDesk — A Simple IT Help Desk Tracker

TicketDesk is a Java command-line program that a help desk technician uses to track IT problems. Each problem is entered as a **hardware**, **network**, or **software** ticket. Each type stores its own details and calculates its own urgency score. The technician can view all tickets sorted by urgency, look one up by ID, and move it from Open to In Progress to Closed. Tickets are saved to a file, so they're still there the next time the program runs.

## Quick start

```bash
make run     # compile and start the program
make test    # compile and run the tests (25 checks)
make clean   # delete compiled files
```

**Requirements:** a Java Development Kit (JDK 11 or newer; tested on JDK 21) and `make`. No outside libraries.

**Login / credentials:** none. TicketDesk has a single user (the technician), so there's no login system and no admin account.

**Data file:** tickets are saved to `tickets.dat` in the folder you run the program from. Delete that file to start with an empty desk.

## Project files

| File | Purpose |
| --- | --- |
| `src/Ticket.java` | Abstract parent class: shared fields, validation, and abstract methods |
| `src/HardwareTicket.java` | Device problems; +10 urgency for servers |
| `src/NetworkTicket.java` | Connectivity problems; +1 urgency per affected user, max 15 |
| `src/SoftwareTicket.java` | Program problems; +15 urgency if security-related |
| `src/HelpDesk.java` | Holds the `ArrayList<Ticket>`; add, find, sort, save, load |
| `src/Main.java` | The text menu and input checking |
| `src/TicketTest.java` | Automated tests (`make test`) |
| `Makefile` | Build, run, test, and clean targets |

## Use-case analysis

**User:** one help desk technician.

**What they're trying to do:** keep track of reported IT problems, and always know which one to work on next.

| Goal | Menu option | What happens |
| --- | --- | --- |
| Log a new problem | 1 Add ticket | Picks a type, enters title, priority, and the type's extra details. The ticket gets the next ID (starting at 1001). |
| Decide what to work on | 2 View all | Shows every ticket in a table: open work sorted by urgency, closed tickets at the bottom. |
| Check one problem | 3 Find by ID | Shows all of a ticket's details, including its type-specific fields. |
| Record progress | 4 Change status | Sets the ticket to Open, In Progress, or Closed. |
| Stop for the day | 0 Save & quit | Saves everything to `tickets.dat`. |

### Sample session

```
=== TicketDesk ===
Loaded 0 ticket(s).

1) Add ticket  2) View all  3) Find by ID  4) Change status  0) Save & quit
> 1
Type (1 Hardware, 2 Network, 3 Software): 2
Title: Wi-Fi down in Room 204
Priority (1 Low, 2 Medium, 3 High, 4 Critical): 3
Location: Room 204
Users affected: 12
Ticket #1002 added. Urgency score: 42

> 2
  ID     TYPE      PRIORITY  SCORE  STATUS       TITLE
  1002   Network   High      42     Open         Wi-Fi down in Room 204
  1001   Hardware  Critical  40     Open         Front desk PC won't boot
  1003   Software  Medium    20     Open         Excel crashes on startup

> 4
Ticket ID: 1002
Current status: Open
New status (1 Open, 2 In Progress, 3 Closed): 3
Ticket #1002 is now Closed.

> 0
Saved 3 ticket(s). Goodbye.
```

## UML class diagram

```mermaid
classDiagram
    class Main {
        -HelpDesk desk$
        -Scanner scanner$
        +main(String[] args)$
        -addTicket()$
        -viewAll()$
        -findById()$
        -changeStatus()$
        -readInt(String, int, int) int$
        -readLine(String) String$
        -readYesNo(String) boolean$
    }

    class HelpDesk {
        -ArrayList~Ticket~ tickets
        -int nextId
        +generateId() int
        +addTicket(Ticket)
        +findTicket(int) Ticket
        +getTicketCount() int
        +getSortedTickets() ArrayList~Ticket~
        +save(String)
        +load(String) HelpDesk$
    }

    class Ticket {
        <<abstract>>
        -int id
        -String title
        -int priority
        -String status
        +getId() int
        +getTitle() String
        +getPriority() int
        +getStatus() String
        +setTitle(String)
        +setPriority(int)
        +setStatus(String)
        #baseScore() int
        +getPriorityName() String
        +toRow() String
        +toString() String
        +getCategory() String*
        +getUrgencyScore() int*
        +getDetails() String*
    }

    class HardwareTicket {
        -String deviceName
        -boolean isServer
        +getCategory() String
        +getUrgencyScore() int
        +getDetails() String
    }

    class NetworkTicket {
        -String location
        -int usersAffected
        +getCategory() String
        +getUrgencyScore() int
        +getDetails() String
    }

    class SoftwareTicket {
        -String appName
        -boolean securityRelated
        +getCategory() String
        +getUrgencyScore() int
        +getDetails() String
    }

    Main --> HelpDesk : uses
    HelpDesk "1" o-- "*" Ticket : holds
    Ticket <|-- HardwareTicket
    Ticket <|-- NetworkTicket
    Ticket <|-- SoftwareTicket
```

The subclasses also have a getter and validated setter for each of their own fields; they're left off the diagram to keep it readable. `*` marks abstract methods and `$` marks static members.

## Data design

- **One data type:** tickets. Every ticket has an id, title, priority (1–4), and status. Each subclass adds 2 fields of its own.
- **One list:** `HelpDesk` stores every ticket in a single `ArrayList<Ticket>`. Because the list holds the parent type, it can store all three subclasses side by side.
- **Persistence:** `Ticket` and `HelpDesk` implement `Serializable`. The program saves the whole `HelpDesk` object, including the next-ID counter, to `tickets.dat` with `ObjectOutputStream`, and reads it back with `ObjectInputStream` at startup.

## How the OOP principles show up

| Principle | Where |
| --- | --- |
| **Encapsulation** | All fields are `private`. Setters reject bad values: priority outside 1–4, blank titles or names, 0 users affected, or a status other than Open / In Progress / Closed. |
| **Inheritance** | `HardwareTicket`, `NetworkTicket`, and `SoftwareTicket` extend `Ticket` and reuse its fields, setters, `toRow()`, and `toString()`. |
| **Abstraction** | `Ticket` is abstract and declares `getCategory()`, `getUrgencyScore()`, and `getDetails()` without writing them. You can't create a plain `Ticket`. |
| **Polymorphism** | `Main.viewAll()` calls `t.toRow()` on every ticket in the list. Java runs each subclass's own `getCategory()` and `getUrgencyScore()`, so one loop prints three different kinds of rows. |

## Algorithm summary (non-obvious methods)

### Urgency score: `getUrgencyScore()` in each subclass

Every score starts at `priority × 10` (from `Ticket.baseScore()`). Each subclass then adds its own bonus:

```
HardwareTicket: baseScore() + (isServer ? 10 : 0)
NetworkTicket:  baseScore() + min(usersAffected, 15)
SoftwareTicket: baseScore() + (securityRelated ? 15 : 0)
```

Examples: a critical PC scores 40, a high-priority network outage hitting 12 people scores 30 + 12 = 42, and a medium software crash scores 20. The network bonus is capped at 15, so one large outage can't outrank every critical problem forever.

### Sorted view: `HelpDesk.getSortedTickets()`

```
copy = new ArrayList of all tickets       // don't reorder the real list
sort copy using these rules, in order:
    1. an open or in-progress ticket comes before a closed one
    2. higher urgency score comes first
    3. if scores tie, lower id (older ticket) comes first
return copy
```

### Saving and loading: `HelpDesk.save()` / `HelpDesk.load()`

```
save(filename):
    open an ObjectOutputStream on the file
    write this HelpDesk object (the list and nextId go with it)

load(filename):   (static)
    if the file doesn't exist: return a new, empty HelpDesk
    try: read the object back and cast it to HelpDesk
    if reading fails: print a warning and return a new, empty HelpDesk
```

### ID numbers: `HelpDesk.generateId()`

Returns the current `nextId` (starting at 1001), then adds 1. Because `nextId` is saved with the desk, IDs keep counting up after a restart instead of starting over and creating duplicates.

### Input checking: `Main.readInt(prompt, min, max)`

```
loop forever:
    print prompt and read a line
    try to turn it into an int
    if it worked and min <= n <= max: return n
    otherwise print "Please enter a number from min to max."
```

`readLine` repeats until the line isn't blank, and `readYesNo` repeats until it gets y/yes or n/no. All three go through `nextLine()`, which saves and exits cleanly if input ends (Ctrl+D), so the program never crashes on bad input.

## Testing

`make test` runs `TicketTest`, which checks 25 things and prints PASS or FAIL for each:

- **Scores:** each type's urgency score, including the server bonus, the 15-user cap, and the security bonus
- **Validation:** bad priorities, blank fields, 0 users, and made-up statuses are all rejected
- **Sorting:** most urgent first, closed tickets last, missing IDs return `null`
- **Persistence:** after save and reload, the ticket count, subclass types, statuses, and ID counter are all kept

## Possible extensions

- Delete closed tickets
- Search tickets by keyword
- Show a count of open tickets by type
- Add notes to a ticket
- Add a login with separate technician and admin roles
