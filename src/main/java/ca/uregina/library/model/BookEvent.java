package ca.uregina.library.model;

/**
 * Events that can change a book's state. Used by {@link BookStateMachine}.
 */
public enum BookEvent {
    /** A member borrows the book. */
    BORROW,
    /** The book is returned and nobody has reserved it. */
    RETURN,
    /** The book is returned and another member has reserved it. */
    RETURN_WITH_RESERVATION,
    /** The loan's due date has passed without the book being returned. */
    DUE_DATE_PASSED,
    /** A librarian marks the book as lost. */
    MARK_LOST,
    /** The 3-day hold for the reserving member has ended. */
    HOLD_EXPIRED
}
