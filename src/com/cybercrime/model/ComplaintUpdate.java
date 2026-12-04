package com.cybercrime.model;

import java.sql.Timestamp;

public class ComplaintUpdate {

    private int updateId;
    private int complaintId;
    private int updatedBy;
    private String updatedByName;   // populated by joined queries
    private String remark;
    private String statusAtUpdate;
    private Timestamp updateDate;

    public ComplaintUpdate() {
    }

    public int getUpdateId() {
        return updateId;
    }

    public void setUpdateId(int updateId) {
        this.updateId = updateId;
    }

    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public int getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(int updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedByName() {
        return updatedByName;
    }

    public void setUpdatedByName(String updatedByName) {
        this.updatedByName = updatedByName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getStatusAtUpdate() {
        return statusAtUpdate;
    }

    public void setStatusAtUpdate(String statusAtUpdate) {
        this.statusAtUpdate = statusAtUpdate;
    }

    public Timestamp getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(Timestamp updateDate) {
        this.updateDate = updateDate;
    }
}
