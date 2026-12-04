package com.cybercrime.ui;

import com.cybercrime.dao.ComplaintDAO;
import com.cybercrime.dao.UserDAO;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AssignInvestigatorDialog extends JDialog {

    private final int complaintId;
    private final User admin;
    private JComboBox<User> investigatorBox;

    public AssignInvestigatorDialog(JFrame parent, int complaintId, User admin) {
        super(parent, "Assign Investigator - Complaint #" + complaintId, true);
        this.complaintId = complaintId;
        this.admin = admin;
        setSize(420, 180);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Select Investigator:"), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        investigatorBox = new JComboBox<>();
        panel.add(investigatorBox, gbc);

        JButton assignBtn = new JButton("Assign");
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(assignBtn, gbc);

        add(panel);

        loadInvestigators();
        assignBtn.addActionListener(e -> doAssign());
    }

    private void loadInvestigators() {
        try {
            UserDAO userDAO = new UserDAO();
            List<User> list = userDAO.getAllInvestigators();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No active investigators exist yet. Add one from the Investigators tab first.",
                        "No investigators", JOptionPane.WARNING_MESSAGE);
            }
            for (User u : list) {
                investigatorBox.addItem(u);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doAssign() {
        User selected = (User) investigatorBox.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an investigator.");
            return;
        }
        try {
            ComplaintDAO complaintDAO = new ComplaintDAO();
            complaintDAO.assignInvestigator(complaintId, selected.getUserId(), admin.getUserId());
            JOptionPane.showMessageDialog(this, "Investigator assigned successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
