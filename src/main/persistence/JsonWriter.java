package persistence;

import java.io.FileNotFoundException;

import model.CreditAssessmentSystem;

// Reference: https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
// Represents a writer that writes a credit assessment system to a JSON file.
public class JsonWriter {
    private String destination;

    // EFFECTS: constructs a writer that writes to the destination file
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // MODIFIES: this
    // EFFECTS: opens the writer; throws FileNotFoundException if the destination
    //          file cannot be opened
    public void open() throws FileNotFoundException {
        // implementation will be added after tests
    }

    // MODIFIES: this
    // EFFECTS: writes the JSON representation of the system to the destination
    public void write(CreditAssessmentSystem system) {
        // implementation will be added after tests
    }

    // MODIFIES: this
    // EFFECTS: closes the writer
    public void close() {
        // implementation will be added after tests
    }
}