# Library Loan Manager – Test Plan

This document describes how the Library Loan Manager is tested: what is tested, with which technique, the test requirements, the test cases and their results. The business rules **R1–R9** and constraints **C1–C11** referred to below are defined in [REPORT.md](REPORT.md) (Tables 1 and 3).

## Contents
1. [How to run the tests](#1-how-to-run-the-tests)
2. [Test strategy and summary](#2-test-strategy-and-summary)
3. [Path testing](#3-path-testing)
4. [Data flow testing](#4-data-flow-testing)
5. [Integration testing](#5-integration-testing)
6. [Boundary value testing](#6-boundary-value-testing)
7. [Equivalence class testing](#7-equivalence-class-testing)
8. [Decision table testing](#8-decision-table-testing)
9. [State transition testing](#9-state-transition-testing)
10. [Use case testing](#10-use-case-testing)

---

## 1. How to run the tests

Requirements: Java 17 or newer and Maven.

```
mvn test
```

Expected result: `Tests run: 72, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

All tests are automated with **JUnit 5**. Test classes are in `src/test/java/ca/uregina/library/`, with one package per testing technique:

```
src/test/java/ca/uregina/library/
├── path/            FineCalculatorPathTest
├── dataflow/        FineCalculatorDataFlowTest
├── integration/     LoanServiceIntegrationTest
├── boundary/        BoundaryValueTest
├── equivalence/     EquivalenceClassTest
├── decisiontable/   EligibilityDecisionTableTest
├── statetransition/ BookStateTransitionTest
├── usecase/         UseCaseTest
└── testutil/        MutableClock, TestLibrary (test helpers)
```

**Test helpers.** `MutableClock` is a `java.time.Clock` that tests can set to any date, so loan periods, fines and hold expiry can be tested without waiting real days. `TestLibrary` builds a `LoanService` with its real collaborators, an in-memory repository and a `MutableClock` starting on **2026-11-01** (a book borrowed that day is due **2026-11-15**).

---

## 2. Test strategy and summary

The project follows the **V-model**: each design level is verified by a matching test level.

| V-model design level | Matching test level | Techniques used |
|---|---|---|
| Requirements (Section 2.2: rules R1–R9) | System / acceptance testing | Use case testing |
| Architecture (MVC, Section 3.3.1) | Integration testing | Integration testing (bottom-up) |
| Detailed design (individual classes) | Unit testing | Path, data flow, boundary value, equivalence class, decision table, state transition testing |

Tests were written **before** the code that makes them pass (TDD): each rule in Table 1 of REPORT.md was first written as failing tests, then implemented until the tests passed, then refactored with the tests still passing.

**Table T1: Test summary**

| Technique | Unit under test | Test class | Test cases | Result |
|---|---|---|---|---|
| Path testing | `FineCalculator.calculateFine()` | `FineCalculatorPathTest` | 5 | 5 passed |
| Data flow testing | `FineCalculator.calculateFine()` | `FineCalculatorDataFlowTest` | 5 | 5 passed |
| Integration testing | `LoanService` + `EligibilityChecker` + `FineCalculator` + `BookStateMachine` + repositories | `LoanServiceIntegrationTest` | 8 | 8 passed |
| Boundary value testing | `FineCalculator`, `EligibilityChecker`, `LoanService` | `BoundaryValueTest` | 14 | 14 passed |
| Equivalence class testing | `FineCalculator`, `Member`, `Money` | `EquivalenceClassTest` | 15 | 15 passed |
| Decision table testing | `EligibilityChecker.check()` | `EligibilityDecisionTableTest` | 9 | 9 passed |
| State transition testing | `BookStateMachine`, `Book`, `LoanService` | `BookStateTransitionTest` | 7 | 7 passed |
| Use case testing | Whole application through `LibraryController` and `ConsoleView` | `UseCaseTest` | 8 | 8 passed |
| Setup check | JUnit configuration | `SanityTest` | 1 | 1 passed |
| **Total** | | | **72** | **72 passed** |

**Checking that the tests can find faults.** To confirm the suite detects real bugs, two faults were planted on purpose (the fine cap changed from $10.00 to $9.75, and the fine block changed from "$5.00 or more" to "more than $5.00"). **9 tests failed**, across path, data flow, boundary, equivalence class, integration and use case testing, which shows the suite detects both faults. A third change (`daysLate <= 0` to `daysLate < 0`) was not detected, because it gives exactly the same result (0 days × $0.25 = $0.00); it is an *equivalent mutant*, not a missed fault.

---

## 3. Path testing

**Unit:** `FineCalculator.calculateFine(dueDate, returnDate)` (rule R3).

**Control flow graph.** Statement numbers S1–S9 are marked as comments in the source code.

```mermaid
flowchart TD
    S1{"S1: dueDate == null<br/>or returnDate == null?"}
    S2["S2: throw IllegalArgumentException"]
    S3["S3: daysLate = days between due and return"]
    S4{"S4: daysLate <= 0?"}
    S5["S5: return 0"]
    S6["S6: fine = daysLate x 25"]
    S7{"S7: fine > 1000?"}
    S8["S8: fine = 1000"]
    S9["S9: return fine"]
    S1 -- true --> S2
    S1 -- false --> S3 --> S4
    S4 -- true --> S5
    S4 -- false --> S6 --> S7
    S7 -- true --> S8 --> S9
    S7 -- false --> S9
```
_Figure T1: Control flow graph of `calculateFine()`_

**Test requirement:** cover every independent path. Cyclomatic complexity V(G) = decisions + 1 = 3 + 1 = **4** independent paths. Decision S1 has two conditions, so one extra test is added so that each condition is true at least once (condition coverage).

| ID | Path | Input (due = 2026-11-15) | Expected output | Result |
|---|---|---|---|---|
| P1 | S1(T) → S2 | due = null | IllegalArgumentException | Pass |
| P1b | S1(T) → S2 | return = null | IllegalArgumentException | Pass |
| P2 | S1(F) → S3 → S4(T) → S5 | return 2026-11-10 (5 days early) | $0.00 | Pass |
| P3 | S1(F) → S3 → S4(F) → S6 → S7(F) → S9 | return 2026-11-20 (5 days late) | $1.25 | Pass |
| P4 | S1(F) → S3 → S4(F) → S6 → S7(T) → S8 → S9 | return 2026-12-31 (46 days late) | $10.00 | Pass |

Coverage achieved: 100% statement, 100% branch, all 4 independent paths, and condition coverage of S1.

---

## 4. Data flow testing

**Unit:** `FineCalculator.calculateFine()` (same control flow graph as Figure T1).

**Definitions and uses:**

| Variable | Defined at | Used at |
|---|---|---|
| `dueDate`, `returnDate` | S0 (method parameters) | S1 (p-use), S3 (c-use) |
| `daysLate` | S3 | S4 (p-use), S6 (c-use) |
| `fine` | S6, S8 | S7 (p-use), S9 (c-use) |

(c-use = used in a computation or output; p-use = used in a decision)

**Test requirement:** **All-Uses** coverage: for every definition, at least one def-clear path to every use reached from it.

| ID | Def-use pair(s) covered | Input (due = 2026-11-15) | Expected | Result |
|---|---|---|---|---|
| DU1 | `dueDate`/`returnDate`: S0 → S1 (true) | both dates null | IllegalArgumentException | Pass |
| DU2 | `daysLate`: S3 → S4 (true); parameters S0 → S3 | return on 2026-11-15 (daysLate = 0) | $0.00 | Pass |
| DU3 | `daysLate`: S3 → S4 (false) → S6 | 1 day late | $0.25 | Pass |
| DU4 | `fine`: S6 → S7 (false) → S9 (fine **not** redefined at S8) | 40 days late (fine = 1000, not > 1000) | $10.00 | Pass |
| DU5, DU6 | `fine`: S6 → S7 (true); S8 → S9 | 41 days late | $10.00 | Pass |

DU4 and DU6 both return $10.00, but by different def-use paths: in DU4 the value used at S9 was defined at S6, and in DU6 it was defined at S8. This is exactly what data flow testing checks and path testing alone could miss.

---

## 5. Integration testing

**Units integrated:** `LoanService` with `EligibilityChecker`, `FineCalculator`, `BookStateMachine`, the entities `Member`/`Book`/`Loan`, and the repositories (`InMemoryLibraryRepository` and `FileLibraryRepository`).

**Approach: bottom-up.** The lower-level units were first unit tested on their own (Sections 3, 4 and 6–9). They were then integrated under `LoanService`, and these tests check the **interfaces** between them: that the value one unit produces is passed to and used correctly by the next.

**Test requirements:** every interface between `LoanService` and the units it calls is exercised at least once.

| ID | Interfaces exercised | Scenario | Expected | Result |
|---|---|---|---|---|
| IT1 | LoanService → EligibilityChecker → BookStateMachine → Repository | Ada borrows Dune | Loan due 2026-11-15; book BORROWED; 1 active loan | Pass |
| IT2 | LoanService → FineCalculator → Member | Dune returned 6 days late | $1.50 fine returned and added to Ada's balance; book AVAILABLE | Pass |
| IT3 | FineCalculator → Member → EligibilityChecker | Returned 20 days late ($5.00), then borrow again; pay $1.00 and borrow again | First borrow refused "Member owes $5.00 or more in fines"; after paying, borrow succeeds | Pass |
| IT4 | Clock → LoanService.refreshStates → BookStateMachine → EligibilityChecker | Day 15 with Dune unreturned, Ada tries to borrow Emma | Refused: "Member has an overdue book" | Pass |
| IT5 | LoanService reserve/return → BookStateMachine → EligibilityChecker | Bo reserves Dune, Ada returns it | ON_HOLD until 2026-11-04; Ada refused; Bo can borrow | Pass |
| IT6 | LoanService reservation rules → Repository | Ada reserves her own book; Cy reserves an already-reserved book | Both refused | Pass |
| IT7 | LoanService markLost → BookStateMachine → Member | Overdue Dune marked lost, then fines waived | $25.00 fee only (no overdue fine); loan closed; balance $0.00 after waiver | Pass |
| IT8 | LoanService → FileLibraryRepository → files on disk → new FileLibraryRepository | Borrow and late return, then "restart" by loading the files again | Book state, $0.50 balance, closed loan all reloaded; new IDs continue from 2 | Pass |

---

## 6. Boundary value testing

**Test requirement:** for every numeric limit in the business rules, test the value just below, on, and just above the boundary.

| ID | Rule | Boundary | Input | Expected | Result |
|---|---|---|---|---|---|
| B1a | R3 | fine starts after due date | 1 day early | $0.00 | Pass |
| B1b | R3 | | on the due date (0 days late) | $0.00 | Pass |
| B1c | R3 | | 1 day late | $0.25 | Pass |
| B2a | R3 | $10.00 cap reached at 40 days | 39 days late | $9.75 | Pass |
| B2b | R3 | | 40 days late | $10.00 | Pass |
| B2c | R3 | | 41 days late | $10.00 | Pass |
| B3a | R1 | overdue from day 15 | day 14 after borrowing | BORROWED | Pass |
| B3b | R1 | | day 15 after borrowing | OVERDUE | Pass |
| B4a | R2 | limit of 5 books | holds 4 books | ELIGIBLE | Pass |
| B4b | R2 | | holds 5 books | LOAN_LIMIT_REACHED | Pass |
| B5a | R4 | blocked at $5.00 owed | owes $4.99 | ELIGIBLE | Pass |
| B5b | R4 | | owes $5.00 | FINES_OWED | Pass |
| B5c | R4 | | owes $5.01 | FINES_OWED | Pass |
| B6 | R6 | 3-day hold | 3rd day of hold, then 4th day | ON_HOLD, then AVAILABLE | Pass |

---

## 7. Equivalence class testing

**Test requirement:** weak robust equivalence class testing: one test for each valid class and one for each invalid class.

**Equivalence classes:**

| Input | Valid classes | Invalid classes |
|---|---|---|
| Return date vs. due date (R3) | EC1: on or before due date<br>EC2: 1–40 days late<br>EC3: more than 40 days late | EC4: missing (null) date |
| Fine payment amount (member owes $6.00) | EC5: 0 < amount ≤ amount owed | EC6: amount ≤ 0<br>EC7: amount > amount owed |
| Money typed by the user | EC8: whole dollars or 1–2 decimals, optional "$" | EC9: not a number<br>EC10: negative<br>EC11: more than 2 decimals |
| Member registration (C6) | EC12: non-empty name and valid email | EC13: empty name<br>EC14: invalid email<br>EC15: name containing a tab |

**Test cases:**

| ID | Class | Input | Expected | Result |
|---|---|---|---|---|
| EC1 | valid | returned 3 days early | $0.00 | Pass |
| EC2 | valid | 10 days late | $2.50 | Pass |
| EC3 | valid | 60 days late | $10.00 | Pass |
| EC4 | invalid | return date = null | IllegalArgumentException | Pass |
| EC5 | valid | pay $2.50 of $6.00 | balance $3.50 | Pass |
| EC6 | invalid | pay $0.00 | rejected | Pass |
| EC7 | invalid | pay $7.00 | rejected | Pass |
| EC8 | valid | "2.50", "$3", "4.5" | 250, 300, 450 cents | Pass |
| EC9 | invalid | "abc" | rejected | Pass |
| EC10 | invalid | "-1" | rejected | Pass |
| EC11 | invalid | "1.234" | rejected | Pass |
| EC12 | valid | "Ada Lovelace", "ada@example.com" | active member, $0.00 owed | Pass |
| EC13 | invalid | name "  " | rejected | Pass |
| EC14 | invalid | "ada.example.com", "ada@example" | rejected | Pass |
| EC15 | invalid | name containing a tab | rejected | Pass |

---

## 8. Decision table testing

**Unit:** `EligibilityChecker.check()` (rules R2, R4, R6). Conditions are checked in the order shown, and the first failing condition decides the result.

| Conditions / Actions | R1 | R2 | R3 | R4 | R5 | R6 | R7 | R8 | R9 |
|---|---|---|---|---|---|---|---|---|---|
| C1: account active | F | T | T | T | T | T | T | T | T |
| C2: fines owed < $5.00 | – | F | T | T | T | T | T | T | T |
| C3: no overdue book | – | – | F | T | T | T | T | T | T |
| C4: fewer than 5 books on loan | – | – | – | F | T | T | T | T | T |
| C5: book state | – | – | – | – | Available | On hold for this member | On hold for another member | Borrowed | Lost |
| **Action** | Inactive | Fines owed | Has overdue | Limit reached | **Eligible** | **Eligible** | On hold for another | Not available | Not available |

"–" means "don't care". Rule R1 is tested with every other condition also false, to show that the inactive check really comes first.

| ID | Input | Expected | Result |
|---|---|---|---|
| R1 | inactive, owes $9.00, 5 books, overdue, book lost | ACCOUNT_INACTIVE | Pass |
| R2 | active, owes $6.00 | FINES_OWED | Pass |
| R3 | active, $0.00, has an overdue book | HAS_OVERDUE_BOOK | Pass |
| R4 | active, $0.00, no overdue, 5 books | LOAN_LIMIT_REACHED | Pass |
| R5 | all true, book AVAILABLE | ELIGIBLE | Pass |
| R6 | all true, book ON_HOLD for this member | ELIGIBLE | Pass |
| R7 | all true, book ON_HOLD for another member | ON_HOLD_FOR_ANOTHER_MEMBER | Pass |
| R8 | all true, book BORROWED | BOOK_NOT_AVAILABLE | Pass |
| R9 | all true, book LOST | BOOK_NOT_AVAILABLE | Pass |

---

## 9. State transition testing

**Unit:** the book life cycle (rule R8), defined in `BookStateMachine` and driven by `LoanService`.

```mermaid
stateDiagram-v2
    [*] --> AVAILABLE
    AVAILABLE --> BORROWED: BORROW
    BORROWED --> OVERDUE: DUE_DATE_PASSED
    BORROWED --> AVAILABLE: RETURN
    BORROWED --> ON_HOLD: RETURN_WITH_RESERVATION
    BORROWED --> LOST: MARK_LOST
    OVERDUE --> AVAILABLE: RETURN
    OVERDUE --> ON_HOLD: RETURN_WITH_RESERVATION
    OVERDUE --> LOST: MARK_LOST
    ON_HOLD --> BORROWED: BORROW (reserving member only)
    ON_HOLD --> AVAILABLE: HOLD_EXPIRED
    LOST --> [*]
```
_Figure T2: Book state transition diagram_

**State transition table** (– = invalid transition, must be rejected):

| State \ Event | BORROW | RETURN | RETURN_WITH_RESERVATION | DUE_DATE_PASSED | MARK_LOST | HOLD_EXPIRED |
|---|---|---|---|---|---|---|
| AVAILABLE | BORROWED | – | – | – | – | – |
| BORROWED | – | AVAILABLE | ON_HOLD | OVERDUE | LOST | – |
| OVERDUE | – | AVAILABLE | ON_HOLD | – | LOST | – |
| ON_HOLD | BORROWED | – | – | – | – | AVAILABLE |
| LOST | – | – | – | – | – | – |

**Test requirements:** (1) every valid transition gives the correct next state; (2) every invalid (state, event) pair is rejected; (3) every state and every transition is reached through the real application at least once.

| ID | Test | Expected | Result |
|---|---|---|---|
| ST1 | All 10 valid transitions in the table | Correct next state for each | Pass |
| ST2 | All 20 invalid (state, event) pairs | IllegalStateException for each | Pass |
| ST3 | Every event applied to a LOST book | All rejected; state stays LOST | Pass |
| ST4 | Sequence: borrow → reserve → day 15 → return → reserver borrows → return | AVAILABLE → BORROWED → OVERDUE → ON_HOLD → BORROWED → AVAILABLE | Pass |
| ST5 | Sequence: borrow → reserve → return → 4 days pass | BORROWED → ON_HOLD → AVAILABLE; reservation cleared | Pass |
| ST6 | Borrowed book marked lost; overdue book marked lost; then a member with no fines tries to borrow a lost book | Both LOST; borrow refused "Book is not available" | Pass |
| ST7 | Return, mark lost and reserve on an AVAILABLE book through LoanService | All refused; state stays AVAILABLE; no loan created | Pass |

---

## 10. Use case testing

Each use case is tested at system level: the test types the user's input into the real `LibraryController` and `ConsoleView`, then checks the screen output and the final data.

**UC1 – Borrow a book**
- *Actor:* Librarian at the desk, on behalf of a member
- *Precondition:* the member and the book exist
- *Main flow:* 1. Choose "Borrow a book". 2. Enter member ID. 3. Enter book ID. 4. System checks eligibility (R4). 5. System records the loan and shows the due date.
- *Alternative flow 4a:* member is not eligible → system shows the reason and no loan is made.

**UC2 – Return a book and pay the fine**
- *Main flow:* 1. Choose "Return a book" and enter book ID. 2. System calculates the fine (R3), shows it and adds it to the member's balance. 3. Choose "Pay a fine", enter member ID and amount. 4. System shows the remaining balance.

**UC3 – Reserve a book and collect it**
- *Main flow:* 1. Member reserves a book that is on loan (R5). 2. Borrower returns it; system shows that it is on hold and until when (R6). 3. Reserving member borrows it.
- *Alternative flow 3a:* another member tries to borrow the held book → refused with the reason.

**UC4 – Librarian administration**
- *Main flow:* 1. Librarian logs in with the PIN. 2. Adds a book. 3. Registers a member. 4. Logs out.
- *Exception flows:* admin option chosen without logging in → refused; wrong PIN → refused (R9, C5).

**UC5 – Mark a book as lost**
- *Main flow:* 1. Librarian logs in. 2. Chooses "Mark a book as lost" and enters book ID. 3. System marks it LOST and charges the $25.00 fee (R7).

**UC6 – Invalid input**
- *Flow:* user types an unknown menu option, a non-numeric ID, an ID that does not exist, and an invalid amount → each is reported with a clear message and the program keeps running (objective "Reliable").

| ID | Use case / flow | Input typed | Expected output | Result |
|---|---|---|---|---|
| UC1 | UC1 main flow | 3, 1, 1, 0 | "OK: Book #1 lent to member #1. Due 2026-11-15"; book BORROWED | Pass |
| UC1-A | UC1 alt. flow 4a (owes $5.00) | 3, 1, 1, 0 | "ERROR: Member owes $5.00 or more in fines"; book still AVAILABLE | Pass |
| UC2 | UC2 (returned 4 days late) | 4, 1, 7, 1, 1.00, 0 | "Fine charged: $1.00"; "Remaining balance: $0.00" | Pass |
| UC3 | UC3 main + alt. flow 3a | 5,2,1 / 4,1 / 3,1,1 / 3,2,1 / 0 | reserved; "on hold until 2026-11-04"; "ERROR: Book is on hold for another member"; lent to member #2 | Pass |
| UC4 | UC4 main flow | 8, PIN, 9, Hamlet, William Shakespeare, 11, Cy, cy@example.com, 8, 0 | logged in; book #3 added; member #3 registered; logged out | Pass |
| UC4-E | UC4 exception flows | 9, 8, 0000, 9, 0 | "ERROR: Librarian login required"; "ERROR: Incorrect PIN"; no book added | Pass |
| UC5 | UC5 main flow | 8, PIN, 13, 2, 0 | "marked lost. Replacement fee of $25.00 charged."; balance $25.00 | Pass |
| UC6 | UC6 | abc / 3, one / 3, 99, 1 / 7, 1, -5 / 0 | "Unknown option: abc"; "Member ID must be a whole number"; "No member with ID 99"; "Amount must be a number like 4.75"; "Goodbye." | Pass |
