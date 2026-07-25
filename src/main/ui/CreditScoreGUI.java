package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;

// Graphical user interface for creating borrowers, viewing their credit
// accounts, and generating educational credit scores.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class CreditScoreGUI extends JFrame {
    private static final String[] ACCOUNT_COLUMNS = {
            "Account", "Limit", "Balance", "Utilization", "Age", "Missed Payments"
    };
    private static final String[] ACCOUNT_FIELD_LABELS = {
            "Account name:", "Credit limit:", "Current balance:",
            "Age in months:", "Missed payments:"
    };

    private CreditAssessmentSystem system;
    private DefaultListModel<String> borrowerListModel;
    private JList<String> borrowerList;
    private DefaultTableModel accountTableModel;
    private JTable accountTable;
    private JTextArea scoreArea;
    private JButton addAccountButton;
    private JButton generateScoreButton;

    // EFFECTS: creates and displays the credit score simulator GUI
    public CreditScoreGUI() {
        super("Credit Score Simulator");
        system = new CreditAssessmentSystem();
        initializeComponents();
        initializeFrame();
    }

    // MODIFIES: this
    // EFFECTS: initializes the interactive components used by this GUI
    private void initializeComponents() {
        borrowerListModel = new DefaultListModel<>();
        borrowerList = new JList<>(borrowerListModel);
        accountTableModel = new DefaultTableModel(ACCOUNT_COLUMNS, 0);
        accountTable = new JTable(accountTableModel);
        scoreArea = new JTextArea(6, 30);
        addAccountButton = new JButton("Add Credit Account");
        generateScoreButton = new JButton("Generate Score");
        configureComponents();
    }

    // MODIFIES: this
    // EFFECTS: configures component behaviour and event handlers
    private void configureComponents() {
        borrowerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        borrowerList.addListSelectionListener(event -> handleBorrowerSelection(event.getValueIsAdjusting()));
        accountTable.setDefaultEditor(Object.class, null);
        accountTable.setFillsViewportHeight(true);
        scoreArea.setEditable(false);
        scoreArea.setLineWrap(true);
        scoreArea.setWrapStyleWord(true);
        addAccountButton.addActionListener(event -> addCreditAccount());
        generateScoreButton.addActionListener(event -> generateScore());
        setAccountActionsEnabled(false);
    }

    // MODIFIES: this
    // EFFECTS: lays out and displays the main application window
    private void initializeFrame() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(createHeaderPanel(), BorderLayout.PAGE_START);
        add(createMainContent(), BorderLayout.CENTER);
        add(createFooterLabel(), BorderLayout.PAGE_END);
        setPreferredSize(new Dimension(960, 620));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // EFFECTS: returns the application header panel
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Credit Score Simulator", SwingConstants.CENTER);
        JLabel instruction = new JLabel(
                "Create a borrower, select them, and manage their credit accounts.",
                SwingConstants.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        panel.add(title, BorderLayout.PAGE_START);
        panel.add(instruction, BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the split pane containing borrowers and account details
    private JSplitPane createMainContent() {
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, createBorrowerPanel(), createAccountPanel());
        splitPane.setResizeWeight(0.3);
        splitPane.setDividerLocation(280);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        return splitPane;
    }

    // EFFECTS: returns the panel used to create and select borrowers
    private JPanel createBorrowerPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JButton createButton = new JButton("Create Borrower");
        createButton.addActionListener(event -> createBorrower());
        panel.setBorder(BorderFactory.createTitledBorder("Borrower Profiles"));
        panel.add(new JScrollPane(borrowerList), BorderLayout.CENTER);
        panel.add(createButton, BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the panel that displays accounts and score information
    private JPanel createAccountPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Selected Borrower's Credit Accounts"));
        panel.add(new JScrollPane(accountTable), BorderLayout.CENTER);
        panel.add(createAccountControls(), BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the account action and score output panel
    private JPanel createAccountControls() {
        JPanel container = new JPanel(new BorderLayout(8, 8));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(addAccountButton);
        buttons.add(generateScoreButton);
        scoreArea.setBorder(BorderFactory.createTitledBorder("Score Explanation"));
        container.add(buttons, BorderLayout.PAGE_START);
        container.add(new JScrollPane(scoreArea), BorderLayout.CENTER);
        return container;
    }

    // EFFECTS: returns the educational-use disclaimer shown below the GUI
    private JLabel createFooterLabel() {
        JLabel footer = new JLabel(
                "Educational simulation only - not for real lending decisions.",
                SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(4, 12, 10, 12));
        return footer;
    }

    // MODIFIES: this
    // EFFECTS: creates a borrower from user input and selects the new borrower
    private void createBorrower() {
        String name = JOptionPane.showInputDialog(this, "Borrower name:", "Create Borrower",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }
        try {
            BorrowerProfile borrower = new BorrowerProfile(name);
            system.addBorrower(borrower);
            borrowerListModel.addElement(borrower.getName());
            borrowerList.setSelectedIndex(borrowerListModel.size() - 1);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: adds an account to the selected borrower when valid data is entered
    private void addCreditAccount() {
        BorrowerProfile borrower = getSelectedBorrower();
        if (borrower == null) {
            return;
        }
        CreditAccount account = promptForAccount();
        if (account != null) {
            borrower.addAccount(account);
            refreshAccountTable();
            scoreArea.setText("Added " + account.getAccountName() + " to " + borrower.getName() + ".");
        }
    }

    // EFFECTS: prompts for and returns an account; returns null if cancelled or invalid
    private CreditAccount promptForAccount() {
        JTextField[] fields = createAccountFields();
        JPanel panel = createAccountFormPanel(fields);
        int option = JOptionPane.showConfirmDialog(this, panel, "Add Credit Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return null;
        }
        try {
            return buildAccount(fields);
        } catch (NumberFormatException exception) {
            showError("Enter valid numbers for limit, balance, age, and missed payments.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
        return null;
    }

    // EFFECTS: returns the input fields used to create a credit account
    private JTextField[] createAccountFields() {
        return new JTextField[] {
                new JTextField(),
                new JTextField("1000"),
                new JTextField("0"),
                new JTextField("0"),
                new JTextField("0")
        };
    }

    // EFFECTS: returns a labelled form containing the given account fields
    private JPanel createAccountFormPanel(JTextField[] fields) {
        JPanel panel = new JPanel(new GridLayout(fields.length, 2, 8, 8));
        for (int index = 0; index < fields.length; index++) {
            panel.add(new JLabel(ACCOUNT_FIELD_LABELS[index]));
            panel.add(fields[index]);
        }
        return panel;
    }

    // EFFECTS: returns a credit account parsed from the given input fields
    private CreditAccount buildAccount(JTextField[] fields) {
        String name = fields[0].getText();
        double limit = Double.parseDouble(fields[1].getText());
        double balance = Double.parseDouble(fields[2].getText());
        int age = Integer.parseInt(fields[3].getText());
        int missedPayments = Integer.parseInt(fields[4].getText());
        return new CreditAccount(name, limit, balance, age, missedPayments);
    }

    // MODIFIES: this
    // EFFECTS: displays the selected borrower's score and explanation
    private void generateScore() {
        BorrowerProfile borrower = getSelectedBorrower();
        if (borrower != null) {
            scoreArea.setText(system.getScoreExplanation(borrower));
        }
    }

    // MODIFIES: this
    // EFFECTS: updates the GUI when the borrower selection finishes changing
    private void handleBorrowerSelection(boolean isAdjusting) {
        if (isAdjusting) {
            return;
        }
        boolean hasSelection = getSelectedBorrower() != null;
        setAccountActionsEnabled(hasSelection);
        refreshAccountTable();
        if (hasSelection) {
            scoreArea.setText("Select an account action for " + getSelectedBorrower().getName() + ".");
        } else {
            scoreArea.setText("");
        }
    }

    // MODIFIES: this
    // EFFECTS: enables account actions exactly when a borrower is selected
    private void setAccountActionsEnabled(boolean enabled) {
        addAccountButton.setEnabled(enabled);
        generateScoreButton.setEnabled(enabled);
    }

    // MODIFIES: this
    // EFFECTS: displays every account belonging to the selected borrower
    private void refreshAccountTable() {
        accountTableModel.setRowCount(0);
        BorrowerProfile borrower = getSelectedBorrower();
        if (borrower == null) {
            return;
        }
        for (CreditAccount account : borrower.getAccounts()) {
            accountTableModel.addRow(createAccountRow(account));
        }
    }

    // EFFECTS: returns the table row used to display the given account
    private Object[] createAccountRow(CreditAccount account) {
        return new Object[] {
                account.getAccountName(),
                String.format("$%,.2f", account.getCreditLimit()),
                String.format("$%,.2f", account.getBalance()),
                String.format("%.1f%%", account.getUtilization()),
                account.getAgeInMonths() + " months",
                account.getMissedPayments()
        };
    }

    // EFFECTS: returns the selected borrower, or null when none is selected
    private BorrowerProfile getSelectedBorrower() {
        int index = borrowerList.getSelectedIndex();
        if (index < 0 || index >= system.getBorrowers().size()) {
            return null;
        }
        return system.getBorrowers().get(index);
    }

    // EFFECTS: displays an error message with the given text
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }
}
