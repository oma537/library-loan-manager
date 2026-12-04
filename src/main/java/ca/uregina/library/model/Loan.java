package ca.uregina.library.model;

import java.time.LocalDate;

/** One loan of one book to one member. A loan is active until it has a return date. */
public class Loan {

    /** Loan period in days (business rule R1). */
    public static final int LOAN_PERIOD_DAYS = 14;

    private final int bookId;
    private final int memberId;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    /** Creates a new loan that is due 14 days after the borrow date. */
    public Loan(int bookId, int memberId, LocalDate borrowDate) {
        this(bookId, memberId, borrowDate, borrowDate.plusDays(LOAN_PERIOD_DAYS), null);
    }

    /** Creates a loan with all fields; used when loading saved data. */
    public Loan(int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    /** True while the book has not been returned or marked lost. */
    public boolean isActive() { return returnDate == null; }

    /** Closes the loan on the given date. */
    public void close(LocalDate date) { this.returnDate = date; }

    @Override
    public String toString() {
        return "Book #" + bookId + " to member #" + memberId + ", borrowed " + borrowDate
                + ", due " + dueDate + (returnDate == null ? "" : ", closed " + returnDate);
    }
}
