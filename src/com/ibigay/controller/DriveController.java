package com.ibigay.controller;

import com.ibigay.model.DonationDrive;
import com.ibigay.model.Role;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;
import com.ibigay.validation.InputValidator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DriveController {

    private final DatabaseStore store;
    private final InputValidator validator;
    private final AuthController authController;
    private final AnalyticsController analyticsController;

    public DriveController(DatabaseStore store, InputValidator validator,
                           AuthController authController, AnalyticsController analyticsController) {
        this.store = store;
        this.validator = validator;
        this.authController = authController;
        this.analyticsController = analyticsController;
    }

    public DonationDrive createDrive(String titleInput, String descriptionInput,
                                     String startDateInput, String endDateInput,
                                     String locationInput) {
        authController.requireVerified();
        User actor = authController.getCurrentUser();
        if (actor.getRole() != Role.ORG_PARTNER && actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Only Organization Partners or Administrators can create donation drives.");
        }
        if (actor.getOrgId() == null || actor.getOrgId().isBlank()) {
            throw new IllegalStateException("No organization profile is linked to this account.");
        }

        String title = validator.requireNonBlank(titleInput, "Drive title", 3, 150);
        String description = validator.requireNonBlank(descriptionInput, "Drive description", 5, 1000);
        String startDate = validator.validateIsoDate(startDateInput, "Start date");
        String endDate = validator.validateIsoDate(endDateInput, "End date");
        if (endDate.compareTo(startDate) < 0) {
            throw new IllegalArgumentException("End date cannot be earlier than start date.");
        }
        String location = validator.requireNonBlank(locationInput, "Drop-off/drive location", 3, 200);

        String driveId = "DRV-" + (store.getDonationDrives().size() + 1);
        DonationDrive drive = new DonationDrive(
                driveId,
                actor.getOrgId(),
                title,
                description,
                startDate,
                endDate,
                location,
                "ACTIVE",
                LocalDateTime.now().toString()
        );
        store.getDonationDrives().add(drive);
        store.save();

        for (User u : store.getUsers()) {
            if (u.getRole() == Role.DONOR || u.getRole() == Role.REQUESTER) {
                analyticsController.createNotification(
                        u.getUserId(),
                        "New community donation drive launched: " + title + " (" + location + ")."
                );
            }
        }
        return drive;
    }

    public List<DonationDrive> getAllDrives() {
        return new ArrayList<>(store.getDonationDrives());
    }
}