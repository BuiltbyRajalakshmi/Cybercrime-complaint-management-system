package com.cybercrime.ui;

import com.cybercrime.dao.ComplaintDAO;
import com.cybercrime.model.Complaint;
import com.cybercrime.model.Priority;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class FileComplaintDialog extends JDialog {

    private static final String[] CRIME_TYPES = {
            "Phishing", "Online Financial Fraud", "Identity Theft", "Hacking / Unauthorized Access",
            "Cyberbullying / Harassment", "Ransomware", "Social Media Impersonation",
            "Online Job Fraud", "Data Breach", "Other"
    };

    private final User citizen;
    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    private JComboBox<String> crimeTypeBox;
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField incidentDateField;
    private JTextField locationField;
    private JTextArea evidenceArea;

    public FileComplaintDialog(JFrame parent, User citizen) {
        super(parent, "File New Cyber Crime Complaint", true);
        this.citizen = citizen;
        setSize(520, 560);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Crime Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        crimeTypeBox = new JComboBox<>(CRIME_TYPES);
        panel.add(crimeTypeBox, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        titleField = new JTextField(20);
        panel.add(titleField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(descriptionArea), gbc);
        row++;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Incident Date (yyyy-MM-dd):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        incidentDateField = new JTextField(20);
        panel.add(incidentDateField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        locationField = new JTextField(20);
        panel.add(locationField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel("Evidence (links/file names/notes):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        evidenceArea = new JTextArea(4, 20);
        evidenceArea.setLineWrap(true);
        evidenceArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(evidenceArea), gbc);
        row++;
        gbc.anchor = GridBagConstraints.WEST;

        JButton submitBtn = new JButton("Submit Complaint");
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        add(panel);

        submitBtn.addActionListener(e -> submit());
    }

    private void submit() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = incidentDateField.getText().trim();
        String location = locationField.getText().trim();
        String evidence = evidenceArea.getText().trim();

        if (title.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and description are required.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date incidentDate = null;
        if (!dateText.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                sdf.setLenient(false);
                incidentDate = new Date(sdf.parse(dateText).getTime());
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(this, "Incident date must be in yyyy-MM-dd format.",
                        "Invalid date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Complaint c = new Complaint();
        c.setCitizenId(citizen.getUserId());
        c.setCrimeType((String) crimeTypeBox.getSelectedItem());
        c.setTitle(title);
        c.setDescription(description);
        c.setIncidentDate(incidentDate);
        c.setLocation(location);
        c.setEvidenceDetails(evidence);
        c.setPriority(Priority.MEDIUM);

        try {
            int id = complaintDAO.fileComplaint(c);
            if (id != -1) {
                JOptionPane.showMessageDialog(this,
                        "Complaint filed successfully.\nYour complaint reference number is: " + id,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
