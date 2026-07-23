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

            checkGeneralSystem(system);
        } catch (IOException exception) {
            fail("The populated credit system should be readable");
        }
    }

    private void checkGeneralSystem(CreditAssessmentSystem system) {
        assertEquals(2, system.getBorrowers().size());
        BorrowerProfile alex = system.getBorrowers().get(0);
        assertEquals("Alex Morgan", alex.getName());
        assertEquals(2, alex.getAccounts().size());
        checkAccount("Visa", 5000, 1000, 36, 1, alex.getAccounts().get(0));
        checkAccount("Mastercard", 3000, 300, 18, 0, alex.getAccounts().get(1));
        BorrowerProfile sam = system.getBorrowers().get(1);
        assertEquals("Sam Lee", sam.getName());
        assertEquals(0, sam.getAccounts().size());
    }

    private void checkAccount(String name, double limit, double balance,
                              int age, int missed, CreditAccount account) {
        assertEquals(name, account.getAccountName());
        assertEquals(limit, account.getCreditLimit());
        assertEquals(balance, account.getBalance());
        assertEquals(age, account.getAgeInMonths());
        assertEquals(missed, account.getMissedPayments());
    }
}
