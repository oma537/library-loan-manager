# ENSE 375 – Software Testing and Validation

## Library Loan Manager

**Oluwatobiloba Michael Akinmade** (UofR ID: 200498297)

University of Regina — Faculty of Engineering and Applied Science

> **Note:** This project is completed individually, with the instructor's approval.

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

### List of Tables
- Table 1: Library business rules
- Table 2: Design objectives and how they are measured
- Table 3: Design constraints
- Table 4: Design selection criteria and weights
- Table 5: Weighted decision matrix for Solutions 1 and 2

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
| **Testable** | Business rules can be tested on their own, without the console interface or the real system clock. | Model classes reach at least 85% statement coverage through automated JUnit tests. |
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
| C11 | Time | The project must be completed by one developer by the final deadline of December 3, 2026.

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
_To be completed (Deliverable 4)._

#### 3.3.1 Components
#### 3.3.2 Environmental, Societal, Safety, and Economic Considerations
#### 3.3.3 Test Cases and Results
#### 3.3.4 Limitations

---

## 4. Team Work

This project is completed by one student, with the instructor's approval. Progress is tracked through regular progress meetings and check-ins, recorded below in the format of the project file template.

_Meeting records to be added._

---

## 5. Project Management

_Gantt chart with task predecessors, slack time and the critical path to be added._

---

## 6. Conclusion and Future Work

_To be completed._

---

## 7. References

[1] Office of the Privacy Commissioner of Canada, "PIPEDA Fair Information Principle 4 – Limiting Collection," [Online]. Available: https://www.priv.gc.ca/en/privacy-topics/privacy-laws-in-canada/the-personal-information-protection-and-electronic-documents-act-pipeda/p_principle/principles/p_collection/. [Accessed: Nov. 30, 2026].

---

## 8. Appendix

_Additional information, if needed._
