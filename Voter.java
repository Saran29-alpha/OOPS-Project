public class Voter extends User {
    private String name;
    private boolean hasVoted;

    public Voter(int id, String name, String username, String password) {
        super(id, username, password);
        this.name = name;
        this.hasVoted = false;
    }

    public Voter(String name, String username, String password) {
        super(-1, username, password);
        this.name = name;
        this.hasVoted = false;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isHasVoted() { return hasVoted; }
    public void setHasVoted(boolean hasVoted) { this.hasVoted = hasVoted; }

    @Override
    public void displayDashboard() {
        System.out.println("Voter dashboard placeholder for " + name);
    }
}

