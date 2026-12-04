package com.cybercrime.ui;

import com.cybercrime.dao.ComplaintDAO;
import com.cybercrime.model.Complaint;
import com.cybercrime.model.ComplaintStatus;
import com.cybercrime.model.ComplaintUpdate;
import com.cybercrime.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ComplaintDetailsDialog extends JDialog {

    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final int complaintId;
    private final User actingUser;
    private final boolean canUpdate; // true for Admin / Investigator

    private JTextArea historyArea;
    private JComboBox<ComplaintStatus> statusBox;
    private JTextArea remarkArea;

    public ComplaintDetailsDialog(JFrame parent, int complaintId, User actingUser, boolean canUpdate) {
        super(parent, "Complaint Details #" + complaintId, true);
        this.complaintId = complaintId;
        this.actingUser = actingUser;
        this.canUpdate = canUpdate;
        setSize(560, 600);
        setLocationRelativeTo(parent);
        buildUI();
        loadData();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setName("infoArea");
        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setBorder(BorderFactory.createTitledBorder("Complaint Information"));
        infoScroll.setPreferredSize(new Dimension(540, 220));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Investigation History"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, infoScroll, historyScroll);
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);

        // store reference so loadData can fill it in
        this.infoAreaRef = infoArea;

        if (canUpdate) {
            JPanel updatePanel = new JPanel(new GridBagLayout());
            updatePanel.setBorder(BorderFactory.createTitledBorder("Add Investigation Update"));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 4, 4, 4);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0; gbc.gridy = 0;
            updatePanel.add(new JLabel("New Status:"), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            statusBox = new JComboBox<>(ComplaintStatus.values());
            updatePanel.add(statusBox, gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
            updatePanel.add(new JLabel("Remark:"), gbc);
            gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
            remarkArea = new JTextArea(3, 20);
            remarkArea.setLineWrap(true);
            updatePanel.add(new JScrollPane(remarkArea), gbc);

            JButton saveBtn = new JButton("Save Update");
            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
            updatePanel.add(saveBtn, gbc);

            add(updatePanel, BorderLayout.SOUTH);

            saveBtn.addActionListener(e -> saveUpdate());
        }
    }

    private JTextArea infoAreaRef;

    private void loadData() {
        try {
            Complaint c = complaintDAO.getComplaintById(complaintId);
            if (c == null) {
                infoAreaRef.setText("Complaint not found.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("Complaint ID      : ").append(c.getComplaintId()).append("\n");
            sb.append("Filed By          : ").append(c.getCitizenName()).append("\n");
            sb.append("Crime Type        : ").append(c.getCrimeType()).append("\n");
            sb.append("Title             : ").append(c.getTitle()).append("\n");
            sb.append("Description       : ").append(c.getDescription()).append("\n");
            sb.append("Incident Date     : ").append(c.getIncidentDate()).append("\n");
            sb.append("Filed Date        : ").append(c.getFiledDate()).append("\n");
            sb.append("Location          : ").append(c.getLocation()).append("\n");
            sb.append("Evidence Details  : ").append(c.getEvidenceDetails()).append("\n");
            sb.append("Status            : ").append(c.getStatus()).append("\n");
            sb.append("Priority          : ").append(c.getPriority()).append("\n");
            sb.append("Assigned To       : ").append(
                    c.getAssignedInvestigatorName() == null ? "Not yet assigned" : c.getAssignedInvestigatorName())
                    .append("\n");
            infoAreaRef.setText(sb.toString());

            List<ComplaintUpdate> updates = complaintDAO.getUpdatesForComplaint(complaintId);
            StringBuilder hb = new StringBuilder();
            for (ComplaintUpdate u : updates) {
                hb.append("[").append(u.getUpdateDate()).append("] ")
                  .append(u.getUpdatedByName()).append(" -> ")
                  .append(u.getStatusAtUpdate()).append("\n")
                  .append("    ").append(u.getRemark()).append("\n\n");
            }
            historyArea.setText(hb.toString());

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveUpdate() {
        String remark = remarkArea.getText().trim();
        ComplaintStatus newStatus = (ComplaintStatus) statusBox.getSelectedItem();

        if (remark.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a remark describing this update.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            complaintDAO.updateStatus(complaintId, newStatus, actingUser.getUserId(), remark);
            JOptionPane.showMessageDialog(this, "Update saved.", "Success", JOptionPane.INFORMATION_MESSAGE);
            remarkArea.setText("");
            loadData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
