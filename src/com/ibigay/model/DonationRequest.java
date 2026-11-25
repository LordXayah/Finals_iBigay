package com.ibigay.model;

public class DonationRequest {
    private String requestId;
    private String itemId;
    private String requesterId;
    private String reason;
    private RequestStatus status;
    private String decisionNote;
    private String requestedAt;
    private String decidedAt;

    public DonationRequest() {
    }

    public DonationRequest(String requestId, String itemId, String requesterId, String reason,
                           RequestStatus status, String decisionNote, String requestedAt,
                           String decidedAt) {
        this.requestId = requestId;
        this.itemId = itemId;
        this.requesterId = requesterId;
        this.reason = reason;
        this.status = status;
        this.decisionNote = decisionNote;
        this.requestedAt = requestedAt;
        this.decidedAt = decidedAt;
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getRequesterId() { return requesterId; }
    public void setRequesterId(String requesterId) { this.requesterId = requesterId; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public String getDecisionNote() { return decisionNote; }
    public void setDecisionNote(String decisionNote) { this.decisionNote = decisionNote; }

    public String getRequestedAt() { return requestedAt; }
    public void setRequestedAt(String requestedAt) { this.requestedAt = requestedAt; }

    public String getDecidedAt() { return decidedAt; }
    public void setDecidedAt(String decidedAt) { this.decidedAt = decidedAt; }
}