import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VoterDashboard extends JFrame {
    private Voter voter;
    private JTable candidateTable;
    private JButton voteButton, logoutButton;

    public VoterDashboard(Voter voter) {
        this.voter = voter;
        setTitle("Voter Dashboard - Virtual Smart Election");
        setSize(540, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Welcome, " + voter.getName(), SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));

        String[] columns = {"ID", "Name", "Party"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Candidate> candidates = DatabaseHandler.getAllCandidates();
        for (Candidate c : candidates) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getParty()});
        }

        candidateTable = new JTable(model);
        candidateTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(candidateTable);

        voteButton = new JButton("Cast Vote");
        logoutButton = new JButton("Logout");

        JPanel btnPanel = new JPanel();
        btnPanel.add(voteButton);
        btnPanel.add(logoutButton);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        voteButton.addActionListener(e -> castVote());
        logoutButton.addActionListener(e -> logout());

        if (voter.isHasVoted()) {
            voteButton.setEnabled(false);
            JOptionPane.showMessageDialog(this, "You have already voted.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }

        setVisible(true);
    }

    private void castVote() {
        int selectedRow = candidateTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a candidate to vote.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int candidateId = (int) candidateTable.getValueAt(selectedRow, 0);
        boolean success = DatabaseHandler.addVote(voter.getId(), candidateId);

        if (success) {
            JOptionPane.showMessageDialog(this, "Your vote has been cast successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            voteButton.setEnabled(false);
            voter.setHasVoted(true);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to cast vote. You may have already voted.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        dispose();
        new LoginWindow();
    }
}

