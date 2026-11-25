package com.ibigay.model;

public class Item {
    private String itemId;
    private String donorId;
    private String category;
    private String driveId;
    private String title;
    private String description;
    private ItemCondition condition;
    private double estimatedValue;
    private String pickupLocation;
    private String photoReference;
    private ItemStatus status;
    private boolean flagged;
    private String flagReason;
    private String postedAt;
    private String updatedAt;

    public Item() {
    }

    public Item(String itemId, String donorId, String category, String driveId, String title,
                String description, ItemCondition condition, double estimatedValue,
                String pickupLocation, String photoReference, ItemStatus status, boolean flagged,
                String flagReason, String postedAt, String updatedAt) {
        this.itemId = itemId;
        this.donorId = donorId;
        this.category = category;
        this.driveId = driveId;
        this.title = title;
        this.description = description;
        this.condition = condition;
        this.estimatedValue = estimatedValue;
        this.pickupLocation = pickupLocation;
        this.photoReference = photoReference;
        this.status = status;
        this.flagged = flagged;
        this.flagReason = flagReason;
        this.postedAt = postedAt;
        this.updatedAt = updatedAt;
    }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDriveId() { return driveId; }
    public void setDriveId(String driveId) { this.driveId = driveId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ItemCondition getCondition() { return condition; }
    public void setCondition(ItemCondition condition) { this.condition = condition; }

    public double getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(double estimatedValue) { this.estimatedValue = estimatedValue; }

    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }

    public String getPhotoReference() { return photoReference; }
    public void setPhotoReference(String photoReference) { this.photoReference = photoReference; }

    public ItemStatus getStatus() { return status; }
    public void setStatus(ItemStatus status) { this.status = status; }

    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }

    public String getFlagReason() { return flagReason; }
    public void setFlagReason(String flagReason) { this.flagReason = flagReason; }

    public String getPostedAt() { return postedAt; }
    public void setPostedAt(String postedAt) { this.postedAt = postedAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}