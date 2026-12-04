package ca.uregina.library.decisiontable;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.BorrowDecision;
import ca.uregina.library.model.EligibilityChecker;
import ca.uregina.library.model.Member;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DECISION TABLE TESTING of EligibilityChecker.check() (business rule R4).
 *
 * Conditions                          | R1 | R2 | R3 | R4 | R5 | R6 | R7 | R8 | R9
 * C1 account active                   | F  | T  | T  | T  | T  | T  | T  | T  | T
 * C2 fines owed < $5.00               | -  | F  | T  | T  | T  | T  | T  | T  | T
 * C3 no overdue book                  | -  | -  | F  | T  | T  | T  | T  | T  | T
 * C4 fewer than 5 books on loan       | -  | -  | -  | F  | T  | T  | T  | T  | T
 * C5 book state                       | -  | -  | -  | -  |Avl |Hold|Hold|Brw |Lost
 *                                     |    |    |    |    |    |me  |othr|    |
 * Action                              |INAC|FINE|OVRD|LIMT|OK  |OK  |HOLD|N/A |N/A
 *
 * "-" means "don't care": the result is the same whatever that condition is.
 */
class EligibilityDecisionTableTest {

    private final EligibilityChecker checker = new EligibilityChecker();
    private static final int ME = 1;
    private static final int OTHER = 2;

    private Member member(boolean active, long fineCents) {
        return new Member(ME, "Ada", "ada@example.com", active, fineCents);
    }

    private Book book(BookState state, Integer reservedBy) {
        return new Book(10, "Dune", "Frank Herbert", state, reservedBy, null);
    }

    @Test
    @DisplayName("R1: inactive account -> ACCOUNT_INACTIVE (even if every other condition also fails)")
    void r1_inactive() {
        assertEquals(BorrowDecision.ACCOUNT_INACTIVE,
                checker.check(member(false, 900), book(BookState.LOST, null), 5, true));
    }

    @Test
    @DisplayName("R2: active, owes $6.00 -> FINES_OWED")
    void r2_finesOwed() {
        assertEquals(BorrowDecision.FINES_OWED,
                checker.check(member(true, 600), book(BookState.AVAILABLE, null), 0, false));
    }

    @Test
    @DisplayName("R3: active, no fines, has an overdue book -> HAS_OVERDUE_BOOK")
    void r3_overdue() {
        assertEquals(BorrowDecision.HAS_OVERDUE_BOOK,
                checker.check(member(true, 0), book(BookState.AVAILABLE, null), 1, true));
    }

    @Test
    @DisplayName("R4: active, no fines, no overdue, 5 books -> LOAN_LIMIT_REACHED")
    void r4_limit() {
        assertEquals(BorrowDecision.LOAN_LIMIT_REACHED,
                checker.check(member(true, 0), book(BookState.AVAILABLE, null), 5, false));
    }

    @Test
    @DisplayName("R5: all conditions true, book available -> ELIGIBLE")
    void r5_available() {
        assertEquals(BorrowDecision.ELIGIBLE,
                checker.check(member(true, 0), book(BookState.AVAILABLE, null), 2, false));
    }

    @Test
    @DisplayName("R6: all conditions true, book on hold for this member -> ELIGIBLE")
    void r6_onHoldForMe() {
        assertEquals(BorrowDecision.ELIGIBLE,
                checker.check(member(true, 0), book(BookState.ON_HOLD, ME), 2, false));
    }

    @Test
    @DisplayName("R7: all conditions true, book on hold for another member -> ON_HOLD_FOR_ANOTHER_MEMBER")
    void r7_onHoldForOther() {
        assertEquals(BorrowDecision.ON_HOLD_FOR_ANOTHER_MEMBER,
                checker.check(member(true, 0), book(BookState.ON_HOLD, OTHER), 2, false));
    }

    @Test
    @DisplayName("R8: all conditions true, book already borrowed -> BOOK_NOT_AVAILABLE")
    void r8_borrowed() {
        assertEquals(BorrowDecision.BOOK_NOT_AVAILABLE,
                checker.check(member(true, 0), book(BookState.BORROWED, null), 2, false));
    }

    @Test
    @DisplayName("R9: all conditions true, book lost -> BOOK_NOT_AVAILABLE")
    void r9_lost() {
        assertEquals(BorrowDecision.BOOK_NOT_AVAILABLE,
                checker.check(member(true, 0), book(BookState.LOST, null), 2, false));
    }
}
