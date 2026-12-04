package ca.uregina.library.dataflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ca.uregina.library.model.FineCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/**
 * DATA FLOW TESTING of FineCalculator.calculateFine(), using the All-Uses criterion.
 *
 * Definitions (def) and uses (c-use = computation, p-use = predicate):
 *   dueDate, returnDate : def at S0 (parameters); p-use S1; c-use S3
 *   daysLate            : def S3; p-use S4; c-use S6
 *   fine                : def S6 and S8; p-use S7; c-use S9
 *
 * Def-use pairs to cover:
 *   DU1 dueDate/returnDate (S0 -> S1, both branches) and (S0 -> S3)
 *   DU2 daysLate (S3 -> S4 true branch)
 *   DU3 daysLate (S3 -> S4 false branch -> S6)
 *   DU4 fine     (S6 -> S7 false branch -> S9)   fine is NOT redefined at S8
 *   DU5 fine     (S6 -> S7 true branch)
 *   DU6 fine     (S8 -> S9)
 */
class FineCalculatorDataFlowTest {

    private final FineCalculator calc = new FineCalculator();
    private static final LocalDate DUE = LocalDate.of(2026, 11, 15);

    @Test
    @DisplayName("DU1: dueDate def S0 -> p-use S1 (true branch)")
    void du1_parametersUsedInNullCheck() {
        assertThrows(IllegalArgumentException.class, () -> calc.calculateFine(null, null));
    }

    @Test
    @DisplayName("DU2: daysLate def S3 -> p-use S4 (true): returned on the due date, daysLate = 0")
    void du2_daysLateZero() {
        assertEquals(0, calc.calculateFine(DUE, DUE));
    }

    @Test
    @DisplayName("DU3: daysLate def S3 -> c-use S6: 1 day late, fine = 1 x 25 = 25 cents")
    void du3_daysLateUsedInComputation() {
        assertEquals(25, calc.calculateFine(DUE, DUE.plusDays(1)));
    }

    @Test
    @DisplayName("DU4: fine def S6 -> p-use S7 (false) -> c-use S9: 40 days late, fine exactly $10.00")
    void du4_fineDefinedAtS6UsedAtS9() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(40)));
    }

    @Test
    @DisplayName("DU5 + DU6: fine def S6 -> p-use S7 (true), then def S8 -> c-use S9: 41 days late")
    void du5_du6_fineRedefinedAtS8() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(41)));
    }
}
