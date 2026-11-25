package com.ibigay;

import com.ibigay.controller.AnalyticsController;
import com.ibigay.controller.AuthController;
import com.ibigay.controller.DriveController;
import com.ibigay.controller.ItemController;
import com.ibigay.controller.RequestController;
import com.ibigay.model.DonationDrive;
import com.ibigay.model.Item;
import com.ibigay.model.ItemCondition;
import com.ibigay.model.ItemStatus;
import com.ibigay.model.Organization;
import com.ibigay.model.Role;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;
import com.ibigay.validation.InputValidator;
import com.ibigay.view.ConsoleView;
import com.ibigay.view.SwingView;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

public class Main {

    private static final Path DB_PATH = Paths.get("data", "ibigay_db.json");


    public static void main(String[] args) {
        DatabaseStore store = new DatabaseStore(DB_PATH);
        store.loadOrInitialize();
        seedInitialDataIfEmpty(store);

        InputValidator validator = new InputValidator();
        AnalyticsController analyticsController = new AnalyticsController(store);
        AuthController authController = new AuthController(store, validator, analyticsController);
        ItemController itemController = new ItemController(store, validator, authController, analyticsController);
        RequestController requestController = new RequestController(
                store, validator, authController, itemController, analyticsController
        );
        DriveController driveController = new DriveController(store, validator, authController, analyticsController);

        if (hasConsoleFlag(args)) {
            ConsoleView consoleView = new ConsoleView(
                    authController,
                    itemController,
                    requestController,
                    driveController,
                    analyticsController
            );
            consoleView.start();
        } else {
            SwingView swingView = new SwingView(
                    authController,
                    itemController,
                    requestController,
                    driveController,
                    analyticsController
            );
            swingView.start();
        }
    }

    private static boolean hasConsoleFlag(String[] args) {
        if (args == null) {
            return false;
        }
        for (String arg : args) {
            if ("--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private static void seedInitialDataIfEmpty(DatabaseStore store) {
        if (!store.getUsers().isEmpty()) {
            return;
        }

        String now = LocalDateTime.now().toString();

        Organization org = new Organization(
                "ORG-1",
                "Baguio Community Care Network",
                "NGO",
                "care@baguiocare.org",
                "09175550101",
                "Session Road, Baguio City",
                true,
                "USR-1",
                now
        );
        store.getOrganizations().add(org);

        User admin = buildUser(
                "USR-1",
                "System Administrator",
                "admin@ibigay.ph",
                "09175550100",
                AuthController.hashPassword("Admin@123"),
                Role.ADMIN,
                null,
                true,
                "SYSTEM",
                "Baguio City",
                5.0,
                0,
                now
        );

        User donor = buildUser(
                "USR-2",
                "Clarissa Mendoza",
                "clarissa.mendoza@example.ph",
                "09175550102",
                AuthController.hashPassword("Donor@123"),
                Role.DONOR,
                null,
                true,
                "USR-1",
                "Bakakeng Norte, Baguio City",
                4.8,
                5,
                now
        );

        User requester = buildUser(
                "USR-3",
                "Marco Villanueva",
                "marco.villanueva@example.ph",
                "09175550103",
                AuthController.hashPassword("Requester@123"),
                Role.REQUESTER,
                null,
                true,
                "USR-1",
                "Aurora Hill, Baguio City",
                4.9,
                4,
                now
        );

        User orgPartner = buildUser(
                "USR-4",
                "Elena Ramos",
                "elena.ramos@baguiocare.org",
                "09175550104",
                AuthController.hashPassword("Partner@123"),
                Role.ORG_PARTNER,
                "ORG-1",
                true,
                "USR-1",
                "Session Road, Baguio City",
                5.0,
                2,
                now
        );

        store.getUsers().add(admin);
        store.getUsers().add(donor);
        store.getUsers().add(requester);
        store.getUsers().add(orgPartner);

        DonationDrive drive = new DonationDrive(
                "DRV-1",
                "ORG-1",
                "Back-to-School Study Kit Drive",
                "Collecting gently used desks, lamps, backpacks, and reference books for local students.",
                "2026-11-01",
                "2026-12-15",
                "Barangay Hall, Session Road, Baguio City",
                "ACTIVE",
                now
        );
        store.getDonationDrives().add(drive);

        Item sampleItem = new Item(
                "ITM-1",
                "USR-2",
                "Study & Work Supplies",
                "DRV-1",
                "Adjustable Desk Lamp",
                "Warm LED study lamp in good working condition with original adapter.",
                ItemCondition.GOOD,
                850.00,
                "Bakakeng Norte, Baguio City",
                "photos/desk-lamp-01.jpg",
                ItemStatus.AVAILABLE,
                false,
                "",
                now,
                now
        );
        store.getItems().add(sampleItem);

        store.save();
    }

    private static User buildUser(String userId, String fullName, String email, String phone,
                                  String passwordHash, Role role, String orgId, boolean verified,
                                  String verifiedBy, String address, double averageRating,
                                  int ratingCount, String timestamp) {
        User user = new User();
        user.setUserId(userId);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        user.setOrgId(orgId);
        user.setVerified(verified);
        user.setVerifiedBy(verifiedBy);
        user.setAddress(address);
        user.setAverageRating(averageRating);
        user.setRatingCount(ratingCount);
        user.setCreatedAt(timestamp);
        user.setUpdatedAt(timestamp);
        return user;
    }
}