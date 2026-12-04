package ca.uregina.library.path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ca.uregina.library.model.FineCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/**
 * PATH TESTING of FineCalculator.calculateFine().
 *
 * Control flow graph nodes S1..S9 are marked in the source code.
 * Cyclomatic complexity V(G) = 3 decisions + 1 = 4, so 4 independent paths are needed.
 * A 5th test covers the second condition of the compound decision at S1 (condition coverage).
 *
 *   P1: S1(T) -> S2                               null due date -> exception
 *   P1b: S1(T) -> S2                              null return date -> exception
 *   P2: S1(F) -> S3 -> S4(T) -> S5                returned early -> $0.00
 *   P3: S1(F) -> S3 -> S4(F) -> S6 -> S7(F) -> S9 late, under cap -> daysLate x $0.25
 *   P4: S1(F) -> S3 -> S4(F) -> S6 -> S7(T) -> S8 -> S9  late, over cap -> $10.00
 */
class FineCalculatorPathTest {

    private final FineCalculator calc = new FineCalculator();
    private static final LocalDate DUE = LocalDate.of(2026, 11, 15);

    @Test
    @DisplayName("P1: null due date takes path S1-S2 and throws")
    void p1_nullDueDate() {
        assertThrows(IllegalArgumentException.class, () -> calc.calculateFine(null, DUE));
    }

    @Test
    @DisplayName("P1b: null return date takes path S1-S2 and throws")
    void p1b_nullReturnDate() {
        assertThrows(IllegalArgumentException.class, () -> calc.calculateFine(DUE, null));
    }

    @Test
    @DisplayName("P2: returned 5 days early takes path S1-S3-S4-S5, fine $0.00")
    void p2_returnedEarly() {
        assertEquals(0, calc.calculateFine(DUE, DUE.minusDays(5)));
    }

    @Test
    @DisplayName("P3: 5 days late takes path S1-S3-S4-S6-S7-S9, fine $1.25")
    void p3_lateUnderCap() {
        assertEquals(125, calc.calculateFine(DUE, DUE.plusDays(5)));
    }

    @Test
    @DisplayName("P4: 46 days late takes path S1-S3-S4-S6-S7-S8-S9, fine capped at $10.00")
    void p4_lateOverCap() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(46)));
    }
}
