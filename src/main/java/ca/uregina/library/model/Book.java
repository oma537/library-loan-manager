package ca.uregina.library.model;

import java.time.LocalDate;

/**
 * A book in the library catalogue.
 * Its state can only change through {@link #apply(BookEvent)}, which uses
 * {@link BookStateMachine} so that invalid states are impossible.
 */
public class Book {

    private final int id;
    private final String title;
    private final String author;
    private BookState state;
    /** Member ID of the member who reserved this book, or null if none (R5). */
    private Integer reservedBy;
    /** Last day of the hold for the reserving member, or null if not on hold (R6). */
    private LocalDate holdUntil;

    /** Creates a new book that is available on the shelf. */
    public Book(int id, String title, String author) {
        this(id, title, author, BookState.AVAILABLE, null, null);
    }

    /** Creates a book with a given state; used when loading saved data. */
    public Book(int id, String title, String author, BookState state,
                Integer reservedBy, LocalDate holdUntil) {
        if (id <= 0) {
            throw new IllegalArgumentException("Book ID must be positive");
        }
        this.title = Validation.requireText(title, "Title");
        this.author = Validation.requireText(author, "Author");
        this.id = id;
        this.state = state;
        this.reservedBy = reservedBy;
        this.holdUntil = holdUntil;
    }

    /** Moves the book to its next state, or throws if the event is not allowed now. */
    public void apply(BookEvent event) {
        state = BookStateMachine.next(state, event);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public BookState getState() { return state; }
    public Integer getReservedBy() { return reservedBy; }
    public LocalDate getHoldUntil() { return holdUntil; }

    /** Records a reservation for the given member (null clears it). */
    public void setReservedBy(Integer memberId) { this.reservedBy = memberId; }

    /** Sets the last day of the hold (null clears it). */
    public void setHoldUntil(LocalDate date) { this.holdUntil = date; }

    @Override
    public String toString() {
        return "#" + id + " \"" + title + "\" by " + author + " [" + state + "]";
    }
}
