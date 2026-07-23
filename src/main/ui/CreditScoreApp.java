package ui;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;
import persistence.JsonReader;
import persistence.JsonWriter;

// Console user interface for the Credit Score Simulator.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class CreditScoreApp {
    private static final String JSON_STORE = "./data/credit-system.json";
    private CreditAssessmentSystem system;
    private Scanner input;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;

    // EFFECTS: creates and runs the credit score simulator
    public CreditScoreApp() {
        system = new CreditAssessmentSystem();
        input = new Scanner(System.in);
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
        runApp();
    }

    // MODIFIES: this
    // EFFECTS: processes user input until the user quits
    private void runApp() {
        boolean running = true;
        System.out.println("Welcome to the Credit Score Simulator");
        System.out.println("For education only — not for real lending decisions.");
        while (running) {
            displayMenu();
            String command = input.nextLine().trim().toLowerCase();
            running = processCommand(command);
        }
        System.out.println("Goodbye!");
    }

    // MODIFIES: this
    // EFFECTS: processes the command; returns false when the user chooses to quit
    private boolean processCommand(String command) {
        if (command.equals("1")) {
            createBorrower();
        } else if (command.equals("2")) {
            listBorrowers();
        } else if (command.equals("3")) {
            addAccount();
        } else if (command.equals("4")) {
            showScore();
        } else if (command.equals("5")) {
            saveSystem();
        } else if (command.equals("6")) {
            loadSystem();
        } else if (command.equals("q")) {
            return false;
        } else {
            System.out.println("Please choose 1, 2, 3, 4, 5, 6, or q.");
        }
        return true;
    }

    // EFFECTS: displays the main menu
    private void displayMenu() {
        System.out.println("\nChoose an option:");
        System.out.println("1 - Create borrower profile");
        System.out.println("2 - View borrower profiles");
        System.out.println("3 - Add credit account");
        System.out.println("4 - Generate score and explanation");
        System.out.println("5 - Save credit assessment system");
        System.out.println("6 - Load credit assessment system");
        System.out.println("q - Quit");
    }

    // MODIFIES: this
    // EFFECTS: creates a borrower from user input
    private void createBorrower() {
        System.out.print("Borrower name: ");
        String name = input.nextLine();

        try {
            system.addBorrower(new BorrowerProfile(name));
            System.out.println("Borrower added.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    // EFFECTS: displays all borrower profiles
    private void listBorrowers() {
        List<BorrowerProfile> borrowers = system.getBorrowers();
        if (borrowers.isEmpty()) {
            System.out.println("No borrowers have been added.");
            return;
        }

        for (int index = 0; index < borrowers.size(); index++) {
            BorrowerProfile borrower = borrowers.get(index);
            System.out.println((index + 1) + " - " + borrower.getName()
                    + " (" + borrower.getAccounts().size() + " account(s))");
        }
    }

    // MODIFIES: this
    // EFFECTS: adds a credit account using values entered by the user
    private void addAccount() {
        BorrowerProfile borrower = chooseBorrower();
        if (borrower == null) {
            return;
        }

        try {
            System.out.print("Account name: ");
            String accountName = input.nextLine();
            double limit = readDouble("Credit limit: ");
            double balance = readDouble("Current balance: ");
            int age = readInt("Account age in months: ");
            int missed = readInt("Number of missed payments: ");

            borrower.addAccount(new CreditAccount(accountName, limit, balance, age, missed));
            System.out.println("Credit account added.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    // EFFECTS: displays the selected borrower's simulated score and explanation
    private void showScore() {
        BorrowerProfile borrower = chooseBorrower();
        if (borrower != null) {
            System.out.println(system.getScoreExplanation(borrower));
        }
    }

    // EFFECTS: saves the credit assessment system to file
    private void saveSystem() {
        try {
            jsonWriter.open();
            jsonWriter.write(system);
            jsonWriter.close();
            System.out.println("Credit assessment system saved.");
        } catch (FileNotFoundException exception) {
            System.out.println("Unable to save the credit assessment system.");
        }
    }

    // MODIFIES: this
    // EFFECTS: loads the credit assessment system from file
    private void loadSystem() {
        try {
            system = jsonReader.read();
            System.out.println("Credit assessment system loaded.");
        } catch (IOException exception) {
            System.out.println("Unable to load the credit assessment system.");
        }
    }

    // EFFECTS: asks the user to select and returns a borrower; returns null if
    //          there are no borrowers or the selection is invalid
    private BorrowerProfile chooseBorrower() {
        if (system.getBorrowers().isEmpty()) {
            System.out.println("Create a borrower first.");
            return null;
        }

        listBorrowers();
        try {
            int selection = readInt("Choose borrower number: ");
            if (selection < 1 || selection > system.getBorrowers().size()) {
                System.out.println("Invalid borrower number.");
                return null;
            }
            return system.getBorrowers().get(selection - 1);
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
            return null;
        }
    }

    // EFFECTS: reads and returns a decimal number
    private double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            return Double.parseDouble(input.nextLine());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please enter a valid number");
        }
    }

    // EFFECTS: reads and returns a whole number
    private int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(input.nextLine());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please enter a valid whole number");
        }
    }
}
