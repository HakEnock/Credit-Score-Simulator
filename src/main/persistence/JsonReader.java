package persistence;

import java.io.IOException;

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
        return null;
    }
}