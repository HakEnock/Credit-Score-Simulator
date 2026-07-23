//reference:https://github.students.cs.ubc.ca/CPSC210/TellerApp.git

package model;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

// Represents a fictional borrower and their credit accounts.
public class BorrowerProfile implements Writable {
    private String name;
    private List<CreditAccount> accounts;

    // EFFECTS: creates a borrower with the given name and no credit accounts
    public BorrowerProfile(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Borrower name cannot be blank");
        }

        this.name = name.trim();
        accounts = new ArrayList<>();
    }

    // MODIFIES: this
    // EFFECTS: adds an account to this borrower
    public void addAccount(CreditAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Credit account cannot be null");
        }
        accounts.add(account);
    }

    // EFFECTS: returns this borrower profile as a JSON object
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("name", name);
        json.put("accounts", accountsToJson());
        return json;
    }

    // EFFECTS: returns this borrower's accounts as a JSON array
    private JSONArray accountsToJson() {
        JSONArray jsonArray = new JSONArray();

        for (CreditAccount account : accounts) {
            jsonArray.put(account.toJson());
        }

        return jsonArray;
    }

    // EFFECTS: returns the total balance across all accounts
    public double getTotalBalance() {
        double total = 0;
        for (CreditAccount account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    // EFFECTS: returns the total credit limit across all accounts
    public double getTotalCreditLimit() {
        double total = 0;
        for (CreditAccount account : accounts) {
            total += account.getCreditLimit();
        }
        return total;
    }

    // EFFECTS: returns the borrower's overall utilization as a percentage
    public double getCreditUtilization() {
        if (getTotalCreditLimit() == 0) {
            return 0;
        }
        return getTotalBalance() / getTotalCreditLimit() * 100;
    }

    // EFFECTS: returns the total number of missed payments across all accounts
    public int getTotalMissedPayments() {
        int total = 0;
        for (CreditAccount account : accounts) {
            total += account.getMissedPayments();
        }
        return total;
    }

    // EFFECTS: returns the age in months of the borrower's oldest account
    public int getOldestAccountAgeInMonths() {
        int oldestAge = 0;
        for (CreditAccount account : accounts) {
            if (account.getAgeInMonths() > oldestAge) {
                oldestAge = account.getAgeInMonths();
            }
        }
        return oldestAge;
    }

    public String getName() {
        return name;
    }

    public List<CreditAccount> getAccounts() {
        return accounts;
    }
}
