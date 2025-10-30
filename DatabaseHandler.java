import java.sql.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    // Use a fixed, absolute DB path so different working directories don't create multiple files.
    // By default store the DB in the user's home directory: C:\Users\<user>\election.db
    private static final String DB_PATH = System.getProperty("user.home") + File.separator + "election.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    // Try to load the SQLite JDBC driver early and provide a clear message if it's missing
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found on classpath.\n"
                    + "Please add the sqlite-jdbc (e.g. org.xerial:sqlite-jdbc) JAR to your classpath.\n"
                    + "Without it the application cannot open the database. Error: " + e.getMessage());
        }
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            String createVoters = "CREATE TABLE IF NOT EXISTS voters ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "username TEXT UNIQUE NOT NULL,"
                    + "password TEXT NOT NULL,"
                    + "hasVoted INTEGER DEFAULT 0"
                    + ");";
            stmt.execute(createVoters);

            String createCandidates = "CREATE TABLE IF NOT EXISTS candidates ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "party TEXT"
                    + ");";
            stmt.execute(createCandidates);

            String createVotes = "CREATE TABLE IF NOT EXISTS votes ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "voter_id INTEGER NOT NULL,"
                    + "candidate_id INTEGER NOT NULL,"
                    + "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY(voter_id) REFERENCES voters(id),"
                    + "FOREIGN KEY(candidate_id) REFERENCES candidates(id)"
                    + ");";
            stmt.execute(createVotes);

            System.out.println("Database initialized (election.db). Tables ready.");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // Voter operations
    public static boolean addVoter(Voter v) {
        String sql = "INSERT INTO voters(name, username, password, hasVoted) VALUES(?,?,?,?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getName());
            ps.setString(2, v.getUsername());
            ps.setString(3, v.getPassword());
            ps.setInt(4, v.isHasVoted() ? 1 : 0);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("addVoter error: " + e.getMessage());
            return false;
        }
    }

    public static boolean voterExists(String username) {
        String sql = "SELECT id FROM voters WHERE username = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("voterExists error: " + e.getMessage());
            return false;
        }
    }

    public static Voter verifyVoterLogin(String username, String password) {
        String sql = "SELECT id, name, username, password, hasVoted FROM voters WHERE username = ? AND password = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Voter v = new Voter(rs.getInt("id"), rs.getString("name"), rs.getString("username"), rs.getString("password"));
                    v.setHasVoted(rs.getInt("hasVoted") == 1);
                    return v;
                }
            }
        } catch (SQLException e) {
            System.err.println("verifyVoterLogin error: " + e.getMessage());
        }
        return null;
    }

    public static boolean markVoterAsVoted(int voterId) {
        String sql = "UPDATE voters SET hasVoted = 1 WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            int updated = ps.executeUpdate();
            return updated > 0;
        } catch (SQLException e) {
            System.err.println("markVoterAsVoted error: " + e.getMessage());
            return false;
        }
    }

    // Candidate operations
    public static boolean addCandidate(Candidate c) {
        String sql = "INSERT INTO candidates(name, party) VALUES(?,?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getParty());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("addCandidate error: " + e.getMessage());
            return false;
        }
    }

    public static List<Candidate> getAllCandidates() {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT id, name, party FROM candidates";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Candidate c = new Candidate(rs.getInt("id"), rs.getString("name"), rs.getString("party"));
                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("getAllCandidates error: " + e.getMessage());
        }
        return list;
    }

    public static boolean isCandidatesTableEmpty() {
        String sql = "SELECT COUNT(*) AS cnt FROM candidates";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() && rs.getInt("cnt") == 0;
        } catch (SQLException e) {
            System.err.println("isCandidatesTableEmpty error: " + e.getMessage());
            return true;
        }
    }

    // Voting operations
    public static boolean addVote(int voterId, int candidateId) {
        // check if voter already voted (extra safety)
        if (hasVoterVoted(voterId)) {
            System.err.println("addVote error: voter " + voterId + " already voted.");
            return false;
        }

        String sql = "INSERT INTO votes(voter_id, candidate_id) VALUES(?,?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setInt(2, candidateId);
            ps.executeUpdate();
            markVoterAsVoted(voterId);
            return true;
        } catch (SQLException e) {
            System.err.println("addVote error: " + e.getMessage());
            return false;
        }
    }

    public static boolean hasVoterVoted(int voterId) {
        String sql = "SELECT hasVoted FROM voters WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("hasVoted") == 1;
                }
            }
        } catch (SQLException e) {
            System.err.println("hasVoterVoted error: " + e.getMessage());
        }
        return false;
    }

    public static int getVoteCountForCandidate(int candidateId) {
        String sql = "SELECT COUNT(*) AS cnt FROM votes WHERE candidate_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("cnt");
            }
        } catch (SQLException e) {
            System.err.println("getVoteCountForCandidate error: " + e.getMessage());
        }
        return 0;
    }

    public static int getTotalVotes() {
        String sql = "SELECT COUNT(*) AS cnt FROM votes";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) {
            System.err.println("getTotalVotes error: " + e.getMessage());
        }
        return 0;
    }
}
