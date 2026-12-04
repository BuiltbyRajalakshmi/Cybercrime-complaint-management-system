package com.cybercrime.ui;

import com.cybercrime.dao.UserDAO;
import com.cybercrime.model.Role;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Cyber Crime Complaint Management System - Login");
        setSize(420, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Cyber Crime Complaint Portal", JLabel.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(18);
        panel.add(emailField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(18);
        panel.add(passwordField, gbc);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("New Citizen? Register");

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginBtn, gbc);

        gbc.gridy = 4;
        panel.add(registerBtn, gbc);

        JLabel note = new JLabel(
                "<html><center><small>Citizens can self-register. Admin / Investigator<br>"
                        + "accounts are created by the system administrator.</small></center></html>",
                JLabel.CENTER);
        gbc.gridy = 5;
        panel.add(note, gbc);

        add(panel);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        passwordField.addActionListener(e -> doLogin());
    }

    private void doLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UserDAO dao = new UserDAO();
            User user = dao.authenticate(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid email/password, or account is inactive.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (user.getRole() == Role.CITIZEN) {
                new CitizenDashboard(user).setVisible(true);
            } else if (user.getRole() == Role.ADMIN) {
                new AdminDashboard(user).setVisible(true);
            } else if (user.getRole() == Role.INVESTIGATOR) {
                new InvestigatorDashboard(user).setVisible(true);
            }
            this.dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
