package com.ibigay.controller;

import com.ibigay.model.DonationDrive;
import com.ibigay.model.ImpactSummary;
import com.ibigay.model.Item;
import com.ibigay.model.ItemStatus;
import com.ibigay.model.Notification;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AnalyticsController {

    private final DatabaseStore store;

    public AnalyticsController(DatabaseStore store) {
        this.store = store;
    }

    public ImpactSummary computeImpactSummary() {
        int completedCount = 0;
        int availableCount = 0;
        double valueDiverted = 0.0;

        for (Item item : store.getItems()) {
            if (item.getStatus() == ItemStatus.COMPLETED) {
                completedCount++;
                valueDiverted += item.getEstimatedValue();
            } else if (item.getStatus() == ItemStatus.AVAILABLE) {
                availableCount++;
            }
        }

        int activeDrives = 0;
        for (DonationDrive drive : store.getDonationDrives()) {
            if ("ACTIVE".equalsIgnoreCase(drive.getStatus())) {
                activeDrives++;
            }
        }

        int verifiedUsers = 0;
        for (User u : store.getUsers()) {
            if (u.isVerified()) {
                verifiedUsers++;
            }
        }

        double roundedValue = Math.round(valueDiverted * 100.0) / 100.0;
        return new ImpactSummary(completedCount, availableCount, activeDrives, verifiedUsers, roundedValue);
    }

    public void createNotification(String recipientId, String message) {
        Notification n = new Notification(
                "NOTIF-" + (store.getNotifications().size() + 1),
                recipientId,
                message,
                false,
                LocalDateTime.now().toString()
        );
        store.getNotifications().add(n);
        store.save();
    }

    public List<Notification> getNotificationsForUser(String userId) {
        List<Notification> list = new ArrayList<>();
        for (Notification n : store.getNotifications()) {
            if (n.getRecipientId().equalsIgnoreCase(userId)) {
                list.add(n);
            }
        }
        return list;
    }

    public void markAllAsRead(String userId) {
        boolean changed = false;
        for (Notification n : store.getNotifications()) {
            if (n.getRecipientId().equalsIgnoreCase(userId) && !n.isRead()) {
                n.setRead(true);
                changed = true;
            }
        }
        if (changed) {
            store.save();
        }
    }
}