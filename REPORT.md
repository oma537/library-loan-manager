# ENSE 375 – Software Testing and Validation

## Library Loan Manager

**Oluwatobiloba Michael Akinmade** (UofR ID: _XXXXXXXXX_)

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
_To be added as figures are created._

### List of Tables
_To be added as tables are created._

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

This section has the following three subsections:

#### 2.2.1 Functions
_To be completed (Deliverable 2)._

#### 2.2.2 Objectives
_To be completed (Deliverable 2)._

#### 2.2.3 Constraints
_To be completed (Deliverable 2)._

---

## 3. Solution

_To be completed (Deliverable 3)._

### 3.1 Solution 1
_To be completed (Deliverable 3)._

### 3.2 Solution 2
_To be completed (Deliverable 3)._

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

_References will be listed in IEEE style and cited in the text._

---

## 8. Appendix

_Additional information, if needed._
