import javax.swing.*;
import java.awt.*;

public class VoterRegistration extends JFrame {
    private JTextField nameField, usernameField;
    private JPasswordField passwordField;
    private JButton registerButton, cancelButton;

    public VoterRegistration() {
        setTitle("Voter Registration - Virtual Smart Election");
        setSize(360, 260);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel nameLabel = new JLabel("Full Name:");
        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        nameField = new JTextField();
        usernameField = new JTextField();
        passwordField = new JPasswordField();

        registerButton = new JButton("Register");
        cancelButton = new JButton("Cancel");

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(userLabel);
        panel.add(usernameField);
        panel.add(passLabel);
        panel.add(passwordField);
        panel.add(registerButton);
        panel.add(cancelButton);

        add(panel);

        registerButton.addActionListener(e -> handleRegistration());
        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void handleRegistration() {
        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (DatabaseHandler.voterExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already exists. Choose another.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Voter v = new Voter(name, username, password);
        boolean success = DatabaseHandler.addVoter(v);

        if (success) {
            JOptionPane.showMessageDialog(this, "Voter registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to register voter.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
