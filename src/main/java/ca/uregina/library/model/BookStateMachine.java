package ca.uregina.library.model;

/**
 * The single place where book state transitions are defined (business rule R8).
 *
 * <p>Valid transitions:
 * <pre>
 *   AVAILABLE --BORROW-------------------&gt; BORROWED
 *   BORROWED  --DUE_DATE_PASSED----------&gt; OVERDUE
 *   BORROWED  --RETURN-------------------&gt; AVAILABLE
 *   BORROWED  --RETURN_WITH_RESERVATION--&gt; ON_HOLD
 *   BORROWED  --MARK_LOST----------------&gt; LOST
 *   OVERDUE   --RETURN-------------------&gt; AVAILABLE
 *   OVERDUE   --RETURN_WITH_RESERVATION--&gt; ON_HOLD
 *   OVERDUE   --MARK_LOST----------------&gt; LOST
 *   ON_HOLD   --BORROW-------------------&gt; BORROWED
 *   ON_HOLD   --HOLD_EXPIRED-------------&gt; AVAILABLE
 * </pre>
 * Every other (state, event) pair is invalid. LOST is a final state.
 */
public final class BookStateMachine {

    private BookStateMachine() {
        // utility class, no instances
    }

    /**
     * Returns the next state for a given state and event.
     *
     * @param current the book's current state
     * @param event   the event that happened
     * @return the new state
     * @throws IllegalStateException if the transition is not allowed
     */
    public static BookState next(BookState current, BookEvent event) {
        if (current == null || event == null) {
            throw new IllegalArgumentException("State and event must not be null");
        }
        switch (current) {
            case AVAILABLE:
                if (event == BookEvent.BORROW) {
                    return BookState.BORROWED;
                }
                break;
            case BORROWED:
                switch (event) {
                    case DUE_DATE_PASSED: return BookState.OVERDUE;
                    case RETURN: return BookState.AVAILABLE;
                    case RETURN_WITH_RESERVATION: return BookState.ON_HOLD;
                    case MARK_LOST: return BookState.LOST;
                    default: break;
                }
                break;
            case OVERDUE:
                switch (event) {
                    case RETURN: return BookState.AVAILABLE;
                    case RETURN_WITH_RESERVATION: return BookState.ON_HOLD;
                    case MARK_LOST: return BookState.LOST;
                    default: break;
                }
                break;
            case ON_HOLD:
                if (event == BookEvent.BORROW) {
                    return BookState.BORROWED;
                }
                if (event == BookEvent.HOLD_EXPIRED) {
                    return BookState.AVAILABLE;
                }
                break;
            case LOST:
            default:
                break;
        }
        throw new IllegalStateException("Invalid transition: " + event + " from " + current);
    }
}
