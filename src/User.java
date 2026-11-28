
import java.io.Serializable;

public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String username;
    private final String passwordHash;
    private final String salt;
    private final String role;

    protected User(String id, String name, String username,
                   String passwordHash, String salt, String role) {

        this.id = validate(id, "User ID");
        this.name = validate(name, "Name");
        this.username = validate(username, "Username");
        this.passwordHash = validate(passwordHash, "Password hash");
        this.salt = validate(salt, "Password salt");
        this.role = validate(role, "Role");
    }

    private String validate(String value, String field) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                field + " cannot be empty."
            );
        }

        return value.trim();
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "User ID: " + id +
               "\nName: " + name +
               "\nUsername: " + username +
               "\nRole: " + role;
    }
}
