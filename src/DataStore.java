
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore {

    private static final Path FILE = Paths.get("data", "equipease.dat");
    private AppData data;

    // Constructor
    public DataStore() {
        data = load();
    }

    // Return application data
    public AppData getData() {
        return data;
    }

    // Load saved data
    private AppData load() {

        if (!Files.exists(FILE)) {
            System.out.println("No previous data found. Starting fresh.");
            return new AppData();
        }

        try (ObjectInputStream input =
                new ObjectInputStream(Files.newInputStream(FILE))) {

            Object saved = input.readObject();

            if (saved instanceof AppData) {
                System.out.println("Previous data loaded successfully.");
                return (AppData) saved;
            }

            System.out.println("Invalid data format. Starting fresh.");

        } catch (IOException | ClassNotFoundException ex) {

            System.out.println("Unable to load saved data.");
            System.out.println("Reason: " + ex.getMessage());
            System.out.println("Starting with empty data.");
        }

        return new AppData();
    }

    // Save application data
    public void save() {

        Path temp = FILE.resolveSibling(FILE.getFileName() + ".tmp");

        try {

            // Create data directory if it does not exist
            Files.createDirectories(FILE.getParent());

            // Write data to temporary file
            try (ObjectOutputStream output =
                    new ObjectOutputStream(Files.newOutputStream(temp))) {

                output.writeObject(data);
                output.flush();
            }

            // Replace original file safely
            try {

                Files.move(
                    temp,
                    FILE,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException ex) {

                Files.move(
                    temp,
                    FILE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            System.out.println("Data saved successfully.");

        } catch (IOException ex) {

            System.out.println("Error saving data: " + ex.getMessage());

            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanupError) {
                System.out.println("Temporary file cleanup failed.");
            }
        }
    }

    // Application data class
    public static class AppData implements Serializable {

        private static final long serialVersionUID = 1L;

        public List<User> users = new ArrayList<>();

        public List<Equipment> equipment = new ArrayList<>();

        public List<LoanRequest> requests = new ArrayList<>();

        public List<LendingRecord> lendingRecords = new ArrayList<>();
    }
}
