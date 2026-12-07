# Library Loan Manager

ENSE 375 – Software Testing and Validation project (University of Regina)
**Oluwatobiloba Michael Akinmade** (200498297)

A Java console application for small libraries that records books and members, lends, returns and reserves books, tracks every book's state, and calculates overdue fines. It is built with **Test-Driven Development**, the **Model-View-Controller** architecture and **JUnit 5**.

## Presentation
- **Video (presentation and live demo):** https://youtu.be/gSQBQEwUpto
- **Slides:** [docs/Library_Loan_Manager_Presentation.pptx](docs/Library_Loan_Manager_Presentation.pptx)

## Documentation
- **[REPORT.md](REPORT.md)**: technical report covering the problem, requirements, design iterations, final solution, project management and the user guide (Appendix A)
- **[TESTING.md](TESTING.md)**: test plan with path, data flow, integration, boundary value, equivalence class, decision table, state transition and use case testing
- **[docs/business-case](docs/business-case)**: project business case

## Quick start
```
mvn test                                        # run all 72 tests
mvn compile
java -cp target/classes ca.uregina.library.Main # start the app (default librarian PIN: 1234)
```
Requires Java 17+ and Maven.
