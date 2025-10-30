import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton, registerButton;
    private JRadioButton voterRadio, adminRadio;

    public LoginWindow() {
        setTitle("Virtual Smart Election - Login Portal");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 1, 6, 6));
        JLabel title = new JLabel("Virtual Smart Election System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        voterRadio = new JRadioButton("Voter", true);
        adminRadio = new JRadioButton("Admin");
        ButtonGroup bg = new ButtonGroup();
        bg.add(voterRadio);
        bg.add(adminRadio);
        JPanel radioPanel = new JPanel();
        radioPanel.add(voterRadio);
        radioPanel.add(adminRadio);

        loginButton = new JButton("Login");
        registerButton = new JButton("Register as Voter");

        panel.add(title);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(radioPanel);

        JPanel btnPanel = new JPanel();
        btnPanel.add(loginButton);
        btnPanel.add(registerButton);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> openRegistration());

        setVisible(true);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (voterRadio.isSelected()) {
            Voter v = DatabaseHandler.verifyVoterLogin(username, password);
            if (v != null) {
                JOptionPane.showMessageDialog(this, "Welcome, " + v.getName() + "!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new VoterDashboard(v);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid voter credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } else if (adminRadio.isSelected()) {
            // admin credentials (hardcoded)
            if (username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Admin login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new AdminDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin credentials.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openRegistration() {
        new VoterRegistration();
    }

    public static void main(String[] args) {
        DatabaseHandler.initializeDatabase();
        SwingUtilities.invokeLater(LoginWindow::new);
    }
}

