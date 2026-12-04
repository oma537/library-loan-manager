package ca.uregina.library.model;

/** The result of checking whether a member may borrow a book (business rule R4). */
public enum BorrowDecision {
    ELIGIBLE("Member may borrow this book"),
    ACCOUNT_INACTIVE("Member account is inactive"),
    FINES_OWED("Member owes $5.00 or more in fines"),
    HAS_OVERDUE_BOOK("Member has an overdue book"),
    LOAN_LIMIT_REACHED("Member already has 5 books on loan"),
    BOOK_NOT_AVAILABLE("Book is not available"),
    ON_HOLD_FOR_ANOTHER_MEMBER("Book is on hold for another member");

    private final String reason;

    BorrowDecision(String reason) {
        this.reason = reason;
    }

    /** A message that explains the decision to the user. */
    public String getReason() {
        return reason;
    }
}
