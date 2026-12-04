package com.cybercrime.ui;

import com.cybercrime.dao.ComplaintDAO;
import com.cybercrime.model.Complaint;
import com.cybercrime.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CitizenDashboard extends JFrame {

    private final User citizen;
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private DefaultTableModel tableModel;
    private JTable table;

    public CitizenDashboard(User citizen) {
        this.citizen = citizen;
        setTitle("Citizen Dashboard - " + citizen.getFullName());
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("  Welcome, " + citizen.getFullName() + " (Citizen)");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(welcome, BorderLayout.WEST);

        JPanel btnPanel = new JPanel();
        JButton fileBtn = new JButton("File New Complaint");
        JButton viewBtn = new JButton("View Details");
        JButton refreshBtn = new JButton("Refresh");
        JButton logoutBtn = new JButton("Logout");
        btnPanel.add(fileBtn);
        btnPanel.add(viewBtn);
        btnPanel.add(refreshBtn);
        btnPanel.add(logoutBtn);
        topPanel.add(btnPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Crime Type", "Title", "Status", "Priority", "Filed Date", "Assigned Investigator"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        fileBtn.addActionListener(e -> {
            FileComplaintDialog dialog = new FileComplaintDialog(this, citizen);
            dialog.setVisible(true);
            loadComplaints();
        });

        viewBtn.addActionListener(e -> openSelectedComplaint());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    openSelectedComplaint();
                }
            }
        });

        refreshBtn.addActionListener(e -> loadComplaints());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        loadComplaints();
    }

    private void openSelectedComplaint() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint first.");
            return;
        }
        int complaintId = (int) tableModel.getValueAt(row, 0);
        new ComplaintDetailsDialog(this, complaintId, citizen, false).setVisible(true);
    }

    private void loadComplaints() {
        tableModel.setRowCount(0);
        try {
            List<Complaint> complaints = complaintDAO.getComplaintsByCitizen(citizen.getUserId());
            for (Complaint c : complaints) {
                tableModel.addRow(new Object[]{
                        c.getComplaintId(),
                        c.getCrimeType(),
                        c.getTitle(),
                        c.getStatus(),
                        c.getPriority(),
                        c.getFiledDate(),
                        c.getAssignedInvestigatorName() == null ? "Not yet assigned" : c.getAssignedInvestigatorName()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
