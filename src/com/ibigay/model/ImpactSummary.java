package com.ibigay.model;

public class ImpactSummary {
    private int totalCompletedDonations;
    private int availableListingsCount;
    private int activeDonationDrivesCount;
    private int verifiedUsersCount;
    private double totalEstimatedValueDiverted;

    public ImpactSummary(int totalCompletedDonations, int availableListingsCount,
                         int activeDonationDrivesCount, int verifiedUsersCount,
                         double totalEstimatedValueDiverted) {
        this.totalCompletedDonations = totalCompletedDonations;
        this.availableListingsCount = availableListingsCount;
        this.activeDonationDrivesCount = activeDonationDrivesCount;
        this.verifiedUsersCount = verifiedUsersCount;
        this.totalEstimatedValueDiverted = totalEstimatedValueDiverted;
    }

    public int getTotalCompletedDonations() { return totalCompletedDonations; }
    public int getAvailableListingsCount() { return availableListingsCount; }
    public int getActiveDonationDrivesCount() { return activeDonationDrivesCount; }
    public int getVerifiedUsersCount() { return verifiedUsersCount; }
    public double getTotalEstimatedValueDiverted() { return totalEstimatedValueDiverted; }
}