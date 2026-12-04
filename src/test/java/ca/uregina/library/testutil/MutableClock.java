package ca.uregina.library.testutil;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A clock that tests can set to any date and move forward, so date-based rules
 * (loan period, fines, hold expiry) can be tested without waiting real days.
 */
public class MutableClock extends Clock {

    private LocalDate date;

    public MutableClock(LocalDate start) {
        this.date = start;
    }

    /** Sets the current date. */
    public void setDate(LocalDate newDate) {
        this.date = newDate;
    }

    /** Moves the clock forward by a number of days. */
    public void advanceDays(long days) {
        this.date = date.plusDays(days);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }
}
