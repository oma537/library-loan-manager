package ca.uregina.library.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Keeps all data in memory. Used directly by the tests so they are fast and
 * independent of each other, and extended by {@link FileLibraryRepository}.
 */
public class InMemoryLibraryRepository implements LibraryRepository {

    protected final Map<Integer, Book> books = new LinkedHashMap<>();
    protected final Map<Integer, Member> members = new LinkedHashMap<>();
    protected final List<Loan> loans = new ArrayList<>();
    protected int nextBookId = 1;
    protected int nextMemberId = 1;

    @Override
    public Optional<Book> findBook(int id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public Optional<Member> findMember(int id) {
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public List<Book> allBooks() {
        return new ArrayList<>(books.values());
    }

    @Override
    public List<Member> allMembers() {
        return new ArrayList<>(members.values());
    }

    @Override
    public List<Loan> allLoans() {
        return new ArrayList<>(loans);
    }

    @Override
    public Book addBook(String title, String author) {
        Book book = new Book(nextBookId, title, author);
        books.put(book.getId(), book);
        nextBookId++;
        return book;
    }

    @Override
    public void removeBook(int id) {
        books.remove(id);
    }

    @Override
    public Member addMember(String name, String email) {
        Member member = new Member(nextMemberId, name, email);
        members.put(member.getId(), member);
        nextMemberId++;
        return member;
    }

    @Override
    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    /** Nothing to save for the in-memory version. */
    @Override
    public void commit() {
    }
}
