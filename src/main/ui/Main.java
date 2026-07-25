package ui;

import javax.swing.SwingUtilities;

// Starts the Credit Score Simulator graphical user interface.
@ca.ubc.cs.ExcludeFromJacocoGeneratedReport
public class Main {

    // EFFECTS: schedules creation of the GUI on Swing's event-dispatch thread
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CreditScoreGUI::new);
    }
}
