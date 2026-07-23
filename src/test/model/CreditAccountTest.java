package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

// Tests the CreditAccount class.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class CreditAccountTest {

    @Test
    void testConstructorAndGetters() {
        CreditAccount account = new CreditAccount("Student Visa", 2000, 500, 24, 1);

        assertEquals("Student Visa", account.getAccountName());
        assertEquals(2000, account.getCreditLimit());
        assertEquals(500, account.getBalance());
        assertEquals(24, account.getAgeInMonths());
        assertEquals(1, account.getMissedPayments());
        assertEquals(25, account.getUtilization());
    }

    @Test
    void testInvalidNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", 0, 0, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", 1000, -1, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", 1000, 0, -1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", 1000, 0, 0, -1));
    }

    @Test
    void testInvalidNames() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount(null, 1000, 0, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("  ", 1000, 0, 0, 0));
    }

    @Test
    void testNonFiniteNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", Double.NaN, 0, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new CreditAccount("Visa", 1000, Double.POSITIVE_INFINITY, 0, 0));
    }
}
