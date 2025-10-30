public class Admin extends User {
    private String name;

    public Admin(String username, String password) {
        super(-1, username, password);
        this.name = "Administrator";
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public void displayDashboard() {
        // AdminDashboard GUI is separate
        System.out.println("Admin dashboard placeholder");
    }
}

