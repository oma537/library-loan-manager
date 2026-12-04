package ca.uregina.library.model;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Carries out all loan transactions: borrow, return, reserve, mark lost and pay fines.
 * It combines {@link EligibilityChecker}, {@link FineCalculator}, {@link BookStateMachine}
 * and a {@link LibraryRepository}, so it is the main unit for <b>integration testing</b>.
 *
 * <p>The current date comes from an injected {@link Clock}, so tests can set any date
 * (this was the main weakness of Solutions 1 and 2).
 */
public class LoanService {

    /** Days a returned, reserved book is held for the reserving member (R6). */
    public static final int HOLD_DAYS = 3;
    /** Replacement fee for a lost book, in cents (R7). */
    public static final long LOST_BOOK_FEE_CENTS = 2500;

    private final LibraryRepository repo;
    private final Clock clock;
    private final EligibilityChecker eligibility;
    private final FineCalculator fines;

    public LoanService(LibraryRepository repo, Clock clock,
                       EligibilityChecker eligibility, FineCalculator fines) {
        this.repo = repo;
        this.clock = clock;
        this.eligibility = eligibility;
        this.fines = fines;
    }

    /** Today's date according to the injected clock. */
    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /**
     * Updates states that depend on the date: loans past their due date become OVERDUE,
     * and holds past their last day expire (R1, R6). Called before every transaction.
     */
    public void refreshStates() {
        LocalDate today = today();
        for (Loan loan : repo.allLoans()) {
            Book book = repo.findBook(loan.getBookId()).orElse(null);
            if (loan.isActive() && book != null && book.getState() == BookState.BORROWED
                    && today.isAfter(loan.getDueDate())) {
                book.apply(BookEvent.DUE_DATE_PASSED);
            }
        }
        for (Book book : repo.allBooks()) {
            if (book.getState() == BookState.ON_HOLD && today.isAfter(book.getHoldUntil())) {
                book.apply(BookEvent.HOLD_EXPIRED);
                book.setReservedBy(null);
                book.setHoldUntil(null);
            }
        }
        repo.commit();
    }

    /**
     * Lends a book to a member if the member is eligible (R2, R4, R6).
     *
     * @return the new loan
     * @throws LibraryException with the reason if the member cannot borrow
     */
    public Loan borrow(int memberId, int bookId) {
        refreshStates();
        Member member = member(memberId);
        Book book = book(bookId);
        BorrowDecision decision = eligibility.check(member, book,
                activeLoansOf(memberId).size(), hasOverdue(memberId));
        if (decision != BorrowDecision.ELIGIBLE) {
            throw new LibraryException(decision.getReason());
        }
        book.apply(BookEvent.BORROW);
        book.setReservedBy(null);
        book.setHoldUntil(null);
        Loan loan = new Loan(bookId, memberId, today());
        repo.addLoan(loan);
        repo.commit();
        return loan;
    }

    /**
     * Returns a book, charges any overdue fine (R3), and puts the book on hold if it is
     * reserved (R6).
     *
     * @return the fine charged, in cents
     */
    public long returnBook(int bookId) {
        refreshStates();
        Book book = book(bookId);
        Loan loan = activeLoanFor(bookId);
        LocalDate today = today();
        long fine = fines.calculateFine(loan.getDueDate(), today);
        member(loan.getMemberId()).addCharge(fine);
        loan.close(today);
        if (book.getReservedBy() != null) {
            book.apply(BookEvent.RETURN_WITH_RESERVATION);
            book.setHoldUntil(today.plusDays(HOLD_DAYS));
        } else {
            book.apply(BookEvent.RETURN);
        }
        repo.commit();
        return fine;
    }

    /**
     * Reserves a book that is on loan (R5).
     *
     * @throws LibraryException if the reservation is not allowed
     */
    public void reserve(int memberId, int bookId) {
        refreshStates();
        Member member = member(memberId);
        Book book = book(bookId);
        if (!member.isActive()) {
            throw new LibraryException("Member account is inactive");
        }
        if (book.getState() != BookState.BORROWED && book.getState() != BookState.OVERDUE) {
            throw new LibraryException("Only books that are on loan can be reserved");
        }
        if (book.getReservedBy() != null) {
            throw new LibraryException("Book is already reserved by another member");
        }
        if (activeLoanFor(bookId).getMemberId() == memberId) {
            throw new LibraryException("Member already has this book");
        }
        book.setReservedBy(memberId);
        repo.commit();
    }

    /**
     * Marks a borrowed or overdue book as lost and charges the replacement fee (R7).
     * No overdue fine is charged for a lost book.
     */
    public void markLost(int bookId) {
        refreshStates();
        Book book = book(bookId);
        if (book.getState() != BookState.BORROWED && book.getState() != BookState.OVERDUE) {
            throw new LibraryException("Only a borrowed or overdue book can be marked lost");
        }
        Loan loan = activeLoanFor(bookId);
        book.apply(BookEvent.MARK_LOST);
        book.setReservedBy(null);
        member(loan.getMemberId()).addCharge(LOST_BOOK_FEE_CENTS);
        loan.close(today());
        repo.commit();
    }

    /** Records a fine payment for a member. */
    public void payFine(int memberId, long cents) {
        member(memberId).pay(cents);
        repo.commit();
    }

    /** Waives (removes) all of a member's fines. A librarian action (R9). */
    public void waiveFines(int memberId) {
        Member member = member(memberId);
        long owed = member.getFineBalanceCents();
        if (owed > 0) {
            member.pay(owed);
        }
        repo.commit();
    }

    /** The member's loans that are still active. */
    public List<Loan> activeLoansOf(int memberId) {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : repo.allLoans()) {
            if (loan.isActive() && loan.getMemberId() == memberId) {
                result.add(loan);
            }
        }
        return result;
    }

    /** True if any of the member's active loans is overdue. */
    public boolean hasOverdue(int memberId) {
        for (Loan loan : activeLoansOf(memberId)) {
            if (book(loan.getBookId()).getState() == BookState.OVERDUE) {
                return true;
            }
        }
        return false;
    }

    private Loan activeLoanFor(int bookId) {
        for (Loan loan : repo.allLoans()) {
            if (loan.isActive() && loan.getBookId() == bookId) {
                return loan;
            }
        }
        throw new LibraryException("Book #" + bookId + " is not on loan");
    }

    private Member member(int id) {
        return repo.findMember(id).orElseThrow(() -> new LibraryException("No member with ID " + id));
    }

    private Book book(int id) {
        return repo.findBook(id).orElseThrow(() -> new LibraryException("No book with ID " + id));
    }
}
