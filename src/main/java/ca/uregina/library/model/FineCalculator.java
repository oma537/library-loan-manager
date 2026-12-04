package ca.uregina.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calculates overdue fines (business rule R3): $0.25 per day late, capped at $10.00 per book.
 *
 * <p>This is the function chosen for <b>path testing</b> and <b>data flow testing</b>
 * (see TESTING.md). Statement numbers in the comments match the control flow graph.
 */
public class FineCalculator {

    /** Fine per day late, in cents. */
    public static final long DAILY_FINE_CENTS = 25;
    /** Maximum fine per book, in cents. */
    public static final long MAX_FINE_CENTS = 1000;

    /**
     * Calculates the overdue fine for a loan.
     *
     * @param dueDate    the loan's due date
     * @param returnDate the date the book was returned
     * @return the fine in cents (0 if returned on or before the due date)
     * @throws IllegalArgumentException if either date is null
     */
    public long calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (dueDate == null || returnDate == null) {                    // S1
            throw new IllegalArgumentException("Dates must not be null"); // S2
        }
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);   // S3  def(daysLate)
        if (daysLate <= 0) {                                            // S4  use(daysLate)
            return 0;                                                   // S5
        }
        long fine = daysLate * DAILY_FINE_CENTS;                        // S6  use(daysLate), def(fine)
        if (fine > MAX_FINE_CENTS) {                                    // S7  use(fine)
            fine = MAX_FINE_CENTS;                                      // S8  def(fine)
        }
        return fine;                                                    // S9  use(fine)
    }
}
