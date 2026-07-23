package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONObject;

import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;

// Reference: https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
// Represents a reader that reads a credit assessment system from a JSON file.
public class JsonReader {
    private String source;

    // EFFECTS: constructs a reader that reads from the source file
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads and returns a credit assessment system from the source file;
    //          throws IOException if the file cannot be read
    public CreditAssessmentSystem read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseCreditAssessmentSystem(jsonObject);
    }

    // EFFECTS: parses a credit assessment system from a JSON object and returns it
    private CreditAssessmentSystem parseCreditAssessmentSystem(JSONObject jsonObject) {
        CreditAssessmentSystem system = new CreditAssessmentSystem();
        addBorrowers(system, jsonObject);
        return system;
    }

    // MODIFIES: system
    // EFFECTS: parses borrowers from the JSON object and adds them to the system
    private void addBorrowers(CreditAssessmentSystem system, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("borrowers");

        for (Object json : jsonArray) {
            JSONObject nextBorrower = (JSONObject) json;
            addBorrower(system, nextBorrower);
        }
    }

    // MODIFIES: system
    // EFFECTS: parses a borrower from the JSON object and adds it to the system
    private void addBorrower(CreditAssessmentSystem system, JSONObject jsonObject) {
        String name = jsonObject.getString("name");
        BorrowerProfile borrower = new BorrowerProfile(name);
        addAccounts(borrower, jsonObject);
        system.addBorrower(borrower);
    }

    // MODIFIES: borrower
    // EFFECTS: parses credit accounts from the JSON object and adds them to borrower
    private void addAccounts(BorrowerProfile borrower, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("accounts");

        for (Object json : jsonArray) {
            JSONObject nextAccount = (JSONObject) json;
            addAccount(borrower, nextAccount);
        }
    }

    // MODIFIES: borrower
    // EFFECTS: parses a credit account from the JSON object and adds it to borrower
    private void addAccount(BorrowerProfile borrower, JSONObject jsonObject) {
        String accountName = jsonObject.getString("accountName");
        double creditLimit = jsonObject.getDouble("creditLimit");
        double balance = jsonObject.getDouble("balance");
        int ageInMonths = jsonObject.getInt("ageInMonths");
        int missedPayments = jsonObject.getInt("missedPayments");

        CreditAccount account = new CreditAccount(
                accountName, creditLimit, balance, ageInMonths, missedPayments);
        borrower.addAccount(account);
    }

    // EFFECTS: reads the source file and returns its contents as a string;
    //          throws IOException if the file cannot be read
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream =
                Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(line -> contentBuilder.append(line));
        }

        return contentBuilder.toString();
    }
}
