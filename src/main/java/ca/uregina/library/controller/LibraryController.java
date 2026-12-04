package ca.uregina.library.controller;

import ca.uregina.library.model.Book;
import ca.uregina.library.model.BookState;
import ca.uregina.library.model.LibraryException;
import ca.uregina.library.model.LibraryRepository;
import ca.uregina.library.model.Loan;
import ca.uregina.library.model.LoanService;
import ca.uregina.library.model.Member;
import ca.uregina.library.model.Money;
import ca.uregina.library.model.PinAuthenticator;
import ca.uregina.library.view.ConsoleView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Controller: reads the user's choice from the View, calls the Model, and tells the
 * View what to display. Every error is caught and shown with its reason, so invalid input
 * never crashes the application (objective "Reliable").
 */
public class LibraryController {

    private final ConsoleView view;
    private final LoanService loans;
    private final LibraryRepository repo;
    private final PinAuthenticator auth;

    public LibraryController(ConsoleView view, LoanService loans,
                             LibraryRepository repo, PinAuthenticator auth) {
        this.view = view;
        this.loans = loans;
        this.repo = repo;
        this.auth = auth;
    }

    /** Runs the menu loop until the user chooses Exit or input ends. */
    public void run() {
        while (true) {
            view.showMenu(auth.isLoggedIn());
            String choice = view.ask("Choose an option");
            if (choice == null || choice.equals("0")) {
                view.show("Goodbye.");
                return;
            }
            try {
                handle(choice);
            } catch (LibraryException | IllegalArgumentException | IllegalStateException e) {
                view.error(e.getMessage());
            } catch (InputEndedException e) {
                view.show("Goodbye.");
                return;
            }
        }
    }

    /** Carries out one menu choice. */
    void handle(String choice) {
        switch (choice) {
            case "1": listBooks(); break;
            case "2": searchBooks(); break;
            case "3": borrow(); break;
            case "4": returnBook(); break;
            case "5": reserve(); break;
            case "6": viewAccount(); break;
            case "7": payFine(); break;
            case "8": toggleLogin(); break;
            case "9": case "10": case "11": case "12": case "13": case "14": case "15":
                if (!auth.isLoggedIn()) {
                    throw new LibraryException("Librarian login required");
                }
                handleLibrarian(choice);
                break;
            default:
                throw new LibraryException("Unknown option: " + choice);
        }
    }

    private void handleLibrarian(String choice) {
        switch (choice) {
            case "9": addBook(); break;
            case "10": removeBook(); break;
            case "11": registerMember(); break;
            case "12": deactivateMember(); break;
            case "13": markLost(); break;
            case "14": waiveFines(); break;
            default: view.showList("Members:", repo.allMembers()); break;
        }
    }

    private void listBooks() {
        loans.refreshStates();
        view.showList("Books:", repo.allBooks());
    }

    private void searchBooks() {
        String text = askText("Title or author contains").toLowerCase(Locale.ROOT);
        List<Book> found = new ArrayList<>();
        for (Book book : repo.allBooks()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(text)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(text)) {
                found.add(book);
            }
        }
        view.showList("Search results:", found);
    }

    private void borrow() {
        int memberId = askInt("Member ID");
        int bookId = askInt("Book ID");
        Loan loan = loans.borrow(memberId, bookId);
        view.success("Book #" + bookId + " lent to member #" + memberId + ". Due " + loan.getDueDate());
    }

    private void returnBook() {
        int bookId = askInt("Book ID");
        long fine = loans.returnBook(bookId);
        if (fine > 0) {
            view.success("Book #" + bookId + " returned late. Fine charged: " + Money.format(fine)
                    + " ($0.25 per day late, maximum $10.00)");
        } else {
            view.success("Book #" + bookId + " returned on time. No fine.");
        }
        if (repo.findBook(bookId).map(b -> b.getState() == BookState.ON_HOLD).orElse(false)) {
            view.show("This book is reserved and is now on hold until "
                    + repo.findBook(bookId).get().getHoldUntil() + ".");
        }
    }

    private void reserve() {
        int memberId = askInt("Member ID");
        int bookId = askInt("Book ID");
        loans.reserve(memberId, bookId);
        view.success("Book #" + bookId + " reserved for member #" + memberId);
    }

    private void viewAccount() {
        loans.refreshStates();
        int memberId = askInt("Member ID");
        Member member = repo.findMember(memberId)
                .orElseThrow(() -> new LibraryException("No member with ID " + memberId));
        view.show(member.toString());
        view.showList("Books on loan:", loans.activeLoansOf(memberId));
    }

    private void payFine() {
        int memberId = askInt("Member ID");
        long cents = Money.parse(askText("Amount to pay (e.g. 2.50)"));
        loans.payFine(memberId, cents);
        long left = repo.findMember(memberId).get().getFineBalanceCents();
        view.success("Payment recorded. Remaining balance: " + Money.format(left));
    }

    private void toggleLogin() {
        if (auth.isLoggedIn()) {
            auth.logout();
            view.success("Librarian logged out");
        } else if (auth.login(askText("Librarian PIN"))) {
            view.success("Librarian logged in");
        } else {
            view.error("Incorrect PIN");
        }
    }

    private void addBook() {
        String title = askText("Title");
        String author = askText("Author");
        Book book = repo.addBook(title, author);
        repo.commit();
        view.success("Added " + book);
    }

    private void removeBook() {
        int bookId = askInt("Book ID");
        Book book = repo.findBook(bookId)
                .orElseThrow(() -> new LibraryException("No book with ID " + bookId));
        if (book.getState() != BookState.AVAILABLE && book.getState() != BookState.LOST) {
            throw new LibraryException("Only an available or lost book can be removed");
        }
        repo.removeBook(bookId);
        repo.commit();
        view.success("Removed book #" + bookId);
    }

    private void registerMember() {
        String name = askText("Name");
        String email = askText("Email");
        Member member = repo.addMember(name, email);
        repo.commit();
        view.success("Registered " + member);
    }

    private void deactivateMember() {
        int memberId = askInt("Member ID");
        Member member = repo.findMember(memberId)
                .orElseThrow(() -> new LibraryException("No member with ID " + memberId));
        member.deactivate();
        repo.commit();
        view.success("Deactivated member #" + memberId);
    }

    private void markLost() {
        int bookId = askInt("Book ID");
        loans.markLost(bookId);
        view.success("Book #" + bookId + " marked lost. Replacement fee of "
                + Money.format(LoanService.LOST_BOOK_FEE_CENTS) + " charged.");
    }

    private void waiveFines() {
        int memberId = askInt("Member ID");
        loans.waiveFines(memberId);
        view.success("Fines waived for member #" + memberId);
    }

    private String askText(String question) {
        String answer = view.ask(question);
        if (answer == null) {
            throw new InputEndedException();
        }
        return answer;
    }

    private int askInt(String question) {
        String answer = askText(question);
        try {
            return Integer.parseInt(answer);
        } catch (NumberFormatException e) {
            throw new LibraryException(question + " must be a whole number");
        }
    }

    /** Signals that the input stream ended in the middle of a question. */
    private static class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
