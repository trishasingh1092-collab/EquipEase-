
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class App {

    private final Scanner sc;
    private final DataStore store;
    private final DataStore.AppData data;

    public App(Scanner sc, DataStore store) {
        this.sc = sc;
        this.store = store;
        this.data = store.getData();
    }

    // ================= MAIN MENU =================

    public void start() {
        while (true) {
            System.out.println("\n========== EQUIPEASE ==========");
            System.out.println("1. Student Registration");
            System.out.println("2. Student Login");
            System.out.println("3. Admin Login");
            System.out.println("4. First-time Admin Setup");
            System.out.println("0. Exit");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1:
                    registerStudent();
                    break;
                case 2:
                    login(Student.class);
                    break;
                case 3:
                    login(Admin.class);
                    break;
                case 4:
                    createAdmin();
                    break;
                case 0:
                    store.save();
                    System.out.println("Thank you for using EquipEase!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ================= STUDENT REGISTRATION =================

    private void registerStudent() {
        System.out.println("\n--- Student Registration ---");

        String name = readRequiredText("Full name: ");
        String username = readRequiredText("Create username: ");

        if (findUser(username) != null) {
            System.out.println("Username already exists.");
            return;
        }

        String password = readRequiredText("Create password: ");

        String salt = makeSalt();
        String passwordHash = hashPassword(password, salt);

        Student student = new Student(
                newId("ST"),
                name,
                username,
                passwordHash,
                salt
        );

        data.users.add(student);
        store.save();

        System.out.println("Registration successful!");
        System.out.println("Your Student ID is: " + student.getId());
    }

    // ================= ADMIN SETUP =================

    private void createAdmin() {

        for (User user : data.users) {
            if (user instanceof Admin) {
                System.out.println("An admin account already exists.");
                return;
            }
        }

        System.out.println("\n--- First-time Admin Setup ---");

        String name = readRequiredText("Admin name: ");
        String username = readRequiredText("Admin username: ");

        if (findUser(username) != null) {
            System.out.println("Username already exists.");
            return;
        }

        String password = readRequiredText("Create password: ");

        String salt = makeSalt();
        String passwordHash = hashPassword(password, salt);

        Admin admin = new Admin(
                newId("AD"),
                name,
                username,
                passwordHash,
                salt
        );

        data.users.add(admin);
        store.save();

        System.out.println("Admin account created successfully!");
    }

    // ================= LOGIN =================

    private void login(Class<? extends User> accountType) {

        System.out.println("\n--- Login ---");

        String username = readRequiredText("Username: ");
        String password = readRequiredText("Password: ");

        User user = findUser(username);

        if (user == null ||
                !accountType.isInstance(user) ||
                !verifyPassword(
                        password,
                        user.getSalt(),
                        user.getPasswordHash())) {

            System.out.println("Incorrect username or password.");
            return;
        }

        System.out.println("\nWelcome, " + user.getName() + "!");

        if (user instanceof Admin) {
            adminMenu((Admin) user);
        } else {
            studentMenu((Student) user);
        }
    }

    // ================= STUDENT MENU =================

    private void studentMenu(Student student) {

        while (true) {
            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("1. View Equipment");
            System.out.println("2. Search Equipment");
            System.out.println("3. Request Equipment");
            System.out.println("4. My Requests");
            System.out.println("5. My Borrowed Equipment");
            System.out.println("0. Logout");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1:
                    showEquipment(false);
                    break;
                case 2:
                    searchEquipment(false);
                    break;
                case 3:
                    requestEquipment(student);
                    break;
                case 4:
                    showMyRequests(student);
                    break;
                case 5:
                    showMyLoans(student);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ================= ADMIN MENU =================

    private void adminMenu(Admin admin) {

        while (true) {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add Equipment");
            System.out.println("2. View Inventory");
            System.out.println("3. Search Equipment");
            System.out.println("4. Update Equipment Details");
            System.out.println("5. Manage Equipment Quantity");
            System.out.println("6. Activate / Deactivate Equipment");
            System.out.println("7. Review Student Requests");
            System.out.println("8. Issue Approved Request");
            System.out.println("9. Record Equipment Return");
            System.out.println("10. View Overdue Loans");
            System.out.println("0. Logout");

            int choice = readInt("Choose: ");

            switch (choice) {
                case 1:
                    addEquipment();
                    break;
                case 2:
                    showEquipment(true);
                    break;
                case 3:
                    searchEquipment(true);
                    break;
                case 4:
                    updateEquipment();
                    break;
                case 5:
                    manageQuantity();
                    break;
                case 6:
                    changeEquipmentStatus();
                    break;
                case 7:
                    reviewRequests();
                    break;
                case 8:
                    issueApprovedRequest();
                    break;
                case 9:
                    recordReturn();
                    break;
                case 10:
                    showOverdueLoans();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ================= EQUIPMENT MANAGEMENT =================

    // Add new equipment to inventory

    private void addEquipment() {

        System.out.println("\n--- Add Equipment ---");

        String name = readRequiredText("Equipment name: ");
        String category = readRequiredText("Category: ");
        int quantity = readInt("Quantity: ");

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        Equipment item = new Equipment(
                newId("EQ"),
                name,
                category,
                quantity
        );

        data.equipment.add(item);
        store.save();

        System.out.println("\nEquipment added successfully!");
        System.out.println("Equipment ID: " + item.getId());
    }

    // Display equipment inventory

    private void showEquipment(boolean includeInactive) {

        System.out.println("\n---------------- EQUIPMENT INVENTORY ----------------");

        System.out.printf(
                "%-10s %-22s %-16s %-8s %-10s %-10s%n",
                "ID", "NAME", "CATEGORY",
                "TOTAL", "AVAILABLE", "STATUS"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );

        boolean found = false;

        for (Equipment item : data.equipment) {

            if (includeInactive || item.isActive()) {
                item.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No equipment found.");
        }
    }

    // Search equipment by name or category

    private void searchEquipment(boolean includeInactive) {

        System.out.println("\n--- Search Equipment ---");

        String query = readRequiredText(
                "Enter equipment name or category: "
        ).toLowerCase();

        boolean found = false;

        for (Equipment item : data.equipment) {

            boolean matches =
                    item.getName().toLowerCase().contains(query) ||
                    item.getCategory().toLowerCase().contains(query);

            if (matches && (includeInactive || item.isActive())) {
                item.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching equipment found.");
        }
    }

    // Update equipment name and category

    private void updateEquipment() {

        System.out.println("\n--- Update Equipment ---");

        showEquipment(true);

        String id = readRequiredText("Enter Equipment ID: ");

        Equipment item = findEquipment(id);

        if (item == null) {
            System.out.println("Equipment not found.");
            return;
        }

        System.out.println("Current name: " + item.getName());
        System.out.println("Current category: " + item.getCategory());

        System.out.println(
                "Leave a field empty to keep its current value."
        );

        String newName = readText("New name: ");
        String newCategory = readText("New category: ");

        if (newName.isEmpty() && newCategory.isEmpty()) {
            System.out.println("No changes made.");
            return;
        }

        if (!newName.isEmpty()) {
            item.setName(newName);
        }

        if (!newCategory.isEmpty()) {
            item.setCategory(newCategory);
        }

        store.save();

        System.out.println("Equipment details updated successfully!");
    }

    // Increase or decrease equipment quantity

    private void manageQuantity() {

        System.out.println("\n--- Manage Equipment Quantity ---");

        showEquipment(true);

        String id = readRequiredText("Enter Equipment ID: ");

        Equipment item = findEquipment(id);

        if (item == null) {
            System.out.println("Equipment not found.");
            return;
        }

        System.out.println("Equipment: " + item.getName());
        System.out.println("Total quantity: " + item.getTotalQuantity());
        System.out.println("Available quantity: " + item.getAvailableQuantity());

        System.out.println("\n1. Increase Quantity");
        System.out.println("2. Decrease Quantity");

        int choice = readInt("Choose: ");
        int amount = readInt("Enter quantity: ");

        if (amount <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        try {
            if (choice == 1) {

                item.addQuantity(amount);

                System.out.println("Quantity increased successfully!");

            } else if (choice == 2) {

                int newTotal = item.getTotalQuantity() - amount;

                int currentlyUnavailable =
                        item.getTotalQuantity() -
                        item.getAvailableQuantity();

                if (newTotal < 0) {
                    System.out.println("Quantity cannot become negative.");
                    return;
                }

                if (newTotal < currentlyUnavailable) {
                    System.out.println(
                            "Cannot remove this quantity because some units "
                            + "are currently reserved or borrowed."
                    );
                    return;
                }

                item.setTotalQuantity(newTotal);

                System.out.println("Quantity decreased successfully!");

            } else {
                System.out.println("Invalid choice.");
                return;
            }

        } catch (IllegalArgumentException | ArithmeticException ex) {
            System.out.println("Could not update quantity: " + ex.getMessage());
            return;
        }

        store.save();
    }

    // Activate or deactivate equipment

    private void changeEquipmentStatus() {

        System.out.println("\n--- Change Equipment Status ---");

        showEquipment(true);

        String id = readRequiredText("Enter Equipment ID: ");

        Equipment item = findEquipment(id);

        if (item == null) {
            System.out.println("Equipment not found.");
            return;
        }

        System.out.println("Equipment: " + item.getName());
        System.out.println(
                "Current status: " +
                (item.isActive() ? "Active" : "Inactive")
        );

        System.out.println("\n1. Activate");
        System.out.println("2. Deactivate");

        int choice = readInt("Choose: ");

        if (choice == 1) {
            item.setActive(true);
            System.out.println("Equipment activated.");

        } else if (choice == 2) {
            item.setActive(false);
            System.out.println("Equipment deactivated.");

        } else {
            System.out.println("Invalid choice.");
            return;
        }

        store.save();
    }

    // ================= STUDENT REQUESTS =================

    private void requestEquipment(Student student) {

        System.out.println("\n--- Request Equipment ---");

        showEquipment(false);

        String id = readRequiredText("Enter Equipment ID: ");

        Equipment item = findEquipment(id);

        if (item == null || !item.isActive()) {
            System.out.println("Equipment not found or inactive.");
            return;
        }

        if (item.getAvailableQuantity() <= 0) {
            System.out.println("Equipment is currently unavailable.");
            return;
        }

        boolean alreadyPending = false;

        for (LoanRequest request : data.requests) {

            if (request.getStudentId().equals(student.getId()) &&
                    request.getEquipmentId().equals(item.getId()) &&
                    request.getStatus().equals("PENDING")) {

                alreadyPending = true;
                break;
            }
        }

        if (alreadyPending) {
            System.out.println(
                    "You already have a pending request for this equipment."
            );
            return;
        }

        LoanRequest request = new LoanRequest(
                newId("RQ"),
                student.getId(),
                item.getId()
        );

        data.requests.add(request);
        store.save();

        System.out.println("Request submitted successfully!");
        System.out.println("Request ID: " + request.getId());
    }

    // Display student's requests

    private void showMyRequests(Student student) {

        System.out.println("\n--- My Requests ---");

        boolean found = false;

        for (LoanRequest request : data.requests) {

            if (request.getStudentId().equals(student.getId())) {

                System.out.printf(
                        "%-10s | %-22s | %-12s | %s%n",
                        request.getId(),
                        equipmentName(request.getEquipmentId()),
                        request.getRequestDate(),
                        request.getStatus()
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("You have not made any requests.");
        }
    }

    // Display student's lending records

    private void showMyLoans(Student student) {

        System.out.println("\n--- My Borrowed Equipment ---");

        boolean found = false;

        for (LendingRecord loan : data.lendingRecords) {

            if (loan.getStudentId().equals(student.getId())) {

                String status;

                if (loan.isReturned()) {
                    status = "Returned on " + loan.getReturnDate();
                } else if (loan.isOverdue()) {
                    status = "OVERDUE";
                } else {
                    status = "Borrowed";
                }

                System.out.printf(
                        "%s | %s | Issued: %s | Due: %s | %s%n",
                        loan.getId(),
                        equipmentName(loan.getEquipmentId()),
                        loan.getIssueDate(),
                        loan.getDueDate(),
                        status
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No lending records found.");
        }
    }

    // ================= ADMIN REQUEST MANAGEMENT =================

    // Approve or reject student requests

    private void reviewRequests() {

        System.out.println("\n--- Pending Student Requests ---");

        boolean found = false;

        for (LoanRequest request : data.requests) {

            if (request.getStatus().equals("PENDING")) {

                System.out.printf(
                        "%s | Student: %s | Equipment: %s | Date: %s%n",
                        request.getId(),
                        studentName(request.getStudentId()),
                        equipmentName(request.getEquipmentId()),
                        request.getRequestDate()
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No pending requests.");
            return;
        }

        String id = readText(
                "Enter Request ID to process (Enter to cancel): "
        );

        if (id.isEmpty()) {
            return;
        }

        LoanRequest request = findRequest(id);

        if (request == null ||
                !request.getStatus().equals("PENDING")) {

            System.out.println("Pending request not found.");
            return;
        }

        System.out.println("\n1. Approve Request");
        System.out.println("2. Reject Request");

        int choice = readInt("Choose: ");

        if (choice == 1) {

            Equipment item = findEquipment(request.getEquipmentId());

            if (item == null || !item.reserveOne()) {
                System.out.println(
                        "No available stock. Request remains pending."
                );
                return;
            }

            request.setStatus("APPROVED");

            System.out.println(
                    "Request approved! Equipment is reserved."
            );

        } else if (choice == 2) {

            request.setStatus("REJECTED");

            System.out.println("Request rejected.");

        } else {
            System.out.println("Invalid choice.");
            return;
        }

        store.save();
    }

    // ================= ISSUE EQUIPMENT =================

    private void issueApprovedRequest() {

        System.out.println("\n--- Issue Approved Equipment ---");

        boolean found = false;

        for (LoanRequest request : data.requests) {

            if (request.getStatus().equals("APPROVED")) {

                System.out.printf(
                        "%s | Student: %s | Equipment: %s%n",
                        request.getId(),
                        studentName(request.getStudentId()),
                        equipmentName(request.getEquipmentId())
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No approved requests available.");
            return;
        }

        String id = readRequiredText("Enter approved Request ID: ");

        LoanRequest request = findRequest(id);

        if (request == null ||
                !request.getStatus().equals("APPROVED")) {

            System.out.println("Approved request not found.");
            return;
        }

        Equipment item = findEquipment(request.getEquipmentId());

        if (item == null) {
            System.out.println("Equipment record not found.");
            return;
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(7);

        LendingRecord loan = new LendingRecord(
                newId("LN"),
                request.getStudentId(),
                request.getEquipmentId(),
                issueDate,
                dueDate
        );

        data.lendingRecords.add(loan);
        request.setStatus("ISSUED");

        store.save();

        System.out.println("\nEquipment issued successfully!");
        System.out.println("Loan ID: " + loan.getId());
        System.out.println("Issue Date: " + loan.getIssueDate());
        System.out.println("Due Date: " + loan.getDueDate());
    }

    // ================= RETURN EQUIPMENT =================

    private void recordReturn() {

        System.out.println("\n--- Record Equipment Return ---");

        String id = readRequiredText("Enter Loan ID: ");

        LendingRecord loan = findLoan(id);

        if (loan == null || loan.isReturned()) {
            System.out.println("Active loan not found.");
            return;
        }

        Equipment item = findEquipment(loan.getEquipmentId());

        if (item == null) {
            System.out.println("Equipment record not found.");
            return;
        }

        loan.markReturned();
        item.releaseOne();

        store.save();

        System.out.println("Equipment returned successfully!");
        System.out.println("Return Date: " + loan.getReturnDate());
    }

    // ================= OVERDUE RECORDS =================

    private void showOverdueLoans() {

        System.out.println("\n--- Overdue Loans ---");

        boolean found = false;

        for (LendingRecord loan : data.lendingRecords) {

            if (loan.isOverdue()) {

                System.out.printf(
                        "%s | Student: %s | Equipment: %s | Due: %s%n",
                        loan.getId(),
                        studentName(loan.getStudentId()),
                        equipmentName(loan.getEquipmentId()),
                        loan.getDueDate()
                );

                found = true;
            }
        }

        if (!found) {
            System.out.println("No overdue loans.");
        }
    }

    // ================= SEARCH / HELPER METHODS =================

    private User findUser(String username) {

        for (User user : data.users) {

            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }

        return null;
    }

    private Equipment findEquipment(String id) {

        for (Equipment item : data.equipment) {

            if (item.getId().equalsIgnoreCase(id)) {
                return item;
            }
        }

        return null;
    }

    private LoanRequest findRequest(String id) {

        for (LoanRequest request : data.requests) {

            if (request.getId().equalsIgnoreCase(id)) {
                return request;
            }
        }

        return null;
    }

    private LendingRecord findLoan(String id) {

        for (LendingRecord loan : data.lendingRecords) {

            if (loan.getId().equalsIgnoreCase(id)) {
                return loan;
            }
        }

        return null;
    }

    private String equipmentName(String id) {

        Equipment item = findEquipment(id);

        return item == null
                ? "Unknown equipment"
                : item.getName();
    }

    private String studentName(String id) {

        for (User user : data.users) {

            if (user.getId().equals(id)) {
                return user.getName();
            }
        }

        return "Unknown student";
    }

    // Generate unique IDs

    private String newId(String prefix) {

        String id;

        do {
            id = prefix
                    + (System.currentTimeMillis() % 100000000L)
                    + (new Random().nextInt(900) + 100);

        } while (idExists(id));

        return id;
    }

    private boolean idExists(String id) {

        for (User user : data.users) {
            if (user.getId().equalsIgnoreCase(id)) return true;
        }

        for (Equipment item : data.equipment) {
            if (item.getId().equalsIgnoreCase(id)) return true;
        }

        for (LoanRequest request : data.requests) {
            if (request.getId().equalsIgnoreCase(id)) return true;
        }

        for (LendingRecord loan : data.lendingRecords) {
            if (loan.getId().equalsIgnoreCase(id)) return true;
        }

        return false;
    }

    // ================= INPUT METHODS =================

    private String readText(String prompt) {

        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private String readRequiredText(String prompt) {

        while (true) {

            String value = readText(prompt);

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String value = sc.nextLine().trim();

            try {
                return Integer.parseInt(value);

            } catch (NumberFormatException ex) {

                System.out.println(
                        "Please enter a valid whole number."
                );
            }
        }
    }

    // ================= PASSWORD HASHING =================

    private String makeSalt() {

        byte[] bytes = new byte[16];

        new SecureRandom().nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }

    private String hashPassword(String password, String salt) {

        try {

            PBEKeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    Base64.getDecoder().decode(salt),
                    120000,
                    256
            );

            try {
                byte[] hash = SecretKeyFactory
                        .getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec)
                        .getEncoded();

                return Base64.getEncoder()
                        .encodeToString(hash);

            } finally {
                spec.clearPassword();
            }

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Password hashing is unavailable.",
                    ex
            );
        }
    }

    private boolean verifyPassword(
            String password,
            String salt,
            String expected) {

        byte[] actual = Base64.getDecoder().decode(
                hashPassword(password, salt)
        );

        byte[] wanted = Base64.getDecoder().decode(expected);

        return MessageDigest.isEqual(actual, wanted);
    }
}
