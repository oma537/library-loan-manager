package ca.uregina.library.model;

/**
 * The five states a book can be in (business rule R8).
 * A book is always in exactly one of these states.
 */
public enum BookState {
    /** On the shelf and free to borrow. */
    AVAILABLE,
    /** On loan and not yet past its due date. */
    BORROWED,
    /** On loan and past its due date. */
    OVERDUE,
    /** Returned while reserved; held for the reserving member for 3 days (R6). */
    ON_HOLD,
    /** Marked lost by a librarian (R7). This is a final state. */
    LOST
}
