import java.util.List;

public class MainRunner {
    public static void main(String[] args) {
        System.out.println("Starting application...");
        DatabaseHandler.initializeDatabase();

        // Add default candidates if table is empty
        if (DatabaseHandler.isCandidatesTableEmpty()) {
            System.out.println("Candidates table empty — inserting sample candidates...");
            boolean a1 = DatabaseHandler.addCandidate(new Candidate("Alice", "Party A"));
            boolean a2 = DatabaseHandler.addCandidate(new Candidate("Bob", "Party B"));
            System.out.println("Added Alice: " + a1 + ", Added Bob: " + a2);
        }

        // List candidates
        List<Candidate> candidates = DatabaseHandler.getAllCandidates();
        System.out.println("Candidates:");
        for (Candidate c : candidates) {
            System.out.println("  " + c);
        }

        // Create a test voter if not exists
        String testUsername = "testuser";
        String testPassword = "pass";
        if (!DatabaseHandler.voterExists(testUsername)) {
            Voter v = new Voter("Test Voter", testUsername, testPassword);
            boolean added = DatabaseHandler.addVoter(v);
            if (added) {
                System.out.println("Added test voter: " + testUsername);
            } else {
                System.out.println("Failed to add test voter: " + testUsername);
            }
        }

        // Verify login and cast a vote for the first candidate
        Voter logged = DatabaseHandler.verifyVoterLogin(testUsername, testPassword);
        if (logged != null) {
            System.out.println("Logged in: " + logged);
            if (!DatabaseHandler.hasVoterVoted(logged.getId())) {
                if (!candidates.isEmpty()) {
                    boolean voted = DatabaseHandler.addVote(logged.getId(), candidates.get(0).getId());
                    System.out.println("Casting vote for " + candidates.get(0).getName() + ": " + voted);
                }
            } else {
                System.out.println("Voter has already voted.");
            }
        } else {
            System.out.println("Failed to login test voter.");
        }

        System.out.println("Total votes: " + DatabaseHandler.getTotalVotes());
        for (Candidate c : candidates) {
            System.out.println(c.getName() + " votes: " + DatabaseHandler.getVoteCountForCandidate(c.getId()));
        }

        System.out.println("Done.");
    }
}

