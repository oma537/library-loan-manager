package ca.uregina.library.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.FileLibraryRepository;
import ca.uregina.library.model.LibraryException;
import ca.uregina.library.model.Loan;
import ca.uregina.library.model.Member;
import ca.uregina.library.testutil.TestLibrary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * INTEGRATION TESTING (bottom-up) of the subset of units:
 *   LoanService + EligibilityChecker + FineCalculator + BookStateMachine + Member/Book/Loan
 *   + LibraryRepository (in-memory, and the file-based repository in IT8).
 *
 * The lower-level units are already unit tested on their own (path, data flow, boundary,
 * equivalence, decision table and state transition tests). These tests check that they
 * work correctly together through their interfaces.
 */
class LoanServiceIntegrationTest {

    private TestLibrary lib;
    private Member ada;
    private Member bo;
    private Book dune;

    @BeforeEach
    void setUp() {
        lib = new TestLibrary();
        ada = lib.repo.addMember("Ada", "ada@example.com");
        bo = lib.repo.addMember("Bo", "bo@example.com");
        dune = lib.repo.addBook("Dune", "Frank Herbert");
    }

    @Test
    @DisplayName("IT1: borrow -> LoanService creates a 14-day loan and BookStateMachine sets BORROWED")
    void it1_borrowCreatesLoan() {
        Loan loan = lib.service.borrow(ada.getId(), dune.getId());
        assertEquals(TestLibrary.START.plusDays(14), loan.getDueDate());
        assertEquals(BookState.BORROWED, dune.getState());
        assertEquals(1, lib.service.activeLoansOf(ada.getId()).size());
    }

    @Test
    @DisplayName("IT2: late return -> FineCalculator's fine is added to the Member's balance")
    void it2_lateReturnChargesMember() {
        lib.service.borrow(ada.getId(), dune.getId());
        lib.clock.advanceDays(14 + 6);                    // 6 days late
        long fine = lib.service.returnBook(dune.getId());
        assertEquals(150, fine);
        assertEquals(150, ada.getFineBalanceCents());
        assertEquals(BookState.AVAILABLE, dune.getState());
    }

    @Test
    @DisplayName("IT3: fines from a late return make EligibilityChecker block the next borrow")
    void it3_finesBlockBorrowing() {
        lib.service.borrow(ada.getId(), dune.getId());
        lib.clock.advanceDays(14 + 20);                   // 20 days late -> $5.00
        lib.service.returnBook(dune.getId());
        LibraryException e = assertThrows(LibraryException.class,
                () -> lib.service.borrow(ada.getId(), dune.getId()));
        assertEquals("Member owes $5.00 or more in fines", e.getMessage());

        lib.service.payFine(ada.getId(), 100);            // now owes $4.00
        lib.service.borrow(ada.getId(), dune.getId());
        assertEquals(BookState.BORROWED, dune.getState());
    }

    @Test
    @DisplayName("IT4: an overdue book on one loan blocks borrowing a different book")
    void it4_overdueBlocksBorrowing() {
        Book emma = lib.repo.addBook("Emma", "Jane Austen");
        lib.service.borrow(ada.getId(), dune.getId());
        lib.clock.advanceDays(15);
        LibraryException e = assertThrows(LibraryException.class,
                () -> lib.service.borrow(ada.getId(), emma.getId()));
        assertEquals("Member has an overdue book", e.getMessage());
    }

    @Test
    @DisplayName("IT5: reserve -> return -> hold: only the reserving member can borrow it")
    void it5_reservationHold() {
        lib.service.borrow(ada.getId(), dune.getId());
        lib.service.reserve(bo.getId(), dune.getId());
        lib.service.returnBook(dune.getId());
        assertEquals(BookState.ON_HOLD, dune.getState());
        assertEquals(TestLibrary.START.plusDays(3), dune.getHoldUntil());

        assertThrows(LibraryException.class, () -> lib.service.borrow(ada.getId(), dune.getId()));
        lib.service.borrow(bo.getId(), dune.getId());
        assertEquals(BookState.BORROWED, dune.getState());
        assertNull(dune.getReservedBy());
    }

    @Test
    @DisplayName("IT6: reservation rules - no reserving your own book, no second reservation")
    void it6_reservationRules() {
        Member cy = lib.repo.addMember("Cy", "cy@example.com");
        lib.service.borrow(ada.getId(), dune.getId());
        assertThrows(LibraryException.class, () -> lib.service.reserve(ada.getId(), dune.getId()));
        lib.service.reserve(bo.getId(), dune.getId());
        assertThrows(LibraryException.class, () -> lib.service.reserve(cy.getId(), dune.getId()));
    }

    @Test
    @DisplayName("IT7: mark lost charges $25.00 and no overdue fine, and closes the loan")
    void it7_markLost() {
        lib.service.borrow(ada.getId(), dune.getId());
        lib.clock.advanceDays(30);                         // overdue, but lost fee replaces fine
        lib.service.markLost(dune.getId());
        assertEquals(2500, ada.getFineBalanceCents());
        assertTrue(lib.service.activeLoansOf(ada.getId()).isEmpty());
        lib.service.waiveFines(ada.getId());
        assertEquals(0, ada.getFineBalanceCents());
    }

    @Test
    @DisplayName("IT8: FileLibraryRepository saves after each transaction and reloads the same data")
    void it8_fileRepositoryRoundTrip() throws IOException {
        Path dir = Files.createTempDirectory("library-test");
        TestLibrary fileLib = new TestLibrary(new FileLibraryRepository(dir));
        fileLib.repo.addMember("Ada", "ada@example.com");
        fileLib.repo.addBook("Dune", "Frank Herbert");
        fileLib.service.borrow(1, 1);
        fileLib.clock.advanceDays(16);
        fileLib.service.returnBook(1);                     // 2 days late -> $0.50

        // Simulate restarting the application: a new repository reads the files.
        FileLibraryRepository reloaded = new FileLibraryRepository(dir);
        assertEquals(BookState.AVAILABLE, reloaded.findBook(1).get().getState());
        assertEquals(50, reloaded.findMember(1).get().getFineBalanceCents());
        assertEquals(1, reloaded.allLoans().size());
        assertFalse(reloaded.allLoans().get(0).isActive());
        assertEquals(2, reloaded.addBook("Emma", "Jane Austen").getId());   // IDs continue
    }
}
