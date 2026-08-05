package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.FileNotFoundException;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;
import persistence.JsonReader;
import persistence.JsonWriter;

// Graphical user interface for creating borrowers, managing credit accounts,
// generating visual credit scores, and saving or loading application data.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class CreditScoreGUI extends JFrame {
    private static final String JSON_STORE = "./data/credit-system.json";
    private static final String[] ACCOUNT_COLUMNS = {
            "Account", "Credit Limit", "Balance", "Utilization", "Age", "Missed Payments"
    };

    private CreditAssessmentSystem system;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private DefaultListModel<String> borrowerListModel;
    private JList<String> borrowerList;
    private DefaultTableModel accountTableModel;
    private JTable accountTable;
    private JTextField accountNameField;
    private JTextField creditLimitField;
    private JTextField balanceField;
    private JTextField ageField;
    private JTextField missedPaymentsField;
    private JButton addAccountButton;
    private JButton generateScoreButton;
    private ScoreGaugePanel scoreGauge;
    private JLabel paymentValueLabel;
    private JLabel utilizationValueLabel;
    private JLabel historyValueLabel;
    private JLabel statusLabel;

    // EFFECTS: creates and displays the credit score simulator GUI
    public CreditScoreGUI() {
        super("Credit Score Simulator");
        system = new CreditAssessmentSystem();
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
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
        createAccountFields();
        addAccountButton = new JButton("Add Account");
        generateScoreButton = new JButton("Generate Score");
        scoreGauge = new ScoreGaugePanel();
        createFactorLabels();
        statusLabel = new JLabel("Create a borrower to begin.");
        configureComponents();
    }

    // MODIFIES: this
    // EFFECTS: initializes the text fields used to add a credit account
    private void createAccountFields() {
        accountNameField = new JTextField();
        creditLimitField = new JTextField();
        balanceField = new JTextField();
        ageField = new JTextField();
        missedPaymentsField = new JTextField("0");
    }

    // MODIFIES: this
    // EFFECTS: initializes the score factor value labels
    private void createFactorLabels() {
        paymentValueLabel = new JLabel("Not calculated");
        utilizationValueLabel = new JLabel("Not calculated");
        historyValueLabel = new JLabel("Not calculated");
    }

    // MODIFIES: this
    // EFFECTS: configures component behaviour, appearance, and event handlers
    private void configureComponents() {
        configureBorrowerList();
        configureAccountTable();
        addAccountButton.addActionListener(event -> addCreditAccount());
        generateScoreButton.addActionListener(event -> generateScore());
        setAccountActionsEnabled(false);
    }

    // MODIFIES: this
    // EFFECTS: configures borrower selection and appearance
    private void configureBorrowerList() {
        borrowerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        borrowerList.setFixedCellHeight(32);
        borrowerList.setCellRenderer(createBorrowerRenderer());
        borrowerList.addListSelectionListener(event -> handleBorrowerSelection(event.getValueIsAdjusting()));
    }

    // EFFECTS: returns the renderer used for borrower names
    private DefaultListCellRenderer createBorrowerRenderer() {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        renderer.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return renderer;
    }

    // MODIFIES: this
    // EFFECTS: configures the account table as a read-only table
    private void configureAccountTable() {
        accountTable.setDefaultEditor(Object.class, null);
        accountTable.setFillsViewportHeight(true);
        accountTable.setRowHeight(26);
        accountTable.setDefaultRenderer(Object.class, createTableRenderer());
        configureColumnWidths();
    }

    // MODIFIES: this
    // EFFECTS: assigns readable widths to every account table column
    private void configureColumnWidths() {
        int[] widths = {120, 105, 105, 100, 95, 135};
        accountTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int index = 0; index < widths.length; index++) {
            accountTable.getColumnModel().getColumn(index).setPreferredWidth(widths[index]);
        }
    }

    // EFFECTS: returns the renderer used to align account table cells
    private DefaultTableCellRenderer createTableRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        return renderer;
    }

    // MODIFIES: this
    // EFFECTS: lays out and displays the main application window
    private void initializeFrame() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.add(createHeaderPanel(), BorderLayout.PAGE_START);
        page.add(createDashboardPanel(), BorderLayout.CENTER);
        page.add(createStatusBar(), BorderLayout.PAGE_END);
        setContentPane(page);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1320, 780));
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // EFFECTS: returns the application header and persistence controls
    private JPanel createHeaderPanel() {
        JPanel container = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        JLabel title = new JLabel("  Credit Score Simulator");
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        header.add(title, BorderLayout.LINE_START);
        header.add(createPersistenceButtons(), BorderLayout.LINE_END);
        container.add(header, BorderLayout.PAGE_START);
        container.add(createWorkflowPanel(), BorderLayout.PAGE_END);
        return container;
    }

    // EFFECTS: returns the save and load button group
    private JPanel createPersistenceButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton loadButton = new JButton("Load Data");
        JButton saveButton = new JButton("Save Data");
        loadButton.addActionListener(event -> loadSystem());
        saveButton.addActionListener(event -> saveSystem());
        buttons.setOpaque(false);
        buttons.add(loadButton);
        buttons.add(saveButton);
        return buttons;
    }

    // EFFECTS: returns the four-step workflow indicator
    private JPanel createWorkflowPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panel.add(createWorkflowStep("Borrower Profile"));
        panel.add(createArrowLabel());
        panel.add(createWorkflowStep("Credit Accounts"));
        panel.add(createArrowLabel());
        panel.add(createWorkflowStep("Calculate Factors"));
        panel.add(createArrowLabel());
        panel.add(createWorkflowStep("Simulated Score"));
        return panel;
    }

    // EFFECTS: returns a workflow step label
    private JLabel createWorkflowStep(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(140, 28));
        return label;
    }

    // EFFECTS: returns an arrow label used between workflow steps
    private JLabel createArrowLabel() {
        JLabel arrow = new JLabel(">", SwingConstants.CENTER);
        arrow.setPreferredSize(new Dimension(24, 28));
        return arrow;
    }

    // EFFECTS: returns the three-column application dashboard
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        panel.add(createBorrowerPanel(), BorderLayout.LINE_START);
        panel.add(createAccountPanel(), BorderLayout.CENTER);
        panel.add(createScorePanel(), BorderLayout.LINE_END);
        return panel;
    }

    // EFFECTS: returns the panel used to create and select borrowers
    private JPanel createBorrowerPanel() {
        JPanel panel = createSectionPanel("Borrowers");
        JButton createButton = new JButton("+  Add Borrower");
        createButton.addActionListener(event -> createBorrower());
        panel.setPreferredSize(new Dimension(220, 580));
        panel.add(new JScrollPane(borrowerList), BorderLayout.CENTER);
        panel.add(wrapButton(createButton), BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the panel that displays accounts and the account form
    private JPanel createAccountPanel() {
        JPanel panel = createSectionPanel("Credit Accounts");
        JScrollPane tableScroll = new JScrollPane(accountTable);
        tableScroll.setPreferredSize(new Dimension(650, 245));
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(createAccountFormPanel(), BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the form used to add accounts and generate scores
    private JPanel createAccountFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = createFormConstraints();
        panel.setBorder(BorderFactory.createTitledBorder("Add Credit Account"));
        addFormField(panel, constraints, "Account Name", accountNameField, 0, 0);
        addFormField(panel, constraints, "Current Balance", balanceField, 1, 0);
        addFormField(panel, constraints, "Credit Limit", creditLimitField, 0, 1);
        addFormField(panel, constraints, "Missed Payments", missedPaymentsField, 1, 1);
        addFormField(panel, constraints, "Account Age (months)", ageField, 0, 2);
        addAccountFormButtons(panel, constraints);
        return panel;
    }

    // EFFECTS: returns the shared layout constraints for the account form
    private GridBagConstraints createFormConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1.0;
        constraints.insets = new Insets(6, 8, 6, 8);
        return constraints;
    }

    // MODIFIES: panel, constraints
    // EFFECTS: adds a labelled input field to the requested form position
    private void addFormField(JPanel panel, GridBagConstraints constraints,
                              String label, Component field, int column, int row) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 5));
        fieldPanel.setOpaque(false);
        fieldPanel.add(new JLabel(label), BorderLayout.PAGE_START);
        fieldPanel.add(field, BorderLayout.CENTER);
        constraints.gridx = column;
        constraints.gridy = row;
        panel.add(fieldPanel, constraints);
    }

    // MODIFIES: panel, constraints
    // EFFECTS: adds the account and score actions to the form
    private void addAccountFormButtons(JPanel panel, GridBagConstraints constraints) {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(generateScoreButton);
        buttons.add(addAccountButton);
        constraints.gridx = 1;
        constraints.gridy = 2;
        panel.add(buttons, constraints);
    }

    // EFFECTS: returns the score gauge, factor values, and disclaimer panel
    private JPanel createScorePanel() {
        JPanel panel = createSectionPanel("Simulated Credit Score");
        panel.setPreferredSize(new Dimension(330, 580));
        panel.add(scoreGauge, BorderLayout.PAGE_START);
        panel.add(createFactorPanel(), BorderLayout.CENTER);
        panel.add(createDisclaimer(), BorderLayout.PAGE_END);
        return panel;
    }

    // EFFECTS: returns the three score factor panels
    private JPanel createFactorPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        panel.add(createFactorPanel("Payment History", paymentValueLabel));
        panel.add(createFactorPanel("Credit Utilization", utilizationValueLabel));
        panel.add(createFactorPanel("Credit History", historyValueLabel));
        return panel;
    }

    // EFFECTS: returns a panel displaying one credit factor
    private JPanel createFactorPanel(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    // EFFECTS: returns the educational-use disclaimer
    private JLabel createDisclaimer() {
        JLabel label = new JLabel(
                "<html><div style='text-align:center;'>For education only - not for<br>"
                        + "lending decisions.</div></html>",
                SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 6));
        return label;
    }

    // EFFECTS: returns a dashboard section with the given title
    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }

    // EFFECTS: returns a padded panel containing the given button
    private JPanel wrapButton(JButton button) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        wrapper.add(button, BorderLayout.CENTER);
        return wrapper;
    }

    // EFFECTS: returns the application status bar
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(7, 18, 8, 18));
        panel.add(statusLabel, BorderLayout.LINE_START);
        return panel;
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
            statusLabel.setText("Created borrower " + borrower.getName() + ".");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    // MODIFIES: this
    // EFFECTS: adds an account to the selected borrower from the inline form
    private void addCreditAccount() {
        BorrowerProfile borrower = getSelectedBorrower();
        if (borrower == null) {
            showError("Select or create a borrower first.");
            return;
        }
        try {
            CreditAccount account = buildAccountFromFields();
            borrower.addAccount(account);
            refreshAccountTable();
            clearAccountFields();
            resetScoreDisplay();
            statusLabel.setText("Added " + account.getAccountName() + " to " + borrower.getName() + ".");
        } catch (NumberFormatException exception) {
            showError("Enter valid numbers for limit, balance, age, and missed payments.");
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    // EFFECTS: returns a credit account parsed from the account form
    private CreditAccount buildAccountFromFields() {
        String name = accountNameField.getText();
        double limit = Double.parseDouble(creditLimitField.getText());
        double balance = Double.parseDouble(balanceField.getText());
        int age = Integer.parseInt(ageField.getText());
        int missedPayments = Integer.parseInt(missedPaymentsField.getText());
        return new CreditAccount(name, limit, balance, age, missedPayments);
    }

    // MODIFIES: this
    // EFFECTS: clears the account form and restores the missed payment default
    private void clearAccountFields() {
        accountNameField.setText("");
        creditLimitField.setText("");
        balanceField.setText("");
        ageField.setText("");
        missedPaymentsField.setText("0");
        accountNameField.requestFocusInWindow();
    }

    // MODIFIES: this
    // EFFECTS: animates and displays the selected borrower's score and factors
    private void generateScore() {
        BorrowerProfile borrower = getSelectedBorrower();
        if (borrower == null) {
            showError("Select or create a borrower first.");
            return;
        }
        int score = system.calculateScore(borrower);
        scoreGauge.setScore(score);
        updateFactorCards(borrower);
        statusLabel.setText("Generated a simulated score for " + borrower.getName() + ".");
    }

    // MODIFIES: this
    // EFFECTS: displays the score factors for the given borrower
    private void updateFactorCards(BorrowerProfile borrower) {
        int missed = borrower.getTotalMissedPayments();
        String paymentText = missed + (missed == 1 ? " missed payment" : " missed payments");
        paymentValueLabel.setText(paymentText);
        utilizationValueLabel.setText(String.format("%.1f%%", borrower.getCreditUtilization()));
        historyValueLabel.setText(
                "Oldest account: " + borrower.getOldestAccountAgeInMonths() + " months");
    }

    // MODIFIES: this
    // EFFECTS: saves all borrower and account data to the JSON data file
    private void saveSystem() {
        try {
            jsonWriter.open();
            jsonWriter.write(system);
            jsonWriter.close();
            statusLabel.setText("Saved data to " + JSON_STORE + ".");
            showInformation("Application data saved successfully.");
        } catch (FileNotFoundException exception) {
            showError("Unable to save application data.");
        }
    }

    // MODIFIES: this
    // EFFECTS: loads borrower and account data from the JSON data file
    private void loadSystem() {
        try {
            system = jsonReader.read();
            refreshBorrowerList();
            resetScoreDisplay();
            statusLabel.setText("Loaded data from " + JSON_STORE + ".");
            showInformation("Application data loaded successfully.");
        } catch (IOException exception) {
            showError("Unable to load application data.");
        }
    }

    // MODIFIES: this
    // EFFECTS: displays every loaded borrower and selects the first when available
    private void refreshBorrowerList() {
        borrowerListModel.clear();
        for (BorrowerProfile borrower : system.getBorrowers()) {
            borrowerListModel.addElement(borrower.getName());
        }
        if (borrowerListModel.isEmpty()) {
            borrowerList.clearSelection();
            refreshAccountTable();
        } else {
            borrowerList.setSelectedIndex(0);
        }
    }

    // MODIFIES: this
    // EFFECTS: updates the GUI when the borrower selection finishes changing
    private void handleBorrowerSelection(boolean isAdjusting) {
        if (isAdjusting) {
            return;
        }
        BorrowerProfile borrower = getSelectedBorrower();
        setAccountActionsEnabled(borrower != null);
        refreshAccountTable();
        resetScoreDisplay();
        if (borrower != null) {
            statusLabel.setText("Selected " + borrower.getName() + ".");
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

    // MODIFIES: this
    // EFFECTS: resets the gauge and factor cards to their initial values
    private void resetScoreDisplay() {
        scoreGauge.resetScore();
        paymentValueLabel.setText("Not calculated");
        utilizationValueLabel.setText("Not calculated");
        historyValueLabel.setText("Not calculated");
    }

    // EFFECTS: returns the selected borrower, or null when none is selected
    private BorrowerProfile getSelectedBorrower() {
        int index = borrowerList.getSelectedIndex();
        if (index < 0 || index >= system.getBorrowers().size()) {
            return null;
        }
        return system.getBorrowers().get(index);
    }

    // EFFECTS: displays an error dialog with the given text
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Credit Score Simulator",
                JOptionPane.ERROR_MESSAGE);
    }

    // EFFECTS: displays an information dialog with the given text
    private void showInformation(String message) {
        JOptionPane.showMessageDialog(this, message, "Credit Score Simulator",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
