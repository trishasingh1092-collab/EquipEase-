
import java.io.Serializable;

public class Equipment implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private String category;
    private int totalQuantity;
    private int availableQuantity;
    private boolean active;

    // Constructor
    public Equipment(String id, String name, String category, int quantity) {

        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment ID cannot be empty.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment name cannot be empty.");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.category = category.trim();
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
        this.active = true;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public boolean isActive() {
        return active;
    }

    // Update equipment name
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    // Update category
    public void setCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        this.category = category.trim();
    }

    // Activate or deactivate equipment
    public void setActive(boolean active) {
        this.active = active;
    }

    // Reserve one available item
    public boolean reserveOne() {

        if (!active || availableQuantity <= 0) {
            return false;
        }

        availableQuantity--;
        return true;
    }

    // Release one item when returned
    public void releaseOne() {

        if (availableQuantity < totalQuantity) {
            availableQuantity++;
        }
    }

    // Add new stock
    public void addQuantity(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Quantity to add must be greater than zero."
            );
        }

        totalQuantity = Math.addExact(totalQuantity, amount);
        availableQuantity = Math.addExact(availableQuantity, amount);
    }

    // Remove available stock safely
    public boolean removeQuantity(int amount) {

        if (amount <= 0 || amount > availableQuantity) {
            return false;
        }

        totalQuantity -= amount;
        availableQuantity -= amount;

        if (totalQuantity == 0) {
            active = false;
        }

        return true;
    }

    // Update total stock without affecting borrowed/reserved items
    public boolean setTotalQuantity(int newTotal) {

        int unavailableQuantity = totalQuantity - availableQuantity;

        if (newTotal < unavailableQuantity || newTotal < 0) {
            return false;
        }

        totalQuantity = newTotal;
        availableQuantity = newTotal - unavailableQuantity;

        if (newTotal == 0) {
            active = false;
        }

        return true;
    }

    // Display equipment details
    public void display() {

        System.out.printf(
            "%-8s %-22s %-16s %-8d %-10d %-10s%n",
            id,
            name,
            category,
            totalQuantity,
            availableQuantity,
            active ? "Active" : "Inactive"
        );
    }

    @Override
    public String toString() {

        return "Equipment ID: " + id +
               "\nName: " + name +
               "\nCategory: " + category +
               "\nTotal Quantity: " + totalQuantity +
               "\nAvailable Quantity: " + availableQuantity +
               "\nStatus: " + (active ? "Active" : "Inactive");
    }
}
