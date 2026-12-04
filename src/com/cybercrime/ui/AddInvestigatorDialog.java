package com.cybercrime.ui;

import com.cybercrime.dao.UserDAO;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class AddInvestigatorDialog extends JDialog {

    private JTextField nameField, emailField, phoneField, badgeField;
    private JPasswordField passwordField;

    public AddInvestigatorDialog(JFrame parent) {
        super(parent, "Add Investigator", true);
        setSize(420, 360);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        nameField = addField(panel, gbc, row++, "Full Name:");
        emailField = addField(panel, gbc, row++, "Email:");
        phoneField = addField(panel, gbc, row++, "Phone:");
        badgeField = addField(panel, gbc, row++, "Badge Number:");

        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Temporary Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(16);
        panel.add(passwordField, gbc);
        row++;

        JButton submitBtn = new JButton("Create Account");
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        add(panel);
        submitBtn.addActionListener(e -> doCreate());
    }

    private JTextField addField(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        JTextField field = new JTextField(16);
        panel.add(field, gbc);
        return field;
    }

    private void doCreate() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String badge = badgeField.getText().trim();
        String pwd = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, email and password are required.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pwd.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.",
                    "Weak password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            User user = new User(name, email, pwd, phone, null, null, badge);
            int newId = dao.addInvestigator(user);
            if (newId == -1) {
                JOptionPane.showMessageDialog(this, "This email is already registered.",
                        "Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this,
                    "Investigator account created.\nShare these credentials with them securely.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
