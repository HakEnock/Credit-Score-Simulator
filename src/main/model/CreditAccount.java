package model;

// Represents one fictional credit account belonging to a borrower.
public class CreditAccount {
    private String accountName;
    private double creditLimit;
    private double balance;
    private int ageInMonths;
    private int missedPayments;

    // REQUIRES: creditLimit > 0, balance >= 0, ageInMonths >= 0,
    //           missedPayments >= 0
    // EFFECTS: creates a credit account with the given information
    public CreditAccount(String accountName, double creditLimit, double balance,
                         int ageInMonths, int missedPayments) {
        if (accountName == null || accountName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account name cannot be blank");
        }
        if (creditLimit <= 0 || balance < 0 || ageInMonths < 0 || missedPayments < 0) {
            throw new IllegalArgumentException("Account numbers cannot be negative");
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
