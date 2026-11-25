package com.ibigay.model;

public class DonationDrive {
    private String driveId;
    private String orgId;
    private String title;
    private String description;
    private String startDate;
    private String endDate;
    private String location;
    private String status;
    private String createdAt;

    public DonationDrive() {
    }

    public DonationDrive(String driveId, String orgId, String title, String description,
                         String startDate, String endDate, String location, String status,
                         String createdAt) {
        this.driveId = driveId;
        this.orgId = orgId;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getDriveId() { return driveId; }
    public void setDriveId(String driveId) { this.driveId = driveId; }

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}