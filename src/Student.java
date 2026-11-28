
import java.io.Serializable;

public class Student extends User implements Serializable {

    private static final long serialVersionUID = 1L;

    public Student(String id, String name, String username,
                   String passwordHash, String salt) {

        super(
            validate(id, "Student ID"),
            validate(name, "Student name"),
            validate(username, "Username"),
            validate(passwordHash, "Password hash"),
            validate(salt, "Password salt"),
            "STUDENT"
        );
    }

    private static String validate(String value, String field) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                field + " cannot be empty."
            );
        }

        return value.trim();
    }
}
