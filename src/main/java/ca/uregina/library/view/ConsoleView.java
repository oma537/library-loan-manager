package ca.uregina.library.view;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * The View: everything the user sees and types goes through this class.
 * It contains no business rules. Input and output streams are injected so that
 * use case tests can drive the application with scripted input.
 */
public class ConsoleView {

    private final Scanner in;
    private final PrintStream out;

    public ConsoleView(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Prints the main menu. Librarian options are shown only when logged in. */
    public void showMenu(boolean librarianLoggedIn) {
        out.println();
        out.println("===== Library Loan Manager =====");
        out.println(" 1. List all books");
        out.println(" 2. Search books");
        out.println(" 3. Borrow a book");
        out.println(" 4. Return a book");
        out.println(" 5. Reserve a book");
        out.println(" 6. View member account");
        out.println(" 7. Pay a fine");
        out.println(" 8. " + (librarianLoggedIn ? "Librarian logout" : "Librarian login"));
        if (librarianLoggedIn) {
            out.println("--- Librarian ---");
            out.println(" 9. Add a book");
            out.println("10. Remove a book");
            out.println("11. Register a member");
            out.println("12. Deactivate a member");
            out.println("13. Mark a book as lost");
            out.println("14. Waive a member's fines");
            out.println("15. List all members");
        }
        out.println(" 0. Exit");
    }

    /** Asks a question and returns the answer, or null if there is no more input. */
    public String ask(String question) {
        out.print(question + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    /** Shows a normal message. */
    public void show(String message) {
        out.println(message);
    }

    /** Shows a success message. */
    public void success(String message) {
        out.println("OK: " + message);
    }

    /** Shows an error message that explains why an action was refused. */
    public void error(String message) {
        out.println("ERROR: " + message);
    }

    /** Shows a list, or a note if the list is empty. */
    public void showList(String heading, List<?> items) {
        out.println(heading);
        if (items.isEmpty()) {
            out.println("  (none)");
        }
        for (Object item : items) {
            out.println("  " + item);
        }
    }
}
