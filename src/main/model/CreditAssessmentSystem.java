package model;

import java.util.ArrayList;
import java.util.List;

// Stores borrower profiles and produces simplified educational credit scores.
public class CreditAssessmentSystem {
    public static final int MINIMUM_SCORE = 300;
    public static final int MAXIMUM_SCORE = 850;

    private List<BorrowerProfile> borrowers;

    // EFFECTS: creates an empty credit assessment system
    public CreditAssessmentSystem() {
        borrowers = new ArrayList<>();
    }

    // MODIFIES: this
    // EFFECTS: adds a borrower to this system
    public void addBorrower(BorrowerProfile borrower) {
        if (borrower == null) {
            throw new IllegalArgumentException("Borrower cannot be null");
        }
        borrowers.add(borrower);
    }

    // EFFECTS: returns a simulated score from 300 to 850; returns 300 when the
    //          borrower has no accounts
    public int calculateScore(BorrowerProfile borrower) {
        if (borrower.getAccounts().isEmpty()) {
            return MINIMUM_SCORE;
        }

        int score = MINIMUM_SCORE;
        score += calculatePaymentPoints(borrower.getTotalMissedPayments());
        score += calculateUtilizationPoints(borrower.getCreditUtilization());
        score += calculateHistoryPoints(borrower.getOldestAccountAgeInMonths());
        return Math.min(score, MAXIMUM_SCORE);
    }

    // EFFECTS: returns an explanation of the factors used to calculate the score
    public String getScoreExplanation(BorrowerProfile borrower) {
        if (borrower.getAccounts().isEmpty()) {
            return "Score: 300\nNo credit accounts have been added yet.";
        }

        int score = calculateScore(borrower);
        int missed = borrower.getTotalMissedPayments();
        double utilization = borrower.getCreditUtilization();
        int oldestAge = borrower.getOldestAccountAgeInMonths();

        return String.format(
                "Score: %d\nPayment history: %d missed payment(s).\n"
                        + "Credit utilization: %.1f%%.\nCredit history: oldest account is %d month(s) old.",
                score, missed, utilization, oldestAge);
    }

    // EFFECTS: awards up to 220 points for payment history
    private int calculatePaymentPoints(int missedPayments) {
        return Math.max(40, 220 - missedPayments * 40);
    }

    // EFFECTS: awards up to 220 points for credit utilization
    private int calculateUtilizationPoints(double utilization) {
        if (utilization <= 10) {
            return 220;
        } else if (utilization <= 30) {
            return 190;
        } else if (utilization <= 50) {
            return 130;
        } else if (utilization <= 75) {
            return 70;
        } else {
            return 20;
        }
    }

    // EFFECTS: awards up to 110 points for credit history length
    private int calculateHistoryPoints(int ageInMonths) {
        if (ageInMonths >= 120) {
            return 110;
        } else if (ageInMonths >= 60) {
            return 85;
        } else if (ageInMonths >= 24) {
            return 60;
        } else if (ageInMonths >= 12) {
            return 35;
        } else {
            return 15;
        }
    }

    public List<BorrowerProfile> getBorrowers() {
        return borrowers;
    }
}
