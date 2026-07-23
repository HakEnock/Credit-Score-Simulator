package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.FileNotFoundException;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;
import model.BorrowerProfile;
import model.CreditAccount;
import model.CreditAssessmentSystem;

// Reference: https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
// Tests the JSON writer for the credit assessment system.
@ExcludeFromJacocoGeneratedReport
public class JsonWriterTest {

    @Test
    void testWriterEmptyCreditSystem() {
        try {
            CreditAssessmentSystem system = new CreditAssessmentSystem();
            JsonWriter writer =
                    new JsonWriter("./data/testWriterEmptyCreditSystem.json");

            writer.open();
            writer.write(system);
            writer.close();

            JsonReader reader =
                    new JsonReader("./data/testWriterEmptyCreditSystem.json");
            system = reader.read();

            assertEquals(0, system.getBorrowers().size());
        } catch (IOException exception) {
            fail("The empty credit system should be writable");
        }
    }

    @Test
    void testWriterInvalidFile() {
        JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");

        assertThrows(FileNotFoundException.class, () -> writer.open());
    }

    @Test
    void testWriterGeneralCreditSystem() {
        try {
            CreditAssessmentSystem system = createGeneralSystem();
            JsonWriter writer =
                    new JsonWriter("./data/testWriterGeneralCreditSystem.json");
            writer.open();
            writer.write(system);
            writer.close();
            JsonReader reader =
                    new JsonReader("./data/testWriterGeneralCreditSystem.json");
            CreditAssessmentSystem savedSystem = reader.read();
            checkGeneralSystem(savedSystem);
        } catch (IOException exception) {
            fail("The populated credit system should be writable");
        }
    }

    private CreditAssessmentSystem createGeneralSystem() {
        CreditAssessmentSystem system = new CreditAssessmentSystem();
        BorrowerProfile alex = new BorrowerProfile("Alex Morgan");
        alex.addAccount(new CreditAccount("Visa", 5000, 1000, 36, 1));
        alex.addAccount(new CreditAccount("Mastercard", 3000, 300, 18, 0));
        system.addBorrower(alex);
        system.addBorrower(new BorrowerProfile("Sam Lee"));
        return system;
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
