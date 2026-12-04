# ENSE 375 – Software Testing and Validation

## Library Loan Manager

**Oluwatobiloba Michael Akinmade** (UofR ID: 200498297)

University of Regina — Faculty of Engineering and Applied Science

> **Note:** This project is completed individually, with the instructor's approval.

**Quick start:** `mvn test` runs all 72 tests. `mvn compile` and then `java -cp target/classes ca.uregina.library.Main` starts the app (default librarian PIN: 1234). The full user guide is in [Appendix A](#appendix-a-user-guide), and the test plan is in [TESTING.md](TESTING.md).

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Design Problem](#2-design-problem)
   - 2.1 [Problem Definition](#21-problem-definition)
   - 2.2 [Design Requirements](#22-design-requirements)
     - 2.2.1 [Functions](#221-functions)
     - 2.2.2 [Objectives](#222-objectives)
     - 2.2.3 [Constraints](#223-constraints)
3. [Solution](#3-solution)
   - 3.1 [Solution 1](#31-solution-1)
   - 3.2 [Solution 2](#32-solution-2)
   - 3.3 [Final Solution](#33-final-solution)
     - 3.3.1 [Components](#331-components)
     - 3.3.2 [Environmental, Societal, Safety, and Economic Considerations](#332-environmental-societal-safety-and-economic-considerations)
     - 3.3.3 [Test Cases and Results](#333-test-cases-and-results)
     - 3.3.4 [Limitations](#334-limitations)
4. [Team Work](#4-team-work)
5. [Project Management](#5-project-management)
6. [Conclusion and Future Work](#6-conclusion-and-future-work)
7. [References](#7-references)
8. [Appendix](#8-appendix)

### List of Figures
- Figure 1: Structure of Solution 1 (single class)
- Figure 2: Structure of Solution 2 (basic MVC)
- Figure 3: Block diagram of the final solution
- Figure 4: Gantt chart

### List of Tables
- Table 1: Library business rules
- Table 2: Design objectives and how they are measured
- Table 3: Design constraints
- Table 4: Design selection criteria and weights
- Table 5: Weighted decision matrix for Solutions 1 and 2
- Table 6: Weighted decision matrix for all three solutions
- Table 7: Components, their purpose and how each is tested
- Table 8: How the final solution meets each constraint
- Table 9: Test results by technique
- Table 10: Task schedule and critical path analysis

---

## 1. Introduction

Small libraries such as school libraries, community libraries and departmental reading rooms often manage their book loans with paper sign-out sheets or simple spreadsheets. These methods depend on staff applying the borrowing rules by hand: checking how many books a member already has, working out how many days a book is overdue, calculating the fine, and remembering who has reserved a book that is currently on loan. When rules are applied by hand they are applied inconsistently, fines are miscalculated, overdue books go unnoticed, and members lose trust in the system.

The **Library Loan Manager** is a Java console application that automates these tasks. It keeps a record of books and members, lets staff borrow, return and reserve books, tracks the status of every book (available, borrowed, reserved, overdue or lost), enforces borrowing limits, and calculates overdue fines using fixed, documented rules.

Because the rules decide whether a member can borrow a book and how much they pay, the application must behave correctly at every boundary, such as the last day before a book becomes overdue, or a member at the exact borrowing limit. For this reason, the main goal of this project is not only to build the application but to **design an optimal test suite for it**. The application is developed using:

- **Test-Driven Development (TDD):** tests are written before the code that makes them pass.
- **Model-View-Controller (MVC) architecture:** the business rules (Model) are separated from the console interface (View) and the input handling (Controller), so the rules can be tested on their own.
- **JUnit 5 and Maven:** for writing and running automated test cases.
- **The V-model software development lifecycle:** each design stage is paired with a matching level of testing.

The application is tested using path testing, data flow testing, integration testing, boundary value testing, equivalence class testing, decision table testing, state transition testing and use case testing. The full test plan is in [TESTING.md](TESTING.md).

**Overview of this report:**
- **Section 2** defines the design problem and the functions, objectives and constraints the solution must meet.
- **Section 3** describes the solutions considered, how the design was improved through iterations, and the final solution with its components, design considerations, test results and limitations.
- **Section 4** records the progress meetings held during the project.
- **Section 5** presents the project schedule as a Gantt chart with the critical path.
- **Section 6** summarizes what was achieved and recommends future improvements.

---

## 2. Design Problem

This section has the following two subsections:

### 2.1 Problem Definition

Small libraries that track loans manually or in spreadsheets cannot reliably enforce their borrowing rules. Staff must work out by hand whether a member is allowed to borrow, when a book becomes overdue and how much the fine should be, which leads to inconsistent decisions, incorrect fines, members holding more books than allowed, and lost track of reserved or overdue books.

**Problem statement:** Design, develop and systematically test a library loan management application that records books and members, supports borrowing, returning and reserving books, enforces borrowing limits, tracks the status of each book, and calculates overdue fines correctly and consistently. The application must be built so that every borrowing rule, fine calculation and status change can be verified through automated tests.

### 2.2 Design Requirements

The design requirements are based on the library rules in Table 1. These rules define exactly how the application must behave, so they are also the main source of the test requirements in [TESTING.md](TESTING.md).

**Table 1: Library business rules**

| ID | Rule |
|---|---|
| R1 | The loan period is **14 days**. A book returned on day 14 or earlier is on time; from day 15 it is overdue. |
| R2 | A member may hold at most **5 books** on loan at the same time. |
| R3 | The overdue fine is **$0.25 per day late**, capped at **$10.00 per book**. |
| R4 | A member **cannot borrow** if their account is inactive, if they owe **$5.00 or more** in unpaid fines, if they have any overdue book, or if they already hold 5 books. |
| R5 | A book can only be reserved while it is on loan, and only **one reservation** per book is allowed. A member cannot reserve a book they already have. |
| R6 | When a reserved book is returned, it is **held for 3 days** for the member who reserved it. Only that member can borrow it during the hold. After 3 days the hold expires and the book becomes available. |
| R7 | A librarian can mark a borrowed or overdue book as **lost**. The member is charged a flat **$25.00** replacement fee instead of the overdue fine. |
| R8 | Every book is always in exactly one state: **Available, Borrowed, Overdue, On Hold** or **Lost**. |
| R9 | Only a librarian (logged in with a PIN) can add or remove books, register or deactivate members, mark books as lost, or waive fines. |

This section has the following three subsections:

#### 2.2.1 Functions

The application must:

1. **Register** members and **deactivate** member accounts.
2. **Add**, **remove** and **search for** books in the catalogue.
3. **Lend** a book to a member after **checking** that the member is eligible (R2, R4).
4. **Return** a book and **calculate** any overdue fine (R1, R3).
5. **Reserve** a book that is on loan and **hold** it for the reserving member when it is returned (R5, R6).
6. **Track** and **update** the state of every book (R8).
7. **Mark** a book as lost and **charge** the replacement fee (R7).
8. **Record** fine payments and **display** a member's loans and balance.
9. **Authenticate** the librarian before allowing administrative actions (R9).
10. **Save** all data to a file after every transaction and **load** it when the application starts.

#### 2.2.2 Objectives

**Table 2: Design objectives and how they are measured**

| Objective | Description | How it is measured |
|---|---|---|
| **Correct** | Borrowing decisions, fines and state changes always follow the rules in Table 1. | All test cases in TESTING.md pass. |
| **Testable** | Business rules can be tested on their own, without the console interface or the real system clock. | Every business rule R1–R9 is checked by at least one automated JUnit test that runs with a test clock and no console. |
| **Reliable** | No data is lost and invalid input does not crash the application. | Data survives a restart; every invalid input test produces an error message instead of an exception. |
| **Maintainable** | Code is cleanly split into Model, View and Controller and is well commented. | No business logic in View classes; every public method has a comment. |
| **Usable** | Menus and messages are clear, and every refusal explains why. | Every rejected action (for example "owes $5.00 or more") displays its reason. |
| **Lightweight** | Runs on any ordinary laptop with no extra software beyond Java. | Starts and runs with only Java 17 installed. |

#### 2.2.3 Constraints

Each constraint is either satisfied or not. The constraints cover all six design constraint categories in the project description.

**Table 3: Design constraints**

| # | Category | Constraint |
|---|---|---|
| C1 | Technical | The application must be written in Java 17 using the MVC architecture, as a console application. |
| C2 | Technical | The application must be developed with TDD, and all tests must be automated with JUnit 5 and run with `mvn test`. |
| C3 | Technical | The test suite must include path, data flow, integration, boundary value, equivalence class, decision table, state transition and use case testing. |
| C4 | Economic | The application must cost $0 to build and run: only free, open-source tools, and no paid database server or hosting. |
| C5 | Regulatory compliance (Security and Access) | Administrative actions (R9) must require the librarian PIN, and the PIN must not be stored in plain text. |
| C6 | Regulatory compliance (Privacy) | The application must store only the personal information needed to run loans (member ID, name and email), following the "limiting collection" principle of Canada's federal privacy law, PIPEDA [1]. |
| C7 | Reliability | Data must be saved to file after every transaction so that no completed transaction is lost if the application closes unexpectedly. |
| C8 | Sustainability and Environmental | The application must run offline on existing hardware and store data in plain-text files, so it needs no servers or new equipment. |
| C9 | Ethics | The same rules must apply to every member, fines must be capped (R3), and every fine must be shown to the member with how it was calculated. |
| C10 | Societal Impact | Fines must be capped and borrowing must only be blocked for clear, stated reasons, so that access to books is not unfairly restricted. |
| C11 | Time | The project must be completed by one developer by the final submission deadline of December 7, 2026. |

---

## 3. Solution

The design was developed iteratively following the V-model: each design was checked against the requirements in Section 2.2 and, most importantly, against how well it could be **tested**. Each solution below was judged on whether its rules could be tested in isolation, whether date-based behaviour (loan periods and fines) could be tested without waiting real days, and whether the design satisfied the constraints in Table 3. The weaknesses found in each solution drove the changes made in the next one.

The solutions are compared with a weighted decision matrix. The criteria and weights are shown in Table 4. **Testability has the highest weight** because the main objective of this project is to design an optimal test suite, and a design that cannot be tested cannot be shown to be correct.

**Table 4: Design selection criteria and weights**

| Criterion | Weight | Why it matters | Linked requirement |
|---|---|---|---|
| Testability | 30% | Rules must be testable in isolation, including date-based rules, with all eight testing techniques. | Objective "Testable"; C2, C3 |
| Correctness of rule enforcement | 20% | Borrowing decisions, fines and book states must always follow Table 1. | Objective "Correct"; R1–R9 |
| Reliability | 15% | No completed transaction may be lost, and invalid input must not crash the program. | Objective "Reliable"; C7 |
| Maintainability | 15% | Clean MVC separation makes changes and new tests easy. | Objective "Maintainable"; C1 |
| Security and privacy | 10% | Admin actions must be protected and personal data minimized. | C5, C6 |
| Cost and development effort | 10% | Must cost $0 and be achievable by one developer before the deadline. | C4, C11 |

Each solution is scored from **1 (poor)** to **5 (excellent)** on each criterion. The weighted score is the sum of score × weight.

### 3.1 Solution 1

**Description:** A single-class console program. One class, `LibraryApp`, holds the lists of books and members in static variables, reads input with a `Scanner`, prints menus, and contains all the borrowing, fine and reservation logic inside large `switch` blocks in `main()`. Book status is held in a `String` field (for example `"borrowed"`). Fines are calculated with `LocalDate.now()`, and data is written to a file only when the user chooses "Exit".

```mermaid
classDiagram
    class LibraryApp {
        -static List~Book~ books
        -static List~Member~ members
        +main(args)
        -borrowBook()
        -returnBook()
        -calculateFine()
        -saveOnExit()
    }
```
_Figure 1: Structure of Solution 1 (single class)_

**Why it was not selected (testing perspective):**
- **Rules cannot be unit tested on their own.** Borrowing and fine logic is mixed with `Scanner` input and `System.out` output, so a JUnit test would have to fake keyboard input and read printed text to check a single rule.
- **Date-based rules cannot be tested reliably.** Because fines use `LocalDate.now()`, a test cannot place a book at exactly day 14 or day 15 without waiting real days. Boundary value testing of R1 and R3 is impossible.
- **Path and data flow testing are impractical.** The large `main()` method has a very high number of paths, and its variables are shared through static fields, so def-use pairs are hard to isolate.
- **There are no separate units**, so there is nothing to integration test.
- **State transition testing is unreliable.** A `String` status allows invalid values (for example a typo such as `"borowed"`), so the rule that every book is always in exactly one valid state (R8) cannot be guaranteed.
- **Constraints not met:** C1 (no MVC), C2 (TDD not practical), C5 (no librarian PIN), C7 (data lost if the program closes before "Exit").

### 3.2 Solution 2

**Description:** An improved design that introduces the MVC architecture. The Model has `Book`, `Member` and a `Library` class that holds all collections and all rules. `ConsoleView` handles all input and output, and `LibraryController` connects the two. A librarian PIN is added for admin actions.

```mermaid
classDiagram
    LibraryController --> ConsoleView
    LibraryController --> Library
    Library --> Book
    Library --> Member
    class Library {
        +borrow(memberId, bookId)
        +returnBook(bookId)
        +reserve(memberId, bookId)
        +calculateFine(loan)
        +saveToFile()
    }
    class Book {
        -boolean isBorrowed
        -boolean isReserved
        -boolean isLost
    }
```
_Figure 2: Structure of Solution 2 (basic MVC)_

**Improvements over Solution 1:** The rules are no longer mixed with console input and output, so most of them can now be called directly from JUnit tests. Controller and View are separate units, which makes some integration testing possible. Admin actions are protected by a PIN.

**Why it was not selected (testing perspective):**
- **Date-based rules are still untestable.** `Library` still calls `LocalDate.now()` internally, so the day 14/15 loan boundary, the $10.00 fine cap and the 3-day hold expiry still cannot be tested deterministically.
- **`Library` is a "god class".** Eligibility checks, fine calculation, reservations and file saving are all in one class. Tests for one rule depend on the whole class, faults are hard to locate, and integration testing between smaller units is not possible.
- **Book state is held in three booleans.** `isBorrowed`, `isReserved` and `isLost` allow impossible combinations (for example, borrowed and lost at the same time), and there is no single place that enforces the allowed transitions. State transition testing cannot show that invalid transitions are rejected.
- **Tests depend on real files.** Because `Library` saves directly to a file, every test reads and writes the real data file, which makes tests slow and lets one test affect another.
- **Constraints not met:** C5 (the PIN is stored in plain text in the data file) and C7 (data is still saved only on exit).

**Table 5: Weighted decision matrix for Solutions 1 and 2**

| Criterion | Weight | Solution 1 score | Solution 1 weighted | Solution 2 score | Solution 2 weighted |
|---|---|---|---|---|---|
| Testability | 30% | 1 | 0.30 | 3 | 0.90 |
| Correctness of rule enforcement | 20% | 2 | 0.40 | 3 | 0.60 |
| Reliability | 15% | 1 | 0.15 | 2 | 0.30 |
| Maintainability | 15% | 1 | 0.15 | 3 | 0.45 |
| Security and privacy | 10% | 1 | 0.10 | 2 | 0.20 |
| Cost and development effort | 10% | 5 | 0.50 | 4 | 0.40 |
| **Total** | **100%** | | **1.60 / 5** | | **2.85 / 5** |

Solution 2 is a clear improvement, mainly because MVC makes the rules testable on their own. However, it still fails constraints C5 and C7, and its untestable date logic, god class and boolean-based book state block four of the required testing techniques (boundary value, decision table, state transition and integration testing). These weaknesses define the goals for the final solution (Section 3.3):

1. Inject the date through a `java.time.Clock` so tests can set any date.
2. Split `Library` into small single-purpose classes (for example a fine calculator, an eligibility checker and a loan service) that can each be unit tested and then integration tested together.
3. Replace the booleans with a single `BookState` enum and one method that allows only the valid transitions.
4. Save through a repository interface, so tests can use an in-memory version and the application saves to file after every transaction.
5. Store only a hash of the librarian PIN.

### 3.3 Final Solution

**Description:** Solution 3 keeps the MVC architecture of Solution 2 and applies the five fixes listed at the end of Section 3.2:

1. **Injectable clock.** `LoanService` gets today's date from a `java.time.Clock` passed in when it is created. The application uses the system clock; tests use a `MutableClock` set to any date, so the day 14/15 boundary, the fine cap and the hold expiry can all be tested instantly and repeatably.
2. **Small single-purpose classes.** The Solution 2 "god class" is split into `FineCalculator` (fines only), `EligibilityChecker` (borrowing decision only), `BookStateMachine` (state rules only) and `LoanService` (coordinates a transaction). Each can be unit tested on its own and then integration tested together.
3. **One `BookState` enum and one transition method.** `BookStateMachine.next(state, event)` is the only place states change. Impossible combinations cannot exist, and every invalid transition throws an exception that can be tested.
4. **Repository interface.** `LoanService` saves through a `LibraryRepository` interface. Tests use the fast `InMemoryLibraryRepository`; the application uses `FileLibraryRepository`, which writes the data files after **every** transaction.
5. **Hashed PIN.** Only the SHA-256 hash of the librarian PIN is stored.

Money is also stored as whole **cents** (`long`) instead of `double`, so fines such as $0.25 × 39 = $9.75 are always exact.

**Table 6: Weighted decision matrix for all three solutions**

| Criterion | Weight | Solution 1 | Solution 2 | Solution 3 | Reason for Solution 3's score |
|---|---|---|---|---|---|
| Testability | 30% | 1 | 3 | **5** | Every rule is testable in isolation with a test clock; all 8 techniques applied |
| Correctness of rule enforcement | 20% | 2 | 3 | **5** | One class per rule; state machine forbids invalid states; 72 tests pass |
| Reliability | 15% | 1 | 2 | **5** | Saved after every transaction using safe temporary-file writes; invalid input never crashes |
| Maintainability | 15% | 1 | 3 | **4** | Clean MVC and small classes, but more classes to understand |
| Security and privacy | 10% | 1 | 2 | **4** | PIN hashed and minimal personal data, but one shared PIN with a simple hash (see 3.3.4) |
| Cost and development effort | 10% | 5 | 4 | **3** | Still $0, but the most design and coding effort |
| **Weighted total (out of 5)** | **100%** | **1.60** | **2.85** | **4.55** | |

Solution 3 scores highest. It costs more development effort than Solutions 1 and 2, but it is the only design that satisfies every constraint in Table 3 and allows every required testing technique to be applied. It was therefore selected and implemented.

#### 3.3.1 Components

```mermaid
flowchart LR
    User((Librarian / user)) <--> V[ConsoleView<br/><i>View</i>]
    V <--> C[LibraryController<br/><i>Controller</i>]
    C --> LS[LoanService]
    C --> PA[PinAuthenticator]
    subgraph Model
        LS --> EC[EligibilityChecker]
        LS --> FC[FineCalculator]
        LS --> SM[BookStateMachine]
        LS --> R[[LibraryRepository]]
        LS --> CL[Clock]
        R --> E["Book · Member · Loan"]
        R -.implemented by.-> FR[FileLibraryRepository]
        R -.implemented by.-> MR[InMemoryLibraryRepository]
    end
    C --> R
    FR <--> F[(books.tsv<br/>members.tsv<br/>loans.tsv)]
```
_Figure 3: Block diagram of the final solution_

**Table 7: Components, their purpose and how each is tested**

| Component | MVC layer | Purpose | Testing method(s) |
|---|---|---|---|
| `FineCalculator` | Model | Calculates the overdue fine: $0.25/day, capped at $10.00 (R3) | Path, data flow, boundary value, equivalence class |
| `EligibilityChecker` | Model | Decides whether a member may borrow and why not (R2, R4, R6) | Decision table, boundary value |
| `BookStateMachine`, `BookState`, `BookEvent` | Model | Defines the only allowed book state changes (R8) | State transition |
| `Book`, `Member`, `Loan`, `Money` | Model | Data entities with input validation; money in cents | Equivalence class, boundary value |
| `LoanService` | Model | Carries out borrow, return, reserve, mark lost, pay and waive (R1–R7) using an injected clock | Integration, state transition, boundary value |
| `LibraryRepository`, `InMemoryLibraryRepository`, `FileLibraryRepository` | Model | Stores data; the file version saves after every transaction (C7) | Integration (save and reload) |
| `PinAuthenticator` | Model | Checks the librarian PIN against its SHA-256 hash (R9, C5) | Use case (correct and wrong PIN) |
| `ConsoleView` | View | All menus, prompts and messages; no business logic | Use case |
| `LibraryController` | Controller | Reads the menu choice, calls the Model, shows the result; turns every error into a message | Use case |
| `Main` | — | Connects all the parts and starts the program | Manual run (see Appendix A) |

#### 3.3.2 Environmental, Societal, Safety, and Economic Considerations

**Table 8: How the final solution meets each constraint**

| # | Constraint | How the design meets it | Met? |
|---|---|---|---|
| C1 | Java 17, MVC, console | Separate `model`, `view` and `controller` packages; no business logic in the View | Yes |
| C2 | TDD, JUnit 5, `mvn test` | Tests written first for each rule; 72 automated JUnit 5 tests run with `mvn test` | Yes |
| C3 | All 8 testing techniques | One test class per technique (see TESTING.md) | Yes |
| C4 | Economic: $0 | Only free, open-source tools (Java, Maven, JUnit 5, Git, GitHub); no database server or hosting | Yes |
| C5 | Security and access | Admin menu options refused unless logged in; only the SHA-256 hash of the PIN is stored | Yes |
| C6 | Privacy | A member record holds only ID, name and email | Yes |
| C7 | Reliability | `commit()` after every transaction; each file is written to a temporary file and then moved into place, so a crash cannot leave a half-written file | Yes |
| C8 | Sustainability and environment | Runs offline on any existing computer; data in small plain-text files; no servers or new equipment | Yes |
| C9 | Ethics | The same `EligibilityChecker` rules apply to every member; every fine message states how it was calculated | Yes |
| C10 | Societal impact | Fines capped at $10.00 per book; every refusal states its reason | Yes |
| C11 | Time | Code and tests completed; final submission due December 7, 2026 | On track |

- **Economic:** the whole solution was built and runs at no cost. A small library can use it on a computer it already has, with no licence, server or hosting fees.
- **Environmental:** no new hardware, servers or cloud services are needed, and the data files are a few kilobytes, so energy use and electronic waste are minimal.
- **Societal and ethical:** libraries give everyone access to books. The fine cap, the clear reason for every refusal and the identical rules for every member keep the system fair and stop small debts from locking people out. Fines can be waived by a librarian for cases that need discretion.
- **Safety and reliability:** "safety" for this software means protecting members' data and not losing records. Data is saved after every transaction; invalid input produces an error message instead of a crash (tested in UC6); admin actions need the PIN; and only the minimum personal information is kept.

#### 3.3.3 Test Cases and Results

The full test plan, with the test requirements and every test case for each technique, is in **[TESTING.md](TESTING.md)**. Tests were written before the code (TDD) and run with `mvn test`.

**Table 9: Test results by technique**

| Technique | Unit(s) tested | Test cases | Passed |
|---|---|---|---|
| Path testing | `FineCalculator.calculateFine()` | 5 | 5 |
| Data flow testing (All-Uses) | `FineCalculator.calculateFine()` | 5 | 5 |
| Integration testing (bottom-up) | `LoanService` with its collaborators and both repositories | 8 | 8 |
| Boundary value testing | Fine, loan period, loan limit, fine block, hold period | 14 | 14 |
| Equivalence class testing | Fine, payment, money input, member registration | 15 | 15 |
| Decision table testing | `EligibilityChecker.check()` | 9 | 9 |
| State transition testing | Book life cycle (all 30 state/event pairs) | 7 | 7 |
| Use case testing | Whole application through Controller and View | 8 | 8 |
| JUnit setup check | — | 1 | 1 |
| **Total** | | **72** | **72** |

**Execution.** Every test is an automated JUnit 5 test. Each test builds its own fresh data (in-memory repository and test clock), so tests do not depend on each other or on the order they run in. Use case tests type scripted input into the real Controller and View and check the text printed on screen.

**Fault detection check.** To confirm the tests can find real faults, two bugs were planted on purpose: changing the fine cap to $9.75, and changing the fine block from "$5.00 or more" to "more than $5.00". **9 tests failed** across six techniques, so both bugs were caught (details in TESTING.md, Section 2).

#### 3.3.4 Limitations

- **Console only.** There is no graphical or web interface, which may be less friendly for some staff.
- **One shared librarian PIN.** There are no individual staff accounts, so the system cannot record which librarian performed an action. The PIN is hashed with plain SHA-256 and no salt, which is weaker than a dedicated password-hashing method. The default PIN is 1234 until it is changed with `--set-pin`.
- **Single user at a time.** The data files are not designed for several computers to use at once.
- **No notifications.** Members are not emailed about due dates, overdue books or holds.
- **Simplified rules.** There are no loan renewals, no member types with different limits, and the lost-book fee is the same $25.00 for every book.
- **Dates come from the computer's clock.** If the computer's date is wrong, due dates and fines will be wrong.
- **No coverage tool.** Coverage was planned by hand (Sections 3 and 4 of TESTING.md) but not measured with a code coverage tool such as JaCoCo.

---

## 4. Team Work

This project is completed by one student, with the instructor's approval. Because there is no team, the task-distribution meetings in the template are replaced by **progress reviews**: one at the end of each working session, recorded in the template's format, plus check-ins with the instructor.

### 4.1 Progress Review 1

**Time:** November 29, 2026, 9:45 pm to 11:00 pm

**Agenda:** Choose the project topic and set up the repository

| Team Member | Previous Task | Completion State | Next Task |
|---|---|---|---|
| Oluwatobiloba Akinmade | N/A | N/A | Choose topic (Library Loan Manager); set up public GitHub repository, Maven and JUnit 5 |

### 4.2 Progress Review 2

**Time:** November 30, 2026, 12:00 am to 1:00 am

**Agenda:** Review of setup; Deliverables 1–3

| Team Member | Previous Task | Completion State | Next Task |
|---|---|---|---|
| Oluwatobiloba Akinmade | Repository and Maven setup | 100% | Problem definition (2.1), design requirements (2.2), business case, Solutions 1 and 2 (3.1–3.2) |

### 4.3 Progress Review 3

**Time:** December 4, 2026, from 2:00 am

**Agenda:** Review of Deliverables 1–3; implementation and testing (Deliverable 4)

| Team Member | Previous Task | Completion State | Next Task |
|---|---|---|---|
| Oluwatobiloba Akinmade | Sections 2.1, 2.2, 3.1, 3.2 and business case | 100% | Final solution code with TDD, test suite, TESTING.md, Section 3.3 |

### 4.4 Instructor Check-ins

_Add each check-in with the instructor (for example, approval to complete the project individually) in the same format: date, time, agenda and outcome._

---

## 5. Project Management

The project was planned from November 29 to the final submission on December 7, 2026. Table 10 lists each task with its duration, predecessors, earliest and latest start and finish (in project days, day 0 = November 29), and slack. Slack is the number of days a task can be delayed without delaying the whole project (slack = latest start − earliest start). Tasks with zero slack form the **critical path**.

**Table 10: Task schedule and critical path analysis**

| ID | Task | Duration (days) | Predecessors | ES | EF | LS | LF | Slack | Critical? | Status |
|---|---|---|---|---|---|---|---|---|---|---|
| A | Set up GitHub repository and Maven project | 1 | – | 0 | 1 | 0 | 1 | 0 | Yes | Done Nov 29 |
| B | Problem definition and design requirements (D1, D2) | 1 | A | 1 | 2 | 1 | 2 | 0 | Yes | Done Nov 30 |
| C | Business case | 1 | B | 2 | 3 | 8 | 9 | 6 | No | Done Nov 30 |
| D | Solutions 1 and 2, decision matrix (D3) | 1 | B | 2 | 3 | 2 | 3 | 0 | Yes | Done Nov 30 |
| E | Model classes with TDD unit tests | 2 | D | 3 | 5 | 3 | 5 | 0 | Yes | Done Dec 4 |
| F | View and Controller | 1 | E | 5 | 6 | 5 | 6 | 0 | Yes | Done Dec 4 |
| G | Integration and use case tests | 1 | F | 6 | 7 | 6 | 7 | 0 | Yes | Done Dec 4 |
| H | TESTING.md test plan | 1 | G | 7 | 8 | 8 | 9 | 1 | No | Done Dec 4 |
| I | REPORT.md Sections 3.3, 5, 6 | 1 | G | 7 | 8 | 7 | 8 | 0 | Yes | Done Dec 4 |
| J | Presentation slides | 1 | I | 8 | 9 | 8 | 9 | 0 | Yes | Done Dec 4 |
| K | Final submission (email commit hash) – milestone | 0 | C, H, I, J | 9 | 9 | 9 | 9 | 0 | Yes | Due Dec 7 |

**Critical path:** A → B → D → E → F → G → I → J → K (9 days). Any delay to these tasks delays the final submission. Task C (business case) has 6 days of slack and task H (TESTING.md) has 1 day.

**Progress against the plan:** Tasks B–D finished one day early (all on November 30). The Model, View and Controller (E–G) started one day late, on December 4, but E–I were all completed that day, which brought the project back ahead of the planned critical path. The presentation slides (J) were also completed on December 4, three days ahead of plan, leaving only the final submission (K).

```mermaid
gantt
    title Library Loan Manager - Project Schedule
    dateFormat YYYY-MM-DD
    axisFormat %b %d
    section Deliverables 1-3
    A Repository setup                 :done, crit, a, 2026-11-29, 1d
    B Problem definition and requirements :done, crit, b, after a, 1d
    C Business case                    :done, c, after b, 1d
    D Solutions 1 and 2                :done, crit, d, after b, 1d
    section Deliverable 4
    E Model classes with TDD           :done, crit, e, after d, 2d
    F View and Controller              :done, crit, f, after e, 1d
    G Integration and use case tests   :done, crit, g, after f, 1d
    H TESTING.md                       :done, h, after g, 1d
    I REPORT.md 3.3, 5, 6              :done, crit, i, after g, 1d
    J Presentation slides              :done, crit, j, after i, 1d
    K Final submission                 :milestone, crit, k, 2026-12-07, 0d
```
_Figure 4: Gantt chart (planned dates; critical tasks highlighted)_

---

## 6. Conclusion and Future Work

**Summary.** The Library Loan Manager was designed, built and tested as a Java console application using TDD, the MVC architecture and JUnit 5. The design went through three iterations. Each iteration was driven mainly by testability, and a weighted decision matrix scored the final design 4.55/5, compared with 1.60 and 2.85 for the earlier designs.

**Functions achieved.** All ten functions in Section 2.2.1 are implemented: registering and deactivating members; adding, removing and searching books; lending with eligibility checks; returning with fine calculation; reserving with a 3-day hold; tracking book states; marking books lost; recording payments and showing member accounts; librarian authentication; and saving after every transaction.

**Objectives achieved.**
- **Correct:** all 72 tests pass.
- **Testable:** every rule R1–R9 has automated tests that run with a test clock and no console.
- **Reliable:** data is saved after each transaction and reloads correctly (IT8); invalid input never crashes the program (UC6).
- **Maintainable:** clean MVC packages, and every class and public method is commented.
- **Usable:** every refusal states its reason.
- **Lightweight:** needs only Java.

All constraints C1–C10 are satisfied, and C11 is on track.

**Testing requirements.** All eight required techniques were applied: path, data flow, integration, boundary value, equivalence class, decision table, state transition and use case testing. A fault-seeding check showed the suite detects planted bugs.

**Future work.**
- Individual librarian accounts with salted password hashing (for example bcrypt) and a log of who did what.
- Email reminders before due dates and when a held book is ready.
- Loan renewals and member types with different limits and loan periods.
- A graphical or web interface; the MVC design means only the View and Controller need to change.
- A database such as SQLite for multiple simultaneous users. Only a new `LibraryRepository` implementation is needed.
- Measured code coverage with JaCoCo, and parameterized tests to reduce repetition.

---

## 7. References

[1] Office of the Privacy Commissioner of Canada, "PIPEDA Fair Information Principle 4 – Limiting Collection," [Online]. Available: https://www.priv.gc.ca/en/privacy-topics/privacy-laws-in-canada/the-personal-information-protection-and-electronic-documents-act-pipeda/p_principle/principles/p_collection/. [Accessed: Nov. 30, 2026].

---

## 8. Appendix

### Appendix A: User Guide

**Requirements:** Java 17 or newer, and Maven.

**Build and test:**
```
mvn test
```

**Run the application** (from the project folder):
```
mvn compile
java -cp target/classes ca.uregina.library.Main
```

Data is saved in a `data` folder in the folder you run the program from (`books.tsv`, `members.tsv`, `loans.tsv`, and `librarian.pin`, which holds the PIN hash). The `data` folder is not uploaded to GitHub.

**Librarian PIN:** the first time the program runs, the PIN is set to **1234**. Change it with:
```
java -cp target/classes ca.uregina.library.Main --set-pin 5678
```
(4 to 8 digits; only its hash is saved.)

**Menu:**

| Option | Action | Who |
|---|---|---|
| 1 | List all books with their state | Anyone |
| 2 | Search books by title or author | Anyone |
| 3 | Borrow a book (enter member ID and book ID) | Anyone |
| 4 | Return a book (shows any fine) | Anyone |
| 5 | Reserve a book that is on loan | Anyone |
| 6 | View a member's account: balance and books on loan | Anyone |
| 7 | Pay a fine (e.g. `2.50`) | Anyone |
| 8 | Librarian login / logout | Librarian |
| 9 | Add a book | Librarian |
| 10 | Remove a book (only if available or lost) | Librarian |
| 11 | Register a member (name and email) | Librarian |
| 12 | Deactivate a member | Librarian |
| 13 | Mark a book as lost ($25.00 fee) | Librarian |
| 14 | Waive a member's fines | Librarian |
| 15 | List all members | Librarian |
| 0 | Exit | Anyone |

**Example session:** log in (8, PIN), add a book (9), register a member (11), then lend the book (3). The due date is 14 days later. If it is returned late (4), the fine of $0.25 per day (maximum $10.00) is shown and added to the member's account.

**Project structure:**
```
src/main/java/ca/uregina/library/
├── Main.java            starts the program
├── model/               business rules, entities, storage
├── view/                ConsoleView
└── controller/          LibraryController
src/test/java/ca/uregina/library/   one package per testing technique (see TESTING.md)
```
