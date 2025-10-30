import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private JButton viewResultsButton, addCandidateButton, logoutButton;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Virtual Smart Election");
        setSize(520, 380);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Admin Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        viewResultsButton = new JButton("View Results");
        addCandidateButton = new JButton("Add Candidate");
        logoutButton = new JButton("Logout");

        JPanel btnPanel = new JPanel();
        btnPanel.add(viewResultsButton);
        btnPanel.add(addCandidateButton);
        btnPanel.add(logoutButton);

        add(title, BorderLayout.NORTH);
        add(btnPanel, BorderLayout.CENTER);

        viewResultsButton.addActionListener(e -> showResults());
        addCandidateButton.addActionListener(e -> addCandidate());
        logoutButton.addActionListener(e -> logout());

        setVisible(true);
    }

    private void showResults() {
        List<Candidate> candidates = DatabaseHandler.getAllCandidates();
        String[] columns = {"ID", "Name", "Party", "Votes"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Candidate c : candidates) {
            int voteCount = DatabaseHandler.getVoteCountForCandidate(c.getId());
            model.addRow(new Object[]{c.getId(), c.getName(), c.getParty(), voteCount});
        }

        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        JOptionPane.showMessageDialog(this, scrollPane, "Election Results", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addCandidate() {
        JTextField nameField = new JTextField();
        JTextField partyField = new JTextField();
        Object[] fields = {
            "Candidate Name:", nameField,
            "Party:", partyField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Candidate", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String party = partyField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Candidate name cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = DatabaseHandler.addCandidate(new Candidate(name, party));
            if (success) {
                JOptionPane.showMessageDialog(this, "Candidate added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add candidate.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void logout() {
        dispose();
        new LoginWindow();
    }
}
