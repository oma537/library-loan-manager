package ca.uregina.library.equivalence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ca.uregina.library.model.FineCalculator;
import ca.uregina.library.model.Member;
import ca.uregina.library.model.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/**
 * EQUIVALENCE CLASS TESTING (weak robust): one test per valid and invalid class.
 *
 * Fine calculation (return date relative to due date):
 *   EC1 valid   returned on or before due date        -> $0.00
 *   EC2 valid   1 to 40 days late                     -> days x $0.25
 *   EC3 valid   more than 40 days late                -> $10.00
 *   EC4 invalid missing (null) date                   -> error
 *
 * Fine payment amount (member owes $6.00):
 *   EC5 valid   0 < amount <= amount owed
 *   EC6 invalid amount <= 0
 *   EC7 invalid amount > amount owed
 *
 * Money input text:
 *   EC8  valid   whole dollars, 1 or 2 decimals, optional "$"
 *   EC9  invalid not a number
 *   EC10 invalid negative
 *   EC11 invalid more than 2 decimals
 *
 * Member registration:
 *   EC12 valid   non-empty name and valid email
 *   EC13 invalid empty name
 *   EC14 invalid email without "@" or domain
 *   EC15 invalid name containing a tab (would corrupt the data file)
 */
class EquivalenceClassTest {

    private static final LocalDate DUE = LocalDate.of(2026, 11, 15);
    private final FineCalculator calc = new FineCalculator();

    @Test
    @DisplayName("EC1: returned 3 days early -> $0.00")
    void ec1_onTime() {
        assertEquals(0, calc.calculateFine(DUE, DUE.minusDays(3)));
    }

    @Test
    @DisplayName("EC2: 10 days late -> $2.50")
    void ec2_lateUnderCap() {
        assertEquals(250, calc.calculateFine(DUE, DUE.plusDays(10)));
    }

    @Test
    @DisplayName("EC3: 60 days late -> $10.00")
    void ec3_lateOverCap() {
        assertEquals(1000, calc.calculateFine(DUE, DUE.plusDays(60)));
    }

    @Test
    @DisplayName("EC4: missing return date -> error")
    void ec4_nullDate() {
        assertThrows(IllegalArgumentException.class, () -> calc.calculateFine(DUE, null));
    }

    private Member owesSixDollars() {
        return new Member(1, "Ada", "ada@example.com", true, 600);
    }

    @Test
    @DisplayName("EC5: paying $2.50 of $6.00 leaves $3.50")
    void ec5_validPayment() {
        Member m = owesSixDollars();
        m.pay(250);
        assertEquals(350, m.getFineBalanceCents());
    }

    @Test
    @DisplayName("EC6: paying $0.00 is rejected")
    void ec6_zeroPayment() {
        assertThrows(IllegalArgumentException.class, () -> owesSixDollars().pay(0));
    }

    @Test
    @DisplayName("EC7: paying $7.00 when $6.00 is owed is rejected")
    void ec7_overPayment() {
        assertThrows(IllegalArgumentException.class, () -> owesSixDollars().pay(700));
    }

    @Test
    @DisplayName("EC8: valid money text is parsed to cents")
    void ec8_validMoneyText() {
        assertEquals(250, Money.parse("2.50"));
        assertEquals(300, Money.parse("$3"));
        assertEquals(450, Money.parse("4.5"));
    }

    @Test
    @DisplayName("EC9: 'abc' is rejected")
    void ec9_notANumber() {
        assertThrows(IllegalArgumentException.class, () -> Money.parse("abc"));
    }

    @Test
    @DisplayName("EC10: '-1' is rejected")
    void ec10_negative() {
        assertThrows(IllegalArgumentException.class, () -> Money.parse("-1"));
    }

    @Test
    @DisplayName("EC11: '1.234' is rejected")
    void ec11_tooManyDecimals() {
        assertThrows(IllegalArgumentException.class, () -> Money.parse("1.234"));
    }

    @Test
    @DisplayName("EC12: valid name and email create an active member with no fines")
    void ec12_validMember() {
        Member m = new Member(1, "Ada Lovelace", "ada@example.com");
        assertTrue(m.isActive());
        assertEquals(0, m.getFineBalanceCents());
    }

    @Test
    @DisplayName("EC13: empty name is rejected")
    void ec13_emptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Member(1, "  ", "ada@example.com"));
    }

    @Test
    @DisplayName("EC14: invalid email is rejected")
    void ec14_badEmail() {
        assertThrows(IllegalArgumentException.class, () -> new Member(1, "Ada", "ada.example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Member(1, "Ada", "ada@example"));
    }

    @Test
    @DisplayName("EC15: name containing a tab is rejected")
    void ec15_tabInName() {
        assertThrows(IllegalArgumentException.class, () -> new Member(1, "Ada\tL", "ada@example.com"));
    }
}
