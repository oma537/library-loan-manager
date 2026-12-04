package ca.uregina.library.model;

import java.util.List;
import java.util.Optional;

/**
 * Storage for books, members and loans.
 * Tests use {@link InMemoryLibraryRepository}; the application uses
 * {@link FileLibraryRepository}, which also writes everything to disk on {@link #commit()}.
 */
public interface LibraryRepository {

    Optional<Book> findBook(int id);

    Optional<Member> findMember(int id);

    List<Book> allBooks();

    List<Member> allMembers();

    List<Loan> allLoans();

    /** Adds a new book and returns it with a new ID. */
    Book addBook(String title, String author);

    /** Removes a book from the catalogue. */
    void removeBook(int id);

    /** Adds a new member and returns them with a new ID. */
    Member addMember(String name, String email);

    /** Records a new loan. */
    void addLoan(Loan loan);

    /** Saves all changes. Called after every transaction (constraint C7). */
    void commit();
}
