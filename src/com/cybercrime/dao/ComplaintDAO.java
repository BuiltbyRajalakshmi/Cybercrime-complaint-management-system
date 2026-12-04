package com.cybercrime.dao;

import com.cybercrime.model.Complaint;
import com.cybercrime.model.ComplaintStatus;
import com.cybercrime.model.ComplaintUpdate;
import com.cybercrime.model.Priority;
import com.cybercrime.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ComplaintDAO {

    /** Citizen files a new complaint. Returns the new complaint_id. */
    public int fileComplaint(Complaint c) throws SQLException {
        String sql = "INSERT INTO complaints "
                + "(citizen_id, crime_type, title, description, incident_date, location, evidence_details, status, priority) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING', ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getCitizenId());
            ps.setString(2, c.getCrimeType());
            ps.setString(3, c.getTitle());
            ps.setString(4, c.getDescription());
            ps.setDate(5, c.getIncidentDate());
            ps.setString(6, c.getLocation());
            ps.setString(7, c.getEvidenceDetails());
            ps.setString(8, c.getPriority() == null ? "MEDIUM" : c.getPriority().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int newId = rs.getInt(1);
                    // First row in the audit trail
                    logUpdate(newId, c.getCitizenId(), "Complaint filed by citizen.", "PENDING");
                    return newId;
                }
            }
        }
        return -1;
    }

    public List<Complaint> getComplaintsByCitizen(int citizenId) throws SQLException {
        String sql = baseSelect() + " WHERE c.citizen_id = ? ORDER BY c.filed_date DESC";
        return queryList(sql, citizenId);
    }

    public List<Complaint> getComplaintsByInvestigator(int investigatorId) throws SQLException {
        String sql = baseSelect() + " WHERE c.assigned_investigator_id = ? ORDER BY c.filed_date DESC";
        return queryList(sql, investigatorId);
    }

    public List<Complaint> getAllComplaints() throws SQLException {
        String sql = baseSelect() + " ORDER BY c.filed_date DESC";
        return queryList(sql, null);
    }

    public List<Complaint> getComplaintsByStatus(ComplaintStatus status) throws SQLException {
        String sql = baseSelect() + " WHERE c.status = ? ORDER BY c.filed_date DESC";
        Connection conn = DBConnection.getConnection();
        List<Complaint> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Complaint getComplaintById(int complaintId) throws SQLException {
        String sql = baseSelect() + " WHERE c.complaint_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /** Admin assigns (or re-assigns) an investigator to a complaint. */
    public void assignInvestigator(int complaintId, int investigatorId, int adminUserId) throws SQLException {
        String sql = "UPDATE complaints SET assigned_investigator_id = ?, status = 'ASSIGNED', assigned_date = ? "
                + "WHERE complaint_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, investigatorId);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setInt(3, complaintId);
            ps.executeUpdate();
        }
        logUpdate(complaintId, adminUserId, "Complaint assigned to investigator.", "ASSIGNED");
    }

    /** Investigator (or admin) changes the status and records a mandatory remark in the audit trail. */
    public void updateStatus(int complaintId, ComplaintStatus newStatus, int actorUserId, String remark)
            throws SQLException {
        StringBuilder sql = new StringBuilder("UPDATE complaints SET status = ?");
        boolean closing = newStatus == ComplaintStatus.RESOLVED
                || newStatus == ComplaintStatus.CLOSED
                || newStatus == ComplaintStatus.REJECTED;
        if (closing) {
            sql.append(", closed_date = ?");
        }
        sql.append(" WHERE complaint_id = ?");

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, newStatus.name());
            if (closing) {
                ps.setTimestamp(idx++, new Timestamp(System.currentTimeMillis()));
            }
            ps.setInt(idx, complaintId);
            ps.executeUpdate();
        }
        logUpdate(complaintId, actorUserId, remark, newStatus.name());
    }

    public void updatePriority(int complaintId, Priority priority) throws SQLException {
        String sql = "UPDATE complaints SET priority = ? WHERE complaint_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, priority.name());
            ps.setInt(2, complaintId);
            ps.executeUpdate();
        }
    }

    public List<ComplaintUpdate> getUpdatesForComplaint(int complaintId) throws SQLException {
        List<ComplaintUpdate> list = new ArrayList<>();
        String sql = "SELECT cu.*, u.full_name AS updated_by_name FROM complaint_updates cu "
                + "JOIN users u ON cu.updated_by = u.user_id "
                + "WHERE cu.complaint_id = ? ORDER BY cu.update_date ASC";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ComplaintUpdate cu = new ComplaintUpdate();
                    cu.setUpdateId(rs.getInt("update_id"));
                    cu.setComplaintId(rs.getInt("complaint_id"));
                    cu.setUpdatedBy(rs.getInt("updated_by"));
                    cu.setUpdatedByName(rs.getString("updated_by_name"));
                    cu.setRemark(rs.getString("remark"));
                    cu.setStatusAtUpdate(rs.getString("status_at_update"));
                    cu.setUpdateDate(rs.getTimestamp("update_date"));
                    list.add(cu);
                }
            }
        }
        return list;
    }

    /** Counts of complaints grouped by status, used for the Admin dashboard. */
    public Map<String, Integer> getStatusCounts() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ComplaintStatus s : ComplaintStatus.values()) {
            counts.put(s.name(), 0);
        }
        String sql = "SELECT status, COUNT(*) AS cnt FROM complaints GROUP BY status";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("status"), rs.getInt("cnt"));
            }
        }
        return counts;
    }

    // -------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------

    private void logUpdate(int complaintId, int actorUserId, String remark, String statusAtUpdate) throws SQLException {
        String sql = "INSERT INTO complaint_updates (complaint_id, updated_by, remark, status_at_update) "
                + "VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, complaintId);
            ps.setInt(2, actorUserId);
            ps.setString(3, remark);
            ps.setString(4, statusAtUpdate);
            ps.executeUpdate();
        }
    }

    private String baseSelect() {
        return "SELECT c.*, cit.full_name AS citizen_name, inv.full_name AS investigator_name "
                + "FROM complaints c "
                + "JOIN users cit ON c.citizen_id = cit.user_id "
                + "LEFT JOIN users inv ON c.assigned_investigator_id = inv.user_id";
    }

    private List<Complaint> queryList(String sql, Integer param) throws SQLException {
        List<Complaint> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Complaint mapRow(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintId(rs.getInt("complaint_id"));
        c.setCitizenId(rs.getInt("citizen_id"));
        c.setCitizenName(rs.getString("citizen_name"));
        c.setCrimeType(rs.getString("crime_type"));
        c.setTitle(rs.getString("title"));
        c.setDescription(rs.getString("description"));
        c.setIncidentDate(rs.getDate("incident_date"));
        c.setFiledDate(rs.getTimestamp("filed_date"));
        c.setLocation(rs.getString("location"));
        c.setEvidenceDetails(rs.getString("evidence_details"));
        c.setStatus(ComplaintStatus.valueOf(rs.getString("status")));
        c.setPriority(Priority.valueOf(rs.getString("priority")));
        int investigatorId = rs.getInt("assigned_investigator_id");
        c.setAssignedInvestigatorId(rs.wasNull() ? null : investigatorId);
        c.setAssignedInvestigatorName(rs.getString("investigator_name"));
        c.setAssignedDate(rs.getTimestamp("assigned_date"));
        c.setClosedDate(rs.getTimestamp("closed_date"));
        return c;
    }
}
