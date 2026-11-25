package com.ibigay.model;

public class PickupSchedule {
    private String scheduleId;
    private String requestId;
    private String proposedDateTime;
    private String location;
    private String method;
    private boolean donorConfirmed;
    private boolean requesterConfirmed;
    private String status;
    private String createdAt;

    public PickupSchedule() {
    }

    public PickupSchedule(String scheduleId, String requestId, String proposedDateTime,
                          String location, String method, boolean donorConfirmed,
                          boolean requesterConfirmed, String status, String createdAt) {
        this.scheduleId = scheduleId;
        this.requestId = requestId;
        this.proposedDateTime = proposedDateTime;
        this.location = location;
        this.method = method;
        this.donorConfirmed = donorConfirmed;
        this.requesterConfirmed = requesterConfirmed;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getScheduleId() { return scheduleId; }
    public void setScheduleId(String scheduleId) { this.scheduleId = scheduleId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getProposedDateTime() { return proposedDateTime; }
    public void setProposedDateTime(String proposedDateTime) { this.proposedDateTime = proposedDateTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public boolean isDonorConfirmed() { return donorConfirmed; }
    public void setDonorConfirmed(boolean donorConfirmed) { this.donorConfirmed = donorConfirmed; }

    public boolean isRequesterConfirmed() { return requesterConfirmed; }
    public void setRequesterConfirmed(boolean requesterConfirmed) { this.requesterConfirmed = requesterConfirmed; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}