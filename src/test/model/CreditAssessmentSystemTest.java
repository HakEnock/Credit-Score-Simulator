package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tests the CreditAssessmentSystem class.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class CreditAssessmentSystemTest {
    private CreditAssessmentSystem system;
    private BorrowerProfile borrower;

    @BeforeEach
    void runBefore() {
        system = new CreditAssessmentSystem();
        borrower = new BorrowerProfile("Alex Morgan");
    }

    @Test
    void testAddMultipleBorrowers() {
        system.addBorrower(borrower);
        system.addBorrower(new BorrowerProfile("Sam Lee"));

        assertEquals(2, system.getBorrowers().size());
        assertEquals("Alex Morgan", system.getBorrowers().get(0).getName());
    }

    @Test
    void testAddNullBorrower() {
        assertThrows(IllegalArgumentException.class, () -> system.addBorrower(null));
    }

    @Test
    void testScoreWithNoAccounts() {
        assertEquals(300, system.calculateScore(borrower));
    }

    @Test
    void testScoreWithStrongFactors() {
        borrower.addAccount(new CreditAccount("Visa", 10000, 500, 120, 0));

        assertEquals(850, system.calculateScore(borrower));
    }

    @Test
    void testScoreWithMixedFactors() {
        borrower.addAccount(new CreditAccount("Visa", 1000, 600, 30, 2));

        assertEquals(570, system.calculateScore(borrower));
    }

    @Test
    void testScoreWithMediumUtilizationAndHistory() {
        borrower.addAccount(new CreditAccount("Visa", 1000, 400, 60, 0));

        assertEquals(735, system.calculateScore(borrower));
    }

    @Test
    void testScoreWithHighUtilizationAndShortHistory() {
        borrower.addAccount(new CreditAccount("Visa", 1000, 800, 12, 0));

        assertEquals(575, system.calculateScore(borrower));
    }

    @Test
    void testScoreWithPaymentFloorAndVeryShortHistory() {
        borrower.addAccount(new CreditAccount("Visa", 1000, 100, 0, 6));

        assertEquals(575, system.calculateScore(borrower));
    }

    @Test
    void testExplanationWithNoAccounts() {
        assertEquals("Score: 300\nNo credit accounts have been added yet.",
                system.getScoreExplanation(borrower));
    }

    @Test
    void testExplanationContainsAllFactors() {
        borrower.addAccount(new CreditAccount("Visa", 2000, 500, 24, 1));
        String explanation = system.getScoreExplanation(borrower);

        assertTrue(explanation.contains("Score: 730"));
        assertTrue(explanation.contains("1 missed payment(s)"));
        assertTrue(explanation.contains("25.0%"));
        assertTrue(explanation.contains("24 month(s)"));
    }
}
