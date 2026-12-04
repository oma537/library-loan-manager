package ca.uregina.library.model;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores data in three tab-separated text files (books.tsv, members.tsv, loans.tsv).
 * Plain-text files need no database server (constraints C4 and C8).
 * {@link #commit()} rewrites the files after every transaction (constraint C7); each file is
 * written to a temporary file first and then moved into place, so a crash cannot leave a
 * half-written file.
 */
public class FileLibraryRepository extends InMemoryLibraryRepository {

    private final Path dataDir;

    /** Opens the data folder and loads any saved data from it. */
    public FileLibraryRepository(Path dataDir) {
        this.dataDir = dataDir;
        try {
            Files.createDirectories(dataDir);
            load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not open data folder " + dataDir, e);
        }
    }

    @Override
    public void commit() {
        try {
            List<String> b = new ArrayList<>();
            for (Book book : books.values()) {
                b.add(book.getId() + "\t" + book.getTitle() + "\t" + book.getAuthor() + "\t"
                        + book.getState() + "\t" + nullable(book.getReservedBy()) + "\t"
                        + nullable(book.getHoldUntil()));
            }
            List<String> m = new ArrayList<>();
            for (Member member : members.values()) {
                m.add(member.getId() + "\t" + member.getName() + "\t" + member.getEmail() + "\t"
                        + member.isActive() + "\t" + member.getFineBalanceCents());
            }
            List<String> l = new ArrayList<>();
            for (Loan loan : loans) {
                l.add(loan.getBookId() + "\t" + loan.getMemberId() + "\t" + loan.getBorrowDate()
                        + "\t" + loan.getDueDate() + "\t" + nullable(loan.getReturnDate()));
            }
            write("books.tsv", b);
            write("members.tsv", m);
            write("loans.tsv", l);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save data", e);
        }
    }

    private void load() throws IOException {
        for (String line : read("books.tsv")) {
            String[] f = line.split("\t", -1);
            Book book = new Book(Integer.parseInt(f[0]), f[1], f[2], BookState.valueOf(f[3]),
                    f[4].isEmpty() ? null : Integer.valueOf(f[4]),
                    f[5].isEmpty() ? null : LocalDate.parse(f[5]));
            books.put(book.getId(), book);
            nextBookId = Math.max(nextBookId, book.getId() + 1);
        }
        for (String line : read("members.tsv")) {
            String[] f = line.split("\t", -1);
            Member member = new Member(Integer.parseInt(f[0]), f[1], f[2],
                    Boolean.parseBoolean(f[3]), Long.parseLong(f[4]));
            members.put(member.getId(), member);
            nextMemberId = Math.max(nextMemberId, member.getId() + 1);
        }
        for (String line : read("loans.tsv")) {
            String[] f = line.split("\t", -1);
            loans.add(new Loan(Integer.parseInt(f[0]), Integer.parseInt(f[1]),
                    LocalDate.parse(f[2]), LocalDate.parse(f[3]),
                    f[4].isEmpty() ? null : LocalDate.parse(f[4])));
        }
    }

    private List<String> read(String fileName) throws IOException {
        Path file = dataDir.resolve(fileName);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) {
                lines.add(line);
            }
        }
        return lines;
    }

    private void write(String fileName, List<String> lines) throws IOException {
        Path tmp = dataDir.resolve(fileName + ".tmp");
        Files.write(tmp, lines, StandardCharsets.UTF_8);
        Files.move(tmp, dataDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
    }

    private static String nullable(Object value) {
        return value == null ? "" : value.toString();
    }
}
