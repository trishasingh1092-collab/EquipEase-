
import java.io.Serializable;
import java.time.LocalDate;

public class LoanRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String studentId;
    private final String equipmentId;
    private final LocalDate requestDate;
    private String status;

    public LoanRequest(String id, String studentId, String equipmentId) {
        this.id = validate(id, "Request ID");
        this.studentId = validate(studentId, "Student ID");
        this.equipmentId = validate(equipmentId, "Equipment ID");
        this.requestDate = LocalDate.now();
        this.status = "PENDING";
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

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        String newStatus = status.trim().toUpperCase();

        if (!newStatus.equals("PENDING")
                && !newStatus.equals("APPROVED")
                && !newStatus.equals("REJECTED")
                && !newStatus.equals("ISSUED")) {
            throw new IllegalArgumentException("Invalid request status.");
        }

        this.status = newStatus;
    }
}
