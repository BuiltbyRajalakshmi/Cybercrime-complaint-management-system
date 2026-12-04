package com.cybercrime.ui;

import com.cybercrime.dao.ComplaintDAO;
import com.cybercrime.dao.UserDAO;
import com.cybercrime.model.Complaint;
import com.cybercrime.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AdminDashboard extends JFrame {

    private final User admin;
    private final ComplaintDAO complaintDAO = new ComplaintDAO();
    private final UserDAO userDAO = new UserDAO();

    private DefaultTableModel complaintTableModel;
    private JTable complaintTable;

    private DefaultTableModel investigatorTableModel;
    private JTable investigatorTable;

    private JLabel statsLabel;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getFullName());
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("All Complaints", buildComplaintsTab());
        tabs.addTab("Investigators", buildInvestigatorsTab());
        tabs.addTab("Dashboard Stats", buildStatsTab());

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcome = new JLabel("  Welcome, " + admin.getFullName() + " (Admin)");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 14));
        topPanel.add(welcome, BorderLayout.WEST);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel logoutPanel = new JPanel();
        logoutPanel.add(logoutBtn);
        topPanel.add(logoutPanel, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        loadComplaints();
        loadInvestigators();
        loadStats();
    }

    // -----------------------------------------------------------------
    // Tab 1: All Complaints
    // -----------------------------------------------------------------
    private JPanel buildComplaintsTab() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Crime Type", "Title", "Citizen", "Status", "Priority", "Investigator", "Filed Date"};
        complaintTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        complaintTable = new JTable(complaintTableModel);
        panel.add(new JScrollPane(complaintTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton viewBtn = new JButton("View / Update Details");
        JButton assignBtn = new JButton("Assign Investigator");
        JButton refreshBtn = new JButton("Refresh");
        btnPanel.add(viewBtn);
        btnPanel.add(assignBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        viewBtn.addActionListener(e -> {
            Integer id = getSelectedComplaintId();
            if (id != null) {
                new ComplaintDetailsDialog(this, id, admin, true).setVisible(true);
                loadComplaints();
                loadStats();
            }
        });

        assignBtn.addActionListener(e -> {
            Integer id = getSelectedComplaintId();
            if (id != null) {
                AssignInvestigatorDialog dialog = new AssignInvestigatorDialog(this, id, admin);
                dialog.setVisible(true);
                loadComplaints();
                loadStats();
            }
        });

        refreshBtn.addActionListener(e -> loadComplaints());

        return panel;
    }

    private Integer getSelectedComplaintId() {
        int row = complaintTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a complaint first.");
            return null;
        }
        return (Integer) complaintTableModel.getValueAt(row, 0);
    }

    private void loadComplaints() {
        complaintTableModel.setRowCount(0);
        try {
            List<Complaint> complaints = complaintDAO.getAllComplaints();
            for (Complaint c : complaints) {
                complaintTableModel.addRow(new Object[]{
                        c.getComplaintId(),
                        c.getCrimeType(),
                        c.getTitle(),
                        c.getCitizenName(),
                        c.getStatus(),
                        c.getPriority(),
                        c.getAssignedInvestigatorName() == null ? "Not yet assigned" : c.getAssignedInvestigatorName(),
                        c.getFiledDate()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------------------------------
    // Tab 2: Investigators
    // -----------------------------------------------------------------
    private JPanel buildInvestigatorsTab() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {"ID", "Name", "Email", "Phone", "Badge Number", "Active"};
        investigatorTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        investigatorTable = new JTable(investigatorTableModel);
        panel.add(new JScrollPane(investigatorTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add Investigator");
        JButton refreshBtn = new JButton("Refresh");
        btnPanel.add(addBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            AddInvestigatorDialog dialog = new AddInvestigatorDialog(this);
            dialog.setVisible(true);
            loadInvestigators();
        });

        refreshBtn.addActionListener(e -> loadInvestigators());

        return panel;
    }

    private void loadInvestigators() {
        investigatorTableModel.setRowCount(0);
        try {
            List<User> investigators = userDAO.getAllInvestigators();
            for (User u : investigators) {
                investigatorTableModel.addRow(new Object[]{
                        u.getUserId(), u.getFullName(), u.getEmail(), u.getPhone(),
                        u.getBadgeNumber(), u.isActive() ? "Yes" : "No"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -----------------------------------------------------------------
    // Tab 3: Dashboard Stats
    // -----------------------------------------------------------------
    private JPanel buildStatsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Monospaced", Font.PLAIN, 14));
        statsLabel.setVerticalAlignment(JLabel.TOP);
        panel.add(statsLabel, BorderLayout.NORTH);

        JButton refreshBtn = new JButton("Refresh Stats");
        refreshBtn.addActionListener(e -> loadStats());
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadStats() {
        try {
            Map<String, Integer> counts = complaintDAO.getStatusCounts();
            StringBuilder sb = new StringBuilder("<html><body style='padding:10px'>");
            sb.append("<h2>Complaint Status Overview</h2><pre>");
            int total = 0;
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                sb.append(String.format("%-22s : %d%n", entry.getKey(), entry.getValue()));
                total += entry.getValue();
            }
            sb.append(String.format("%-22s : %d%n", "TOTAL", total));
            sb.append("</pre></body></html>");
            statsLabel.setText(sb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
