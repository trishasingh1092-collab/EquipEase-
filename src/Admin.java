
public class Admin extends User {

    private static final long serialVersionUID = 1L;

    public Admin(String id, String name, String username,
                 String passwordHash, String salt) {

        super(
            id,
            name,
            username,
            passwordHash,
            salt,
            "ADMIN"
        );
    }
}
