package com.cybercrime.ui;

import com.cybercrime.dao.UserDAO;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class RegisterDialog extends JDialog {

    private JTextField nameField, emailField, phoneField, addressField;
    private JPasswordField passwordField, confirmField;

    public RegisterDialog(JFrame parent) {
        super(parent, "Citizen Registration", true);
        setSize(420, 420);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        nameField = addField(panel, gbc, row++, "Full Name:");
        emailField = addField(panel, gbc, row++, "Email:");
        phoneField = addField(panel, gbc, row++, "Phone:");
        addressField = addField(panel, gbc, row++, "Address:");

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(16);
        panel.add(passwordField, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        confirmField = new JPasswordField(16);
        panel.add(confirmField, gbc);
        row++;

        JButton submitBtn = new JButton("Register");
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        add(panel);

        submitBtn.addActionListener(e -> doRegister());
    }

    private JTextField addField(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        JTextField field = new JTextField(16);
        panel.add(field, gbc);
        return field;
    }

    private void doRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String pwd = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || pwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, email and password are required.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                    "Invalid email", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pwd.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters.",
                    "Weak password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!pwd.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Password mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            User user = new User(name, email, pwd, phone, address, null, null);
            int newId = dao.registerCitizen(user);
            if (newId == -1) {
                JOptionPane.showMessageDialog(this, "This email is already registered.",
                        "Registration failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
