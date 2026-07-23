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
            CreditAssessmentSystem system = new CreditAssessmentSystem();

            BorrowerProfile alex = new BorrowerProfile("Alex Morgan");
            alex.addAccount(new CreditAccount("Visa", 5000, 1000, 36, 1));
            alex.addAccount(new CreditAccount("Mastercard", 3000, 300, 18, 0));
            system.addBorrower(alex);
            system.addBorrower(new BorrowerProfile("Sam Lee"));

            JsonWriter writer =
                    new JsonWriter("./data/testWriterGeneralCreditSystem.json");
            writer.open();
            writer.write(system);
            writer.close();

            JsonReader reader =
                    new JsonReader("./data/testWriterGeneralCreditSystem.json");
            CreditAssessmentSystem savedSystem = reader.read();

            assertEquals(2, savedSystem.getBorrowers().size());

            BorrowerProfile savedAlex = savedSystem.getBorrowers().get(0);
            assertEquals("Alex Morgan", savedAlex.getName());
            assertEquals(2, savedAlex.getAccounts().size());

            CreditAccount visa = savedAlex.getAccounts().get(0);
            assertEquals("Visa", visa.getAccountName());
            assertEquals(5000, visa.getCreditLimit());
            assertEquals(1000, visa.getBalance());
            assertEquals(36, visa.getAgeInMonths());
            assertEquals(1, visa.getMissedPayments());

            CreditAccount mastercard = savedAlex.getAccounts().get(1);
            assertEquals("Mastercard", mastercard.getAccountName());
            assertEquals(3000, mastercard.getCreditLimit());
            assertEquals(300, mastercard.getBalance());
            assertEquals(18, mastercard.getAgeInMonths());
            assertEquals(0, mastercard.getMissedPayments());

            BorrowerProfile savedSam = savedSystem.getBorrowers().get(1);
            assertEquals("Sam Lee", savedSam.getName());
            assertEquals(0, savedSam.getAccounts().size());
        } catch (IOException exception) {
            fail("The populated credit system should be writable");
        }
    }
}
