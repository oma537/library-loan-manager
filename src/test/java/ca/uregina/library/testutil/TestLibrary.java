package ca.uregina.library.testutil;

import ca.uregina.library.model.EligibilityChecker;
import ca.uregina.library.model.FineCalculator;
import ca.uregina.library.model.InMemoryLibraryRepository;
import ca.uregina.library.model.LibraryRepository;
import ca.uregina.library.model.LoanService;

import java.time.LocalDate;

/**
 * Builds a fresh LoanService with real collaborators, an in-memory repository and a
 * test clock. Start date is 2026-11-01, so a book borrowed that day is due 2026-11-15.
 */
public class TestLibrary {

    public static final LocalDate START = LocalDate.of(2026, 11, 1);

    public final MutableClock clock = new MutableClock(START);
    public final LibraryRepository repo;
    public final LoanService service;

    public TestLibrary() {
        this(new InMemoryLibraryRepository());
    }

    public TestLibrary(LibraryRepository repo) {
        this.repo = repo;
        this.service = new LoanService(repo, clock, new EligibilityChecker(), new FineCalculator());
    }
}
