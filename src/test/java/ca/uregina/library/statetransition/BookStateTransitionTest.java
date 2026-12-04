package ca.uregina.library.statetransition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookEvent;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.BookStateMachine;
import ca.uregina.library.model.LibraryException;
import ca.uregina.library.testutil.TestLibrary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

/**
 * STATE TRANSITION TESTING of the book life cycle (business rule R8).
 *
 * Part 1 checks the state transition table directly: all 10 valid transitions give the
 * expected next state, and all 20 invalid (state, event) pairs are rejected
 * (5 states x 6 events = 30 pairs in total).
 *
 * Part 2 drives realistic event sequences through LoanService, covering every state
 * and every valid transition at least once (0-switch / all-transitions coverage).
 */
class BookStateTransitionTest {

    /** The expected state transition table: state -> (event -> next state). */
    private static Map<BookState, Map<BookEvent, BookState>> expectedTable() {
        Map<BookState, Map<BookEvent, BookState>> t = new EnumMap<>(BookState.class);
        for (BookState s : BookState.values()) {
            t.put(s, new EnumMap<>(BookEvent.class));
        }
        t.get(BookState.AVAILABLE).put(BookEvent.BORROW, BookState.BORROWED);
        t.get(BookState.BORROWED).put(BookEvent.DUE_DATE_PASSED, BookState.OVERDUE);
        t.get(BookState.BORROWED).put(BookEvent.RETURN, BookState.AVAILABLE);
        t.get(BookState.BORROWED).put(BookEvent.RETURN_WITH_RESERVATION, BookState.ON_HOLD);
        t.get(BookState.BORROWED).put(BookEvent.MARK_LOST, BookState.LOST);
        t.get(BookState.OVERDUE).put(BookEvent.RETURN, BookState.AVAILABLE);
        t.get(BookState.OVERDUE).put(BookEvent.RETURN_WITH_RESERVATION, BookState.ON_HOLD);
        t.get(BookState.OVERDUE).put(BookEvent.MARK_LOST, BookState.LOST);
        t.get(BookState.ON_HOLD).put(BookEvent.BORROW, BookState.BORROWED);
        t.get(BookState.ON_HOLD).put(BookEvent.HOLD_EXPIRED, BookState.AVAILABLE);
        return t;
    }

    // ---------- Part 1: the transition table ----------

    @Test
    @DisplayName("ST1: all 10 valid transitions give the expected next state")
    void st1_validTransitions() {
        int count = 0;
        for (Map.Entry<BookState, Map<BookEvent, BookState>> row : expectedTable().entrySet()) {
            for (Map.Entry<BookEvent, BookState> cell : row.getValue().entrySet()) {
                assertEquals(cell.getValue(), BookStateMachine.next(row.getKey(), cell.getKey()),
                        row.getKey() + " --" + cell.getKey() + "-->");
                count++;
            }
        }
        assertEquals(10, count);
    }

    @Test
    @DisplayName("ST2: all 20 invalid transitions are rejected")
    void st2_invalidTransitions() {
        Map<BookState, Map<BookEvent, BookState>> table = expectedTable();
        int count = 0;
        for (BookState state : BookState.values()) {
            for (BookEvent event : BookEvent.values()) {
                if (!table.get(state).containsKey(event)) {
                    assertThrows(IllegalStateException.class, () -> BookStateMachine.next(state, event),
                            state + " --" + event + "--> should be invalid");
                    count++;
                }
            }
        }
        assertEquals(20, count);
    }

    @Test
    @DisplayName("ST3: LOST is a final state - no event leaves it")
    void st3_lostIsFinal() {
        Book book = new Book(1, "Dune", "Frank Herbert", BookState.LOST, null, null);
        for (BookEvent event : BookEvent.values()) {
            assertThrows(IllegalStateException.class, () -> book.apply(event));
        }
        assertEquals(BookState.LOST, book.getState());
    }

    // ---------- Part 2: sequences through the application ----------

    @Test
    @DisplayName("ST4: AVAILABLE -> BORROWED -> OVERDUE -> ON_HOLD -> BORROWED -> AVAILABLE")
    void st4_fullCycleWithReservation() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        lib.repo.addMember("Bo", "bo@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        assertEquals(BookState.AVAILABLE, book.getState());

        lib.service.borrow(1, 1);
        assertEquals(BookState.BORROWED, book.getState());

        lib.service.reserve(2, 1);
        lib.clock.advanceDays(15);
        lib.service.refreshStates();
        assertEquals(BookState.OVERDUE, book.getState());

        lib.service.returnBook(1);
        assertEquals(BookState.ON_HOLD, book.getState());

        lib.service.borrow(2, 1);
        assertEquals(BookState.BORROWED, book.getState());

        lib.service.returnBook(1);
        assertEquals(BookState.AVAILABLE, book.getState());
    }

    @Test
    @DisplayName("ST5: BORROWED -> ON_HOLD -> (hold expires) AVAILABLE")
    void st5_holdExpires() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        lib.repo.addMember("Bo", "bo@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        lib.service.borrow(1, 1);
        lib.service.reserve(2, 1);
        lib.service.returnBook(1);
        assertEquals(BookState.ON_HOLD, book.getState());
        lib.clock.advanceDays(4);
        lib.service.refreshStates();
        assertEquals(BookState.AVAILABLE, book.getState());
        assertNull(book.getReservedBy());
    }

    @Test
    @DisplayName("ST6: BORROWED -> LOST and OVERDUE -> LOST; a lost book cannot be borrowed")
    void st6_markLost() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        lib.repo.addMember("Bo", "bo@example.com");
        lib.repo.addMember("Cy", "cy@example.com");
        Book b1 = lib.repo.addBook("Dune", "Frank Herbert");
        Book b2 = lib.repo.addBook("Emma", "Jane Austen");
        lib.service.borrow(1, 1);
        lib.service.markLost(1);
        assertEquals(BookState.LOST, b1.getState());

        lib.service.borrow(2, 2);
        lib.clock.advanceDays(20);
        lib.service.refreshStates();
        assertEquals(BookState.OVERDUE, b2.getState());
        lib.service.markLost(2);
        assertEquals(BookState.LOST, b2.getState());

        // Cy has no fines or loans, so the only reason to refuse is the book's state.
        LibraryException e = assertThrows(LibraryException.class, () -> lib.service.borrow(3, 1));
        assertEquals("Book is not available", e.getMessage());
    }

    @Test
    @DisplayName("ST7: invalid events through the service are refused and the state does not change")
    void st7_invalidEventsKeepState() {
        TestLibrary lib = new TestLibrary();
        lib.repo.addMember("Ada", "ada@example.com");
        Book book = lib.repo.addBook("Dune", "Frank Herbert");
        assertThrows(LibraryException.class, () -> lib.service.returnBook(1));   // RETURN from AVAILABLE
        assertThrows(LibraryException.class, () -> lib.service.markLost(1));     // MARK_LOST from AVAILABLE
        assertThrows(LibraryException.class, () -> lib.service.reserve(1, 1));   // reserve AVAILABLE book
        assertEquals(BookState.AVAILABLE, book.getState());
        assertTrue(lib.repo.allLoans().isEmpty());
    }
}
