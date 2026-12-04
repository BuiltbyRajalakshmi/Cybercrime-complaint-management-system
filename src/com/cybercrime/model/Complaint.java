package com.cybercrime.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Complaint {

    private int complaintId;
    private int citizenId;
    private String citizenName;        // populated by joined queries, not a DB column
    private String crimeType;
    private String title;
    private String description;
    private Date incidentDate;
    private Timestamp filedDate;
    private String location;
    private String evidenceDetails;
    private ComplaintStatus status;
    private Priority priority;
    private Integer assignedInvestigatorId;   // nullable
    private String assignedInvestigatorName;  // populated by joined queries
    private Timestamp assignedDate;
    private Timestamp closedDate;

    public Complaint() {
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public int getCitizenId() {
        return citizenId;
    }

    public void setCitizenId(int citizenId) {
        this.citizenId = citizenId;
    }

    public String getCitizenName() {
        return citizenName;
    }

    public void setCitizenName(String citizenName) {
        this.citizenName = citizenName;
    }

    public String getCrimeType() {
        return crimeType;
    }

    public void setCrimeType(String crimeType) {
        this.crimeType = crimeType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(Date incidentDate) {
        this.incidentDate = incidentDate;
    }

    public Timestamp getFiledDate() {
        return filedDate;
    }

    public void setFiledDate(Timestamp filedDate) {
        this.filedDate = filedDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEvidenceDetails() {
        return evidenceDetails;
    }

    public void setEvidenceDetails(String evidenceDetails) {
        this.evidenceDetails = evidenceDetails;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Integer getAssignedInvestigatorId() {
        return assignedInvestigatorId;
    }

    public void setAssignedInvestigatorId(Integer assignedInvestigatorId) {
        this.assignedInvestigatorId = assignedInvestigatorId;
    }

    public String getAssignedInvestigatorName() {
        return assignedInvestigatorName;
    }

    public void setAssignedInvestigatorName(String assignedInvestigatorName) {
        this.assignedInvestigatorName = assignedInvestigatorName;
    }

    public Timestamp getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(Timestamp assignedDate) {
        this.assignedDate = assignedDate;
    }

    public Timestamp getClosedDate() {
        return closedDate;
    }

    public void setClosedDate(Timestamp closedDate) {
        this.closedDate = closedDate;
    }
}
