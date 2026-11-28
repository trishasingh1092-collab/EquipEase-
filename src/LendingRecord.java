
import java.io.Serializable;
import java.time.LocalDate;

public class LendingRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String studentId;
    private final String equipmentId;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;

    public LendingRecord(String id, String studentId, String equipmentId,
                         LocalDate issueDate, LocalDate dueDate) {

        this.id = validate(id, "Lending ID");
        this.studentId = validate(studentId, "Student ID");
        this.equipmentId = validate(equipmentId, "Equipment ID");

        if (issueDate == null || dueDate == null) {
            throw new IllegalArgumentException(
                "Issue date and due date cannot be null."
            );
        }

        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException(
                "Due date cannot be before issue date."
            );
        }

        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = null;
    }

    private static String validate(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                fieldName + " cannot be empty."
            );
        }

        return value.trim();
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue() {
        return !isReturned()
                && LocalDate.now().isAfter(dueDate);
    }

    public void markReturned() {
        if (isReturned()) {
            throw new IllegalStateException(
                "This equipment has already been returned."
            );
        }

        returnDate = LocalDate.now();
    }
}
