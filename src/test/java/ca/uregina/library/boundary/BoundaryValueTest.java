package ca.uregina.library.boundary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.BorrowDecision;
import ca.uregina.library.model.EligibilityChecker;
import ca.uregina.library.model.FineCalculator;
import ca.uregina.library.model.Member;
import ca.uregina.library.testutil.TestLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/**
 * BOUNDARY VALUE TESTING of the numeric limits in the business rules.
 * For each boundary, values just below, on and just above the boundary are tested.
 *
 *   B1 Days late (R3): -1, 0, 1                 fine starts after the due date
 *   B2 Fine cap (R3): 39, 40, 41 days late      fine reaches $10.00 at 40 days
 *   B3 Loan period (R1): day 14 and day 15      overdue from day 15
 *   B4 Loan limit (R2): 4, 5 books held         blocked at 5
 *   B5 Fine block (R4): $4.99, $5.00, $5.01     blocked at $5.00
 *   B6 Hold period (R6): day 3 and day 4 of the hold
 */
class BoundaryValueTest {

    private static final LocalDate DUE = LocalDate.of(2026, 11, 15);
    private final FineCalculator calc = new FineCalculator();
    private final EligibilityChecker checker = new EligibilityChecker();
    private Book available;

    @BeforeEach
    void setUp() {
        available = new Book(1, "Dune", "Frank Herbert");
    }

    private Member memberOwing(long cents) {
        return new Member(1, "Ada", "ada@example.com", true, cents);
    }

    // ---------- B1: days late around 0 ----------

    @Test
    @DisplayName("B1: returned 1 day before due date -> $0.00")
    void b1_oneDayEarly() {
        assertEquals(0, calc.calculateFine(DUE, DUE.minusDays(1)));
    }

    @Test
    @DisplayName("B1: returned on the due date -> $0.00")
    void b1_onDueDate() {
        assertEquals(0, calc.calculateFine(DUE, DUE));
    }

    @Test
    @DisplayName("B1: returned 1 day late -> $0.25")
    void b1_oneDayLate() {
        assertEquals(25, calc.calculateFine(DUE, DUE.plusDays(1)));
    }

    // ---------- B2: fine cap ----------

    @Test
    @DisplayName("B2: 39 days late -> $9.75 (just below cap)")
    void b2_belowCap() {
        assertEquals(975, calc.calculateFine(DUE, DUE.plusDays(39)));
    }

    @Test
    @DisplayName("B2: 40 days late -> $10.00 (exactly at cap)")
    void b2_atCap() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(40)));
    }

    @Test
    @DisplayName("B2: 41 days late -> $10.00 (above cap, stays capped)")
    void b2_aboveCap() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(41)));
    }

    // ---------- B3: loan period ----------

    @Test
    @DisplayName("B3: on day 14 after borrowing the book is still BORROWED")
    void b3_day14NotOverdue() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        lib.service.borrow(1, book.getId());
        lib.clock.advanceDays(14);
        lib.service.refreshStates();
        assertEquals(BookState.BORROWED, book.getState());
    }

    @Test
    @DisplayName("B3: on day 15 after borrowing the book becomes OVERDUE")
    void b3_day15Overdue() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        lib.service.borrow(1, book.getId());
        lib.clock.advanceDays(15);
        lib.service.refreshStates();
        assertEquals(BookState.OVERDUE, book.getState());
    }

    // ---------- B4: loan limit ----------

    @Test
    @DisplayName("B4: member holding 4 books may borrow")
    void b4_fourBooks() {
        assertEquals(BorrowDecision.ELIGIBLE, checker.check(memberOwing(0), available, 4, false));
    }

    @Test
    @DisplayName("B4: member holding 5 books is blocked")
    void b4_fiveBooks() {
        assertEquals(BorrowDecision.LOAN_LIMIT_REACHED,
                checker.check(memberOwing(0), available, 5, false));
    }

    // ---------- B5: fine block ----------

    @Test
    @DisplayName("B5: member owing $4.99 may borrow")
    void b5_justBelow() {
        assertEquals(BorrowDecision.ELIGIBLE, checker.check(memberOwing(499), available, 0, false));
    }

    @Test
    @DisplayName("B5: member owing exactly $5.00 is blocked")
    void b5_atLimit() {
        assertEquals(BorrowDecision.FINES_OWED, checker.check(memberOwing(500), available, 0, false));
    }

    @Test
    @DisplayName("B5: member owing $5.01 is blocked")
    void b5_justAbove() {
        assertEquals(BorrowDecision.FINES_OWED, checker.check(memberOwing(501), available, 0, false));
    }

    // ---------- B6: hold period ----------

    @Test
    @DisplayName("B6: on the last day of the 3-day hold the book is still ON_HOLD; the day after it is AVAILABLE")
    void b6_holdExpiry() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        lib.repo.addMember("Bo", "bo@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        lib.service.borrow(1, book.getId());
        lib.service.reserve(2, book.getId());
        lib.service.returnBook(book.getId());           // hold until START + 3
        lib.clock.advanceDays(3);
        lib.service.refreshStates();
        assertEquals(BookState.ON_HOLD, book.getState());
        lib.clock.advanceDays(1);
        lib.service.refreshStates();
        assertEquals(BookState.AVAILABLE, book.getState());
    }
}
