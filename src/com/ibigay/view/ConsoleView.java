package com.ibigay.view;

import com.ibigay.controller.AnalyticsController;
import com.ibigay.controller.AuthController;
import com.ibigay.controller.DriveController;
import com.ibigay.controller.ItemController;
import com.ibigay.controller.RequestController;
import com.ibigay.model.DonationDrive;
import com.ibigay.model.DonationRequest;
import com.ibigay.model.ImpactSummary;
import com.ibigay.model.Item;
import com.ibigay.model.Notification;
import com.ibigay.model.PickupSchedule;
import com.ibigay.model.Rating;
import com.ibigay.model.Role;
import com.ibigay.model.User;

import java.util.List;
import java.util.Scanner;

public class ConsoleView {

    private final AuthController authController;
    private final ItemController itemController;
    private final RequestController requestController;
    private final DriveController driveController;
    private final AnalyticsController analyticsController;
    private final Scanner scanner;

    public ConsoleView(AuthController authController, ItemController itemController,
                       RequestController requestController, DriveController driveController,
                       AnalyticsController analyticsController) {
        this.authController = authController;
        this.itemController = itemController;
        this.requestController = requestController;
        this.driveController = driveController;
        this.analyticsController = analyticsController;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            try {
                if (authController.getCurrentUser() == null) {
                    running = showGuestMenu();
                } else {
                    showAuthenticatedMenu(authController.getCurrentUser());
                }
            } catch (Exception ex) {
                System.out.println("[Error] " + ex.getMessage());
            }
        }
        System.out.println("Exiting iBigay. All changes have been saved to JSON storage.");
    }

    private void printBanner() {
        System.out.println("=================================================================");
        System.out.println("  iBigay - Community Donation & Item-Sharing System (MVC / JSON)");
        System.out.println("=================================================================");
    }

    private boolean showGuestMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Log In");
        System.out.println("2. Register Account (Donor / Requester / Organization Partner)");
        System.out.println("3. Browse Available Donations");
        System.out.println("4. View Community Impact Dashboard");
        System.out.println("5. View Active Donation Drives");
        System.out.println("0. Exit");

        int choice = readInt("Select an option: ");
        switch (choice) {
            case 1 -> handleLogin();
            case 2 -> handleRegister();
            case 3 -> handleBrowseItems();
            case 4 -> handleImpactDashboard();
            case 5 -> handleListDrives();
            case 0 -> {
                return false;
            }
            default -> System.out.println("[Notice] Please enter a valid option (0-5).");
        }
        return true;
    }

    private void showAuthenticatedMenu(User user) {
        long unreadCount = analyticsController.getNotificationsForUser(user.getUserId())
                .stream().filter(n -> !n.isRead()).count();

        System.out.println("\n-----------------------------------------------------------------");
        System.out.printf("Logged in: %s (%s) | Verified: %s | Rating: %.2f (%d) | Unread Alerts: %d%n",
                user.getFullName(), user.getRole(), user.isVerified() ? "YES" : "NO",
                user.getAverageRating(), user.getRatingCount(), unreadCount);
        System.out.println("-----------------------------------------------------------------");
        System.out.println("1. Browse & Search Available Items");
        System.out.println("2. Post a Donation Item");
        System.out.println("3. View My Donation Listings");
        System.out.println("4. Request an Available Item");
        System.out.println("5. Manage Incoming Requests (Donor)");
        System.out.println("6. View My Submitted Requests (Requester)");
        System.out.println("7. Propose / Confirm Pickup & Complete Transaction");
        System.out.println("8. Submit Post-Transaction Rating");
        System.out.println("9. View & Create Donation Drives");
        System.out.println("10. View Community Impact Dashboard");
        System.out.println("11. View Notifications");
        if (user.getRole() == Role.ADMIN) {
            System.out.println("12. [Admin] Verify Pending User Accounts");
            System.out.println("13. [Admin] Review Flagged / Pending Listings");
        }
        System.out.println("99. Log Out");

        int choice = readInt("Select an option: ");
        switch (choice) {
            case 1 -> handleBrowseItems();
            case 2 -> handleCreateListing();
            case 3 -> handleMyListings(user);
            case 4 -> handleSubmitRequest();
            case 5 -> handleManageIncomingRequests(user);
            case 6 -> handleMyRequests(user);
            case 7 -> handleScheduleAndComplete();
            case 8 -> handleSubmitRating();
            case 9 -> handleDrivesMenu(user);
            case 10 -> handleImpactDashboard();
            case 11 -> handleNotifications(user);
            case 12 -> {
                if (user.getRole() == Role.ADMIN) {
                    handleVerifyUsers();
                } else {
                    System.out.println("[Notice] Invalid option.");
                }
            }
            case 13 -> {
                if (user.getRole() == Role.ADMIN) {
                    handleModerateListings();
                } else {
                    System.out.println("[Notice] Invalid option.");
                }
            }
            case 99 -> {
                authController.logout();
                System.out.println("Logged out.");
            }
            default -> System.out.println("[Notice] Please select a valid menu option.");
        }
    }

    private void handleLogin() {
        String email = readLine("Email: ");
        String password = readLine("Password: ");
        User loggedIn = authController.login(email, password);
        System.out.println("Welcome back, " + loggedIn.getFullName() + ".");
    }

    private void handleRegister() {
        String fullName = readLine("Full name: ");
        String email = readLine("Email address: ");
        String phone = readLine("Mobile number (e.g., 09171234567): ");
        String password = readLine("Password (min 8 chars, letters + numbers): ");
        String role = readLine("Role (DONOR, REQUESTER, ORG_PARTNER): ");
        String address = readLine("Address / Barangay: ");
        String orgName = "";
        String orgType = "";
        if ("ORG_PARTNER".equalsIgnoreCase(role.trim())) {
            orgName = readLine("Organization name: ");
            orgType = readLine("Organization type (NGO, Barangay, Civic Group): ");
        }
        User created = authController.registerUser(
                fullName, email, phone, password, role, address, orgName, orgType
        );
        System.out.println("Registration successful. User ID: " + created.getUserId()
                + " (Status: Pending Admin Verification).");
    }

    private void handleBrowseItems() {
        String keyword = readLine("Keyword filter (blank for all): ");
        String category = readLine("Category filter (blank for all): ");
        String location = readLine("Location filter (blank for all): ");
        String dateFrom = readLine("Posted on/after YYYY-MM-DD (blank for all): ");

        List<Item> items = itemController.searchAvailableItems(keyword, category, location, dateFrom);
        if (items.isEmpty()) {
            System.out.println("No available items match your criteria.");
            return;
        }
        System.out.printf("%-8s %-24s %-18s %-10s %-10s %-22s%n",
                "ID", "Title", "Category", "Condition", "Est.Value", "Pickup Location");
        System.out.println("----------------------------------------------------------------------------------------------------");
        for (Item i : items) {
            System.out.printf("%-8s %-24s %-18s %-10s %-10.2f %-22s%n",
                    i.getItemId(), truncate(i.getTitle(), 24), truncate(i.getCategory(), 18),
                    i.getCondition(), i.getEstimatedValue(), truncate(i.getPickupLocation(), 22));
        }
    }

    private void handleCreateListing() {
        String category = readLine("Category (e.g., Clothing, Gadgets, Study & Work Supplies): ");
        String driveId = readLine("Donation Drive ID (or NONE): ");
        String title = readLine("Item title: ");
        String description = readLine("Description: ");
        String condition = readLine("Condition (NEW, LIKE_NEW, GOOD, FAIR): ");
        double estValue = readDouble("Estimated item value in PHP (e.g., 500.00): ");
        String location = readLine("Pickup location: ");
        String photoRef = readLine("Photo file/reference path: ");

        Item created = itemController.createListing(
                category, driveId, title, description, condition, estValue, location, photoRef
        );
        System.out.println("Listing recorded with ID " + created.getItemId()
                + " | Status: " + created.getStatus());
        if (created.isFlagged()) {
            System.out.println("Moderation Notice: " + created.getFlagReason());
        }
    }

    private void handleMyListings(User user) {
        List<Item> mine = itemController.getListingsByDonor(user.getUserId());
        if (mine.isEmpty()) {
            System.out.println("You have not posted any donation items yet.");
            return;
        }
        System.out.printf("%-8s %-24s %-15s %-10s%n", "ID", "Title", "Status", "Est.Value");
        System.out.println("---------------------------------------------------------------");
        for (Item i : mine) {
            System.out.printf("%-8s %-24s %-15s %-10.2f%n",
                    i.getItemId(), truncate(i.getTitle(), 24), i.getStatus(), i.getEstimatedValue());
        }
    }

    private void handleSubmitRequest() {
        String itemId = readLine("Item ID to request: ");
        String reason = readLine("Reason for request: ");
        DonationRequest req = requestController.submitRequest(itemId, reason);
        System.out.println("Request submitted. Request ID: " + req.getRequestId() + " | Status: " + req.getStatus());
    }

    private void handleManageIncomingRequests(User donor) {
        List<DonationRequest> incoming = requestController.getIncomingRequestsForDonor(donor.getUserId());
        if (incoming.isEmpty()) {
            System.out.println("No incoming requests found for your listings.");
            return;
        }
        for (DonationRequest r : incoming) {
            System.out.printf("Request %-7s | Item: %-7s | Requester: %-7s | Status: %-10s | Reason: %s%n",
                    r.getRequestId(), r.getItemId(), r.getRequesterId(), r.getStatus(), r.getReason());
        }
        String action = readLine("Process a request? (Y/N): ");
        if ("Y".equalsIgnoreCase(action.trim())) {
            String reqId = readLine("Request ID: ");
            String decision = readLine("Approve or Decline? (A/D): ");
            String note = readLine("Decision note: ");
            DonationRequest updated = requestController.decideRequest(reqId, "A".equalsIgnoreCase(decision.trim()), note);
            System.out.println("Request " + updated.getRequestId() + " is now " + updated.getStatus() + ".");
        }
    }

    private void handleMyRequests(User requester) {
        List<DonationRequest> mine = requestController.getRequestsByRequester(requester.getUserId());
        if (mine.isEmpty()) {
            System.out.println("You have not submitted any item requests.");
            return;
        }
        for (DonationRequest r : mine) {
            System.out.printf("Request %-7s | Item: %-7s | Status: %-10s | Note: %s%n",
                    r.getRequestId(), r.getItemId(), r.getStatus(), r.getDecisionNote());
        }
    }

    private void handleScheduleAndComplete() {
        System.out.println("1. Propose Pickup / Drop-off Schedule");
        System.out.println("2. Confirm Schedule & Mark Transaction Completed");
        int op = readInt("Choose action: ");
        String reqId = readLine("Approved Request ID: ");
        if (op == 1) {
            String dateTime = readLine("Proposed date & time (e.g., 2026-12-01 14:00): ");
            String location = readLine("Handover location: ");
            String method = readLine("Method (PICKUP or DROP_OFF): ");
            PickupSchedule sch = requestController.proposePickupSchedule(reqId, dateTime, location, method);
            System.out.println("Schedule saved (" + sch.getScheduleId() + ") - Status: " + sch.getStatus());
        } else if (op == 2) {
            PickupSchedule sch = requestController.confirmScheduleAndComplete(reqId);
            System.out.println("Confirmation recorded. Schedule Status: " + sch.getStatus());
        } else {
            System.out.println("[Notice] Invalid selection.");
        }
    }

    private void handleSubmitRating() {
        String reqId = readLine("Completed Request ID: ");
        int score = readInt("Rating score (1 to 5): ");
        String comment = readLine("Feedback comment: ");
        Rating rating = requestController.submitRating(reqId, score, comment);
        System.out.println("Rating " + rating.getRatingId() + " recorded (" + rating.getScore() + "/5).");
    }

    private void handleDrivesMenu(User user) {
        handleListDrives();
        if (user.getRole() == Role.ORG_PARTNER || user.getRole() == Role.ADMIN) {
            String create = readLine("Create a new donation drive? (Y/N): ");
            if ("Y".equalsIgnoreCase(create.trim())) {
                String title = readLine("Drive title: ");
                String desc = readLine("Description: ");
                String start = readLine("Start date (YYYY-MM-DD): ");
                String end = readLine("End date (YYYY-MM-DD): ");
                String loc = readLine("Location: ");
                DonationDrive drive = driveController.createDrive(title, desc, start, end, loc);
                System.out.println("Created donation drive " + drive.getDriveId() + ": " + drive.getTitle());
            }
        }
    }

    private void handleListDrives() {
        List<DonationDrive> drives = driveController.getAllDrives();
        if (drives.isEmpty()) {
            System.out.println("No donation drives available.");
            return;
        }
        for (DonationDrive d : drives) {
            System.out.printf("Drive %-7s | %-28s | %s to %s | %s (%s)%n",
                    d.getDriveId(), truncate(d.getTitle(), 28), d.getStartDate(),
                    d.getEndDate(), d.getLocation(), d.getStatus());
        }
    }

    private void handleImpactDashboard() {
        ImpactSummary summary = analyticsController.computeImpactSummary();
        System.out.println("\n--- Community Impact Dashboard ---");
        System.out.println("Completed Donations (Items Reused): " + summary.getTotalCompletedDonations());
        System.out.println("Available Items Ready to Share:     " + summary.getAvailableListingsCount());
        System.out.println("Active Community Donation Drives:  " + summary.getActiveDonationDrivesCount());
        System.out.println("Verified Community Members:        " + summary.getVerifiedUsersCount());
        System.out.printf("Estimated Value Diverted (PHP):    %.2f%n", summary.getTotalEstimatedValueDiverted());
    }

    private void handleNotifications(User user) {
        List<Notification> list = analyticsController.getNotificationsForUser(user.getUserId());
        if (list.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }
        for (Notification n : list) {
            System.out.printf("[%s] (%s) %s%n",
                    n.isRead() ? "READ" : "NEW ", n.getCreatedAt(), n.getMessage());
        }
        analyticsController.markAllAsRead(user.getUserId());
    }

    private void handleVerifyUsers() {
        List<User> pending = authController.getUnverifiedUsers();
        if (pending.isEmpty()) {
            System.out.println("No unverified user accounts.");
            return;
        }
        for (User u : pending) {
            System.out.printf("User %-7s | %-22s | %-12s | %s%n",
                    u.getUserId(), truncate(u.getFullName(), 22), u.getRole(), u.getEmail());
        }
        String targetId = readLine("Enter User ID to verify (or blank to cancel): ");
        if (!targetId.isBlank()) {
            User verified = authController.verifyUser(targetId);
            System.out.println("Verified user " + verified.getUserId() + " (" + verified.getFullName() + ").");
        }
    }

    private void handleModerateListings() {
        List<Item> flagged = itemController.getFlaggedOrPendingItems();
        if (flagged.isEmpty()) {
            System.out.println("No flagged or pending listings.");
            return;
        }
        for (Item i : flagged) {
            System.out.printf("Item %-7s | %-22s | Status: %-14s | Reason: %s%n",
                    i.getItemId(), truncate(i.getTitle(), 22), i.getStatus(), i.getFlagReason());
        }
        String itemId = readLine("Enter Item ID to moderate (or blank to cancel): ");
        if (!itemId.isBlank()) {
            String decision = readLine("Approve and publish (A) or Remove (R)? ");
            String note = readLine("Moderator note: ");
            Item updated = itemController.moderateItem(itemId, "A".equalsIgnoreCase(decision.trim()), note);
            System.out.println("Updated listing " + updated.getItemId() + " -> " + updated.getStatus());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String raw = readLine(prompt).trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("[Notice] Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            String raw = readLine(prompt).trim();
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                System.out.println("[Notice] Please enter a valid numeric amount.");
            }
        }
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        if (text.length() <= max) {
            return text;
        }
        return max > 3 ? text.substring(0, max - 3) + "..." : text.substring(0, max);
    }
}