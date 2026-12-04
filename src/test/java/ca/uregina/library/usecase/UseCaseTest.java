package ca.uregina.library.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uregina.library.controller.LibraryController;
import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.Member;
import ca.uregina.library.model.PinAuthenticator;
import ca.uregina.library.testutil.TestLibrary;
import ca.uregina.library.view.ConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * USE CASE TESTING (system level): each test plays a use case through the real
 * Controller and View with scripted keyboard input, then checks the screen output
 * and the final state. The use cases are written out in TESTING.md.
 */
class UseCaseTest {

    private static final String PIN = "4321";
    private TestLibrary lib;
    private PinAuthenticator auth;

    @BeforeEach
    void setUp() {
        lib = new TestLibrary();
        auth = new PinAuthenticator(PinAuthenticator.hash(PIN));
        lib.repo.addMember("Ada", "ada@example.com");      // member 1
        lib.repo.addMember("Bo", "bo@example.com");        // member 2
        lib.repo.addBook("Dune", "Frank Herbert");         // book 1
        lib.repo.addBook("Emma", "Jane Austen");           // book 2
    }

    /** Runs the application with the given lines typed by the user, and returns the screen output. */
    private String run(String... lines) {
        String input = String.join("\n", lines) + "\n";
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        ConsoleView view = new ConsoleView(new Scanner(input),
                new PrintStream(screen, true, StandardCharsets.UTF_8));
        new LibraryController(view, lib.service, lib.repo, auth).run();
        return screen.toString(StandardCharsets.UTF_8);
    }

    private Book book(int id) {
        return lib.repo.findBook(id).get();
    }

    private Member member(int id) {
        return lib.repo.findMember(id).get();
    }

    @Test
    @DisplayName("UC1 main flow: member borrows an available book")
    void uc1_borrowBook() {
        String out = run("3", "1", "1", "0");
        assertTrue(out.contains("OK: Book #1 lent to member #1. Due 2026-11-15"));
        assertEquals(BookState.BORROWED, book(1).getState());
    }

    @Test
    @DisplayName("UC1 alternative flow: member with $5.00 or more in fines is refused with the reason")
    void uc1_borrowRefused() {
        member(1).addCharge(500);
        String out = run("3", "1", "1", "0");
        assertTrue(out.contains("ERROR: Member owes $5.00 or more in fines"));
        assertEquals(BookState.AVAILABLE, book(1).getState());
    }

    @Test
    @DisplayName("UC2: member returns a book 4 days late, sees the fine, then pays it")
    void uc2_returnLateAndPay() {
        lib.service.borrow(1, 1);
        lib.clock.advanceDays(18);
        String out = run("4", "1", "7", "1", "1.00", "0");
        assertTrue(out.contains("returned late. Fine charged: $1.00"));
        assertTrue(out.contains("Remaining balance: $0.00"));
        assertEquals(0, member(1).getFineBalanceCents());
    }

    @Test
    @DisplayName("UC3: member reserves a borrowed book and borrows it once it is returned")
    void uc3_reserveAndPickUp() {
        lib.service.borrow(1, 1);
        String out = run(
                "5", "2", "1",       // Bo reserves Dune
                "4", "1",            // Ada returns Dune -> on hold for Bo
                "3", "1", "1",       // Ada tries to borrow it again -> refused
                "3", "2", "1",       // Bo borrows it
                "0");
        assertTrue(out.contains("OK: Book #1 reserved for member #2"));
        assertTrue(out.contains("now on hold until 2026-11-04"));
        assertTrue(out.contains("ERROR: Book is on hold for another member"));
        assertTrue(out.contains("OK: Book #1 lent to member #2"));
    }

    @Test
    @DisplayName("UC4: librarian logs in, adds a book and registers a member")
    void uc4_librarianAdminActions() {
        String out = run("8", PIN, "9", "Hamlet", "William Shakespeare",
                "11", "Cy", "cy@example.com", "8", "0");
        assertTrue(out.contains("OK: Librarian logged in"));
        assertTrue(out.contains("OK: Added #3 \"Hamlet\" by William Shakespeare [AVAILABLE]"));
        assertTrue(out.contains("OK: Registered #3 Cy"));
        assertTrue(out.contains("OK: Librarian logged out"));
        assertEquals(3, lib.repo.allBooks().size());
    }

    @Test
    @DisplayName("UC4 exception flows: wrong PIN, and admin option without login, are refused")
    void uc4_securityRefusals() {
        String out = run("9", "8", "0000", "9", "0");
        assertTrue(out.contains("ERROR: Librarian login required"));
        assertTrue(out.contains("ERROR: Incorrect PIN"));
        assertEquals(2, lib.repo.allBooks().size());
    }

    @Test
    @DisplayName("UC5: librarian marks a borrowed book as lost; member is charged $25.00")
    void uc5_markLost() {
        lib.service.borrow(1, 2);
        String out = run("8", PIN, "13", "2", "0");
        assertTrue(out.contains("OK: Book #2 marked lost. Replacement fee of $25.00 charged."));
        assertEquals(BookState.LOST, book(2).getState());
        assertEquals(2500, member(1).getFineBalanceCents());
    }

    @Test
    @DisplayName("UC6: invalid input is reported and never crashes the application")
    void uc6_invalidInput() {
        String out = run("abc", "3", "one", "3", "99", "1", "7", "1", "-5", "0");
        assertTrue(out.contains("ERROR: Unknown option: abc"));
        assertTrue(out.contains("ERROR: Member ID must be a whole number"));
        assertTrue(out.contains("ERROR: No member with ID 99"));
        assertTrue(out.contains("ERROR: Amount must be a number like 4.75"));
        assertTrue(out.contains("Goodbye."));
    }
}
