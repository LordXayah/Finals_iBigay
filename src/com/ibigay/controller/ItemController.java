package com.ibigay.controller;

import com.ibigay.model.DonationDrive;
import com.ibigay.model.Item;
import com.ibigay.model.ItemCondition;
import com.ibigay.model.ItemStatus;
import com.ibigay.model.Role;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;
import com.ibigay.validation.InputValidator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ItemController {

    private final DatabaseStore store;
    private final InputValidator validator;
    private final AuthController authController;
    private final AnalyticsController analyticsController;

    public ItemController(DatabaseStore store, InputValidator validator,
                          AuthController authController, AnalyticsController analyticsController) {
        this.store = store;
        this.validator = validator;
        this.authController = authController;
        this.analyticsController = analyticsController;
    }

    public Item createListing(String categoryInput, String driveIdInput, String titleInput,
                              String descriptionInput, String conditionInput, double estimatedValueInput,
                              String pickupLocationInput, String photoRefInput) {
        authController.requireVerified();
        User actor = authController.getCurrentUser();
        if (actor.getRole() != Role.DONOR && actor.getRole() != Role.ORG_PARTNER && actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Only verified Donors or Organization Partners can post donation items.");
        }

        String category = validator.requireNonBlank(categoryInput, "Category", 2, 80);
        String title = validator.requireNonBlank(titleInput, "Item title", 3, 150);
        String description = validator.requireNonBlank(descriptionInput, "Description", 5, 1000);
        ItemCondition condition = validator.validateCondition(conditionInput);
        double estimatedValue = validator.validateEstimatedValue(estimatedValueInput);
        String pickupLocation = validator.requireNonBlank(pickupLocationInput, "Pickup location", 3, 200);
        String photoRef = validator.requireNonBlank(photoRefInput, "Photo reference", 3, 255);

        String driveId = null;
        if (driveIdInput != null && !driveIdInput.isBlank() && !driveIdInput.trim().equalsIgnoreCase("NONE")) {
            String candidateDrive = driveIdInput.trim().toUpperCase(Locale.ROOT);
            boolean exists = false;
            for (DonationDrive d : store.getDonationDrives()) {
                if (d.getDriveId().equalsIgnoreCase(candidateDrive)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                throw new IllegalArgumentException("Donation drive not found: " + candidateDrive);
            }
            driveId = candidateDrive;
        }

        String flagReason = validator.detectModerationFlag(title, description);
        boolean flagged = flagReason != null;
        ItemStatus status = flagged ? ItemStatus.FLAGGED : ItemStatus.AVAILABLE;

        String now = LocalDateTime.now().toString();
        String itemId = "ITM-" + (store.getItems().size() + 1);

        Item item = new Item(
                itemId,
                actor.getUserId(),
                category,
                driveId,
                title,
                description,
                condition,
                estimatedValue,
                pickupLocation,
                photoRef,
                status,
                flagged,
                flagReason == null ? "" : flagReason,
                now,
                now
        );
        store.getItems().add(item);
        store.save();

        if (flagged) {
            for (User u : store.getUsers()) {
                if (u.getRole() == Role.ADMIN) {
                    analyticsController.createNotification(
                            u.getUserId(),
                            "Listing " + itemId + " (" + title + ") flagged for review: " + flagReason
                    );
                }
            }
        }
        return item;
    }

    public List<Item> searchAvailableItems(String keyword, String categoryFilter,
                                           String locationFilter, String dateFromFilter) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String cat = categoryFilter == null ? "" : categoryFilter.trim().toLowerCase(Locale.ROOT);
        String loc = locationFilter == null ? "" : locationFilter.trim().toLowerCase(Locale.ROOT);
        String dateFrom = dateFromFilter == null ? "" : dateFromFilter.trim();
        if (!dateFrom.isEmpty()) {
            validator.validateIsoDate(dateFrom, "Date posted filter");
        }

        List<Item> matches = new ArrayList<>();
        for (Item item : store.getItems()) {
            if (item.getStatus() != ItemStatus.AVAILABLE) {
                continue;
            }
            boolean kwMatch = kw.isEmpty()
                    || item.getTitle().toLowerCase(Locale.ROOT).contains(kw)
                    || item.getDescription().toLowerCase(Locale.ROOT).contains(kw);
            boolean catMatch = cat.isEmpty() || item.getCategory().toLowerCase(Locale.ROOT).contains(cat);
            boolean locMatch = loc.isEmpty() || item.getPickupLocation().toLowerCase(Locale.ROOT).contains(loc);

            String postedDate = item.getPostedAt() != null && item.getPostedAt().length() >= 10
                    ? item.getPostedAt().substring(0, 10)
                    : "";
            boolean dateMatch = dateFrom.isEmpty() || (!postedDate.isEmpty() && postedDate.compareTo(dateFrom) >= 0);

            if (kwMatch && catMatch && locMatch && dateMatch) {
                matches.add(item);
            }
        }
        matches.sort(Comparator.comparing(Item::getPostedAt).reversed());
        return matches;
    }

    public List<Item> getListingsByDonor(String donorId) {
        List<Item> owned = new ArrayList<>();
        for (Item item : store.getItems()) {
            if (item.getDonorId().equalsIgnoreCase(donorId)) {
                owned.add(item);
            }
        }
        return owned;
    }

    public List<Item> getFlaggedOrPendingItems() {
        authController.requireAdmin();
        List<Item> reviewList = new ArrayList<>();
        for (Item item : store.getItems()) {
            if (item.isFlagged() || item.getStatus() == ItemStatus.FLAGGED || item.getStatus() == ItemStatus.PENDING_REVIEW) {
                reviewList.add(item);
            }
        }
        return reviewList;
    }

    public Item moderateItem(String itemIdInput, boolean approveListing, String moderatorNote) {
        authController.requireAdmin();
        String cleanId = validator.requireNonBlank(itemIdInput, "Item ID", 2, 30).toUpperCase(Locale.ROOT);
        String note = validator.requireNonBlank(moderatorNote, "Moderation note", 2, 250);
        Item item = findItemById(cleanId);
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + cleanId);
        }

        item.setUpdatedAt(LocalDateTime.now().toString());
        if (approveListing) {
            item.setFlagged(false);
            item.setFlagReason("Approved after review: " + note);
            item.setStatus(ItemStatus.AVAILABLE);
            analyticsController.createNotification(
                    item.getDonorId(),
                    "Your listing " + item.getItemId() + " (" + item.getTitle() + ") was approved and published."
            );
        } else {
            item.setFlagged(true);
            item.setFlagReason("Taken down: " + note);
            item.setStatus(ItemStatus.REMOVED);
            analyticsController.createNotification(
                    item.getDonorId(),
                    "Your listing " + item.getItemId() + " (" + item.getTitle() + ") was removed. Reason: " + note
            );
        }
        store.save();
        return item;
    }

    public Item findItemById(String itemId) {
        for (Item item : store.getItems()) {
            if (item.getItemId().equalsIgnoreCase(itemId)) {
                return item;
            }
        }
        return null;
    }
}