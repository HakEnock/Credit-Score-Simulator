package persistence;

import org.json.JSONObject;

// Reference: https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo.git
// Represents an object that can be converted to JSON.
public interface Writable {

    // EFFECTS: returns this object as a JSON object
    JSONObject toJson();
}
