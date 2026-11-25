package com.ibigay.model;

public class Organization {
    private String orgId;
    private String orgName;
    private String orgType;
    private String contactEmail;
    private String contactPhone;
    private String address;
    private boolean verified;
    private String verifiedBy;
    private String createdAt;

    public Organization() {
    }

    public Organization(String orgId, String orgName, String orgType, String contactEmail,
                        String contactPhone, String address, boolean verified, String verifiedBy,
                        String createdAt) {
        this.orgId = orgId;
        this.orgName = orgName;
        this.orgType = orgType;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.verified = verified;
        this.verifiedBy = verifiedBy;
        this.createdAt = createdAt;
    }

    public String getOrgId() { return orgId; }
    public void setOrgId(String orgId) { this.orgId = orgId; }

    public String getOrgName() { return orgName; }
    public void setOrgName(String orgName) { this.orgName = orgName; }

    public String getOrgType() { return orgType; }
    public void setOrgType(String orgType) { this.orgType = orgType; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}