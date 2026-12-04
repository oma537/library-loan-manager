package ca.uregina.library.model;

/**
 * Decides whether a member may borrow a book (business rules R2, R4 and R6).
 * This is the unit tested with the <b>decision table</b> in TESTING.md.
 * Conditions are checked in a fixed order so that the first failing rule is reported.
 */
public class EligibilityChecker {

    /** Maximum number of books a member may hold at once (R2). */
    public static final int MAX_LOANS = 5;
    /** Members owing this much or more cannot borrow (R4), in cents. */
    public static final long FINE_BLOCK_CENTS = 500;

    /**
     * @param member      the member who wants to borrow
     * @param book        the book they want
     * @param loansHeld   how many books the member currently has on loan
     * @param hasOverdue  whether the member has any overdue book
     * @return ELIGIBLE, or the reason the member cannot borrow
     */
    public BorrowDecision check(Member member, Book book, int loansHeld, boolean hasOverdue) {
        if (!member.isActive()) {
            return BorrowDecision.ACCOUNT_INACTIVE;
        }
        if (member.getFineBalanceCents() >= FINE_BLOCK_CENTS) {
            return BorrowDecision.FINES_OWED;
        }
        if (hasOverdue) {
            return BorrowDecision.HAS_OVERDUE_BOOK;
        }
        if (loansHeld >= MAX_LOANS) {
            return BorrowDecision.LOAN_LIMIT_REACHED;
        }
        if (book.getState() == BookState.AVAILABLE) {
            return BorrowDecision.ELIGIBLE;
        }
        if (book.getState() == BookState.ON_HOLD) {
            Integer reserver = book.getReservedBy();
            return (reserver != null && reserver == member.getId())
                    ? BorrowDecision.ELIGIBLE
                    : BorrowDecision.ON_HOLD_FOR_ANOTHER_MEMBER;
        }
        return BorrowDecision.BOOK_NOT_AVAILABLE;
    }
}
