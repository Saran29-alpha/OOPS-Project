public class DatabaseInitRunner {
    public static void main(String[] args) {
        System.out.println("Initializing database and loading sample data...");
        DatabaseHandler.initializeDatabase();

        if (DatabaseHandler.isCandidatesTableEmpty()) {
            System.out.println("Adding sample candidates...");
            DatabaseHandler.addCandidate(new Candidate("Alice Johnson", "Green Party"));
            DatabaseHandler.addCandidate(new Candidate("Bob Smith", "Liberal Front"));
            DatabaseHandler.addCandidate(new Candidate("Carla Mendes", "Unity League"));
            System.out.println("3 sample candidates added successfully.");
        } else {
            System.out.println("Candidates already exist; skipping sample data load.");
        }

        System.out.println("Setup complete. You can now run LoginWindow.");
    }
}
