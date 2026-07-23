package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;

// Reference: https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
// Tests the JSON reader for the credit assessment system.
@ExcludeFromJacocoGeneratedReport
public class JsonReaderTest {

    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");

        assertThrows(IOException.class, () -> reader.read());
    }

    @Test
    void testReaderEmptyCreditSystem() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyCreditSystem.json");

        try {
            CreditAssessmentSystem system = reader.read();

            assertEquals(0, system.getBorrowers().size());
        } catch (IOException exception) {
            fail("The empty credit system should be readable");
        }
    }

    @Test
    void testReaderGeneralCreditSystem() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralCreditSystem.json");

        try {
            CreditAssessmentSystem system = reader.read();

            assertEquals(2, system.getBorrowers().size());

            BorrowerProfile alex = system.getBorrowers().get(0);
            assertEquals("Alex Morgan", alex.getName());
            assertEquals(2, alex.getAccounts().size());

            CreditAccount visa = alex.getAccounts().get(0);
            assertEquals("Visa", visa.getAccountName());
            assertEquals(5000, visa.getCreditLimit());
            assertEquals(1000, visa.getBalance());
            assertEquals(36, visa.getAgeInMonths());
            assertEquals(1, visa.getMissedPayments());

            CreditAccount mastercard = alex.getAccounts().get(1);
            assertEquals("Mastercard", mastercard.getAccountName());
            assertEquals(3000, mastercard.getCreditLimit());
            assertEquals(300, mastercard.getBalance());
            assertEquals(18, mastercard.getAgeInMonths());
            assertEquals(0, mastercard.getMissedPayments());

            BorrowerProfile sam = system.getBorrowers().get(1);
            assertEquals("Sam Lee", sam.getName());
            assertEquals(0, sam.getAccounts().size());
        } catch (IOException exception) {
            fail("The populated credit system should be readable");
        }
    }
}
