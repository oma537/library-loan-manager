package ca.uregina.library.model;

/**
 * Thrown when a library action is refused because it breaks a business rule.
 * The message always explains why, so it can be shown to the user (objective "Usable").
 */
public class LibraryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LibraryException(String message) {
        super(message);
    }
}
