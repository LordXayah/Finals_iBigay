package com.ibigay.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ibigay.model.DonationDrive;
import com.ibigay.model.DonationRequest;
import com.ibigay.model.Item;
import com.ibigay.model.Notification;
import com.ibigay.model.Organization;
import com.ibigay.model.PickupSchedule;
import com.ibigay.model.Rating;
import com.ibigay.model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class DatabaseStore {

    private static class DatabaseSnapshot {
        String schemaVersion = "1.0";
        List<User> users = new ArrayList<>();
        List<Organization> organizations = new ArrayList<>();
        List<Item> items = new ArrayList<>();
        List<DonationRequest> requests = new ArrayList<>();
        List<PickupSchedule> schedules = new ArrayList<>();
        List<Rating> ratings = new ArrayList<>();
        List<DonationDrive> donationDrives = new ArrayList<>();
        List<Notification> notifications = new ArrayList<>();
    }

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private DatabaseSnapshot data = new DatabaseSnapshot();

    public DatabaseStore(Path filePath) {
        this.filePath = filePath;
    }

    public List<User> getUsers() { return data.users; }
    public List<Organization> getOrganizations() { return data.organizations; }
    public List<Item> getItems() { return data.items; }
    public List<DonationRequest> getRequests() { return data.requests; }
    public List<PickupSchedule> getSchedules() { return data.schedules; }
    public List<Rating> getRatings() { return data.ratings; }
    public List<DonationDrive> getDonationDrives() { return data.donationDrives; }
    public List<Notification> getNotifications() { return data.notifications; }

    public void loadOrInitialize() {
        data = new DatabaseSnapshot();
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            if (!Files.exists(filePath)) {
                save();
                return;
            }
            String raw = Files.readString(filePath, StandardCharsets.UTF_8);
            if (raw.isBlank()) {
                save();
                return;
            }
            DatabaseSnapshot loaded = gson.fromJson(raw, DatabaseSnapshot.class);
            if (loaded != null) {
                data = loaded;
            } else {
                save();
            }
        } catch (Exception ex) {
            System.err.println("Warning: Unable to parse JSON database cleanly (" + ex.getMessage() + "). Reinitializing clean store.");
            data = new DatabaseSnapshot();
            save();
        }
    }

    public void save() {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            String json = gson.toJson(data);
            Path tempFile = filePath.resolveSibling(filePath.getFileName().toString() + ".tmp");
            Files.writeString(tempFile, json, StandardCharsets.UTF_8);
            Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to persist JSON database to " + filePath, e);
        }
    }
}