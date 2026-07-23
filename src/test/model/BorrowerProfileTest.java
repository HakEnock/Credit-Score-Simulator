package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tests the BorrowerProfile class.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class BorrowerProfileTest {
    private BorrowerProfile borrower;

    @BeforeEach
    void runBefore() {
        borrower = new BorrowerProfile("Alex Morgan");
    }

    @Test
    void testConstructor() {
        assertEquals("Alex Morgan", borrower.getName());
        assertEquals(0, borrower.getAccounts().size());
    }

    @Test
    void testBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new BorrowerProfile("  "));
    }

    @Test
    void testNullName() {
        assertThrows(IllegalArgumentException.class, () -> new BorrowerProfile(null));
    }

    @Test
    void testEmptyAggregateValues() {
        assertEquals(0, borrower.getTotalBalance());
        assertEquals(0, borrower.getTotalCreditLimit());
        assertEquals(0, borrower.getCreditUtilization());
        assertEquals(0, borrower.getTotalMissedPayments());
        assertEquals(0, borrower.getOldestAccountAgeInMonths());
    }

    @Test
    void testAddNullAccount() {
        assertThrows(IllegalArgumentException.class, () -> borrower.addAccount(null));
    }

    @Test
    void testAddMultipleAccountsAndTotals() {
        borrower.addAccount(new CreditAccount("Mastercard", 3000, 400, 48, 1));
        borrower.addAccount(new CreditAccount("Visa", 1000, 200, 18, 0));

        assertEquals(2, borrower.getAccounts().size());
        assertEquals(600, borrower.getTotalBalance());
        assertEquals(4000, borrower.getTotalCreditLimit());
        assertEquals(15, borrower.getCreditUtilization());
        assertEquals(1, borrower.getTotalMissedPayments());
        assertEquals(48, borrower.getOldestAccountAgeInMonths());
    }
}
