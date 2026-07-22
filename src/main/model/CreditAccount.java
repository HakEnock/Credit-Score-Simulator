package model;

// Represents one fictional credit account belonging to a borrower.
public class CreditAccount {
    private String accountName;
    private double creditLimit;
    private double balance;
    private int ageInMonths;
    private int missedPayments;

    // EFFECTS: creates a credit account with the given information; throws
    //          IllegalArgumentException if the name or account values are invalid
    public CreditAccount(String accountName, double creditLimit, double balance,
                         int ageInMonths, int missedPayments) {
        if (accountName == null || accountName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account name cannot be blank");
        }
        if (!Double.isFinite(creditLimit) || !Double.isFinite(balance)
                || creditLimit <= 0 || balance < 0 || ageInMonths < 0 || missedPayments < 0) {
            throw new IllegalArgumentException("Account values must be finite and within valid ranges");
        }

        this.accountName = accountName.trim();
        this.creditLimit = creditLimit;
        this.balance = balance;
        this.ageInMonths = ageInMonths;
        this.missedPayments = missedPayments;
    }

    // EFFECTS: returns this account's utilization as a percentage
    public double getUtilization() {
        return balance / creditLimit * 100;
    }

    public String getAccountName() {
        return accountName;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public double getBalance() {
        return balance;
    }

    public int getAgeInMonths() {
        return ageInMonths;
    }

    public int getMissedPayments() {
        return missedPayments;
    }
}
