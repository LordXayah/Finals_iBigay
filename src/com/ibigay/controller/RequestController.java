package com.ibigay.controller;

import com.ibigay.model.DonationRequest;
import com.ibigay.model.Item;
import com.ibigay.model.ItemStatus;
import com.ibigay.model.PickupSchedule;
import com.ibigay.model.Rating;
import com.ibigay.model.RequestStatus;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;
import com.ibigay.validation.InputValidator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RequestController {

    private final DatabaseStore store;
    private final InputValidator validator;
    private final AuthController authController;
    private final ItemController itemController;
    private final AnalyticsController analyticsController;

    public RequestController(DatabaseStore store, InputValidator validator,
                             AuthController authController, ItemController itemController,
                             AnalyticsController analyticsController) {
        this.store = store;
        this.validator = validator;
        this.authController = authController;
        this.itemController = itemController;
        this.analyticsController = analyticsController;
    }

    public DonationRequest submitRequest(String itemIdInput, String reasonInput) {
        authController.requireVerified();
        User requester = authController.getCurrentUser();
        String itemId = validator.requireNonBlank(itemIdInput, "Item ID", 2, 30).toUpperCase(Locale.ROOT);
        String reason = validator.requireNonBlank(reasonInput, "Reason for request", 5, 500);

        Item item = itemController.findItemById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + itemId);
        }
        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalStateException("Item is not currently available for requests (status: " + item.getStatus() + ").");
        }
        if (item.getDonorId().equalsIgnoreCase(requester.getUserId())) {
            throw new IllegalArgumentException("You cannot request an item that you listed yourself.");
        }

        for (DonationRequest r : store.getRequests()) {
            if (r.getItemId().equalsIgnoreCase(itemId)
                    && r.getRequesterId().equalsIgnoreCase(requester.getUserId())
                    && (r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.APPROVED)) {
                throw new IllegalStateException("You already have an active request for item " + itemId + ".");
            }
        }

        String now = LocalDateTime.now().toString();
        String reqId = "REQ-" + (store.getRequests().size() + 1);
        DonationRequest req = new DonationRequest(
                reqId,
                itemId,
                requester.getUserId(),
                reason,
                RequestStatus.PENDING,
                "",
                now,
                null
        );
        store.getRequests().add(req);
        store.save();

        analyticsController.createNotification(
                item.getDonorId(),
                "New request " + reqId + " for '" + item.getTitle() + "' from " + requester.getFullName() + "."
        );
        return req;
    }

    public List<DonationRequest> getIncomingRequestsForDonor(String donorId) {
        List<DonationRequest> list = new ArrayList<>();
        for (DonationRequest req : store.getRequests()) {
            Item item = itemController.findItemById(req.getItemId());
            if (item != null && item.getDonorId().equalsIgnoreCase(donorId)) {
                list.add(req);
            }
        }
        return list;
    }

    public List<DonationRequest> getRequestsByRequester(String requesterId) {
        List<DonationRequest> list = new ArrayList<>();
        for (DonationRequest req : store.getRequests()) {
            if (req.getRequesterId().equalsIgnoreCase(requesterId)) {
                list.add(req);
            }
        }
        return list;
    }

    public DonationRequest decideRequest(String requestIdInput, boolean approve, String decisionNoteInput) {
        authController.requireVerified();
        User actor = authController.getCurrentUser();
        String requestId = validator.requireNonBlank(requestIdInput, "Request ID", 2, 30).toUpperCase(Locale.ROOT);
        String note = validator.requireNonBlank(decisionNoteInput, "Decision note", 2, 250);

        DonationRequest req = findRequestById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        Item item = itemController.findItemById(req.getItemId());
        if (item == null) {
            throw new IllegalStateException("Associated item not found.");
        }
        if (!item.getDonorId().equalsIgnoreCase(actor.getUserId())) {
            throw new SecurityException("Only the item's donor can approve or decline this request.");
        }
        if (req.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request is already finalized (" + req.getStatus() + ").");
        }
        if (approve && item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalStateException("Item is no longer available to approve.");
        }

        String now = LocalDateTime.now().toString();
        req.setDecisionNote(note);
        req.setDecidedAt(now);

        if (approve) {
            req.setStatus(RequestStatus.APPROVED);
            item.setStatus(ItemStatus.PENDING_PICKUP);
            item.setUpdatedAt(now);

            for (DonationRequest other : store.getRequests()) {
                if (!other.getRequestId().equalsIgnoreCase(req.getRequestId())
                        && other.getItemId().equalsIgnoreCase(item.getItemId())
                        && other.getStatus() == RequestStatus.PENDING) {
                    other.setStatus(RequestStatus.DECLINED);
                    other.setDecisionNote("Another requester was approved for this item.");
                    other.setDecidedAt(now);
                    analyticsController.createNotification(
                            other.getRequesterId(),
                            "Your request " + other.getRequestId() + " for '" + item.getTitle() + "' was not selected."
                    );
                }
            }

            store.save();
            analyticsController.createNotification(
                    req.getRequesterId(),
                    "Your request " + req.getRequestId() + " for '" + item.getTitle() + "' was APPROVED. Coordinate pickup schedule."
            );
        } else {
            req.setStatus(RequestStatus.DECLINED);
            store.save();
            analyticsController.createNotification(
                    req.getRequesterId(),
                    "Your request " + req.getRequestId() + " for '" + item.getTitle() + "' was DECLINED: " + note
            );
        }
        return req;
    }

    public PickupSchedule proposePickupSchedule(String requestIdInput, String dateTimeInput,
                                                String locationInput, String methodInput) {
        authController.requireVerified();
        User actor = authController.getCurrentUser();
        String requestId = validator.requireNonBlank(requestIdInput, "Request ID", 2, 30).toUpperCase(Locale.ROOT);
        String dateTime = validator.requireNonBlank(dateTimeInput, "Proposed date/time", 5, 60);
        String location = validator.requireNonBlank(locationInput, "Pickup/drop-off location", 3, 200);
        String method = validator.requireNonBlank(methodInput, "Handover method", 3, 40).toUpperCase(Locale.ROOT);

        DonationRequest req = findRequestById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        Item item = itemController.findItemById(req.getItemId());
        if (item == null) {
            throw new IllegalStateException("Associated item not found.");
        }
        boolean isDonor = item.getDonorId().equalsIgnoreCase(actor.getUserId());
        boolean isRequester = req.getRequesterId().equalsIgnoreCase(actor.getUserId());
        if (!isDonor && !isRequester) {
            throw new SecurityException("Only the donor or approved requester may schedule pickup.");
        }
        if (req.getStatus() != RequestStatus.APPROVED) {
            throw new IllegalStateException("Pickup can only be scheduled for APPROVED requests.");
        }

        PickupSchedule existing = findScheduleByRequestId(requestId);
        if (existing != null) {
            existing.setProposedDateTime(dateTime);
            existing.setLocation(location);
            existing.setMethod(method);
            existing.setDonorConfirmed(isDonor);
            existing.setRequesterConfirmed(isRequester);
            existing.setStatus("PROPOSED");
            store.save();
            return existing;
        }

        String schId = "SCH-" + (store.getSchedules().size() + 1);
        PickupSchedule schedule = new PickupSchedule(
                schId,
                requestId,
                dateTime,
                location,
                method,
                isDonor,
                isRequester,
                "PROPOSED",
                LocalDateTime.now().toString()
        );
        store.getSchedules().add(schedule);
        store.save();

        String otherPartyId = isDonor ? req.getRequesterId() : item.getDonorId();
        analyticsController.createNotification(
                otherPartyId,
                "Pickup proposed for request " + requestId + " on " + dateTime + " at " + location + "."
        );
        return schedule;
    }

    public PickupSchedule confirmScheduleAndComplete(String requestIdInput) {
        authController.requireVerified();
        User actor = authController.getCurrentUser();
        String requestId = validator.requireNonBlank(requestIdInput, "Request ID", 2, 30).toUpperCase(Locale.ROOT);

        DonationRequest req = findRequestById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        Item item = itemController.findItemById(req.getItemId());
        if (item == null) {
            throw new IllegalStateException("Associated item not found.");
        }
        boolean isDonor = item.getDonorId().equalsIgnoreCase(actor.getUserId());
        boolean isRequester = req.getRequesterId().equalsIgnoreCase(actor.getUserId());
        if (!isDonor && !isRequester) {
            throw new SecurityException("You are not a party to this transaction.");
        }
        if (req.getStatus() != RequestStatus.APPROVED && req.getStatus() != RequestStatus.COMPLETED) {
            throw new IllegalStateException("Request must be APPROVED before confirming completion.");
        }

        PickupSchedule schedule = findScheduleByRequestId(requestId);
        if (schedule == null) {
            throw new IllegalStateException("Please propose a pickup schedule first before confirming completion.");
        }

        if (isDonor) {
            schedule.setDonorConfirmed(true);
        }
        if (isRequester) {
            schedule.setRequesterConfirmed(true);
        }

        if (schedule.isDonorConfirmed() && schedule.isRequesterConfirmed()) {
            schedule.setStatus("CONFIRMED");
            req.setStatus(RequestStatus.COMPLETED);
            item.setStatus(ItemStatus.COMPLETED);
            item.setUpdatedAt(LocalDateTime.now().toString());
            analyticsController.createNotification(
                    item.getDonorId(),
                    "Transaction completed for request " + requestId + " ('" + item.getTitle() + "'). You may now leave a rating."
            );
            analyticsController.createNotification(
                    req.getRequesterId(),
                    "Transaction completed for request " + requestId + " ('" + item.getTitle() + "'). You may now leave a rating."
            );
        } else {
            schedule.setStatus("AWAITING_OTHER_PARTY");
        }

        store.save();
        return schedule;
    }

    public Rating submitRating(String requestIdInput, int scoreInput, String commentInput) {
        authController.requireVerified();
        User rater = authController.getCurrentUser();
        String requestId = validator.requireNonBlank(requestIdInput, "Request ID", 2, 30).toUpperCase(Locale.ROOT);
        int score = validator.validateRatingScore(scoreInput);
        String comment = validator.requireNonBlank(commentInput, "Rating comment", 2, 400);

        DonationRequest req = findRequestById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Request not found: " + requestId);
        }
        if (req.getStatus() != RequestStatus.COMPLETED) {
            throw new IllegalStateException("Ratings can only be submitted after the transaction is COMPLETED.");
        }

        Item item = itemController.findItemById(req.getItemId());
        if (item == null) {
            throw new IllegalStateException("Associated item not found.");
        }

        String rateeId;
        if (rater.getUserId().equalsIgnoreCase(item.getDonorId())) {
            rateeId = req.getRequesterId();
        } else if (rater.getUserId().equalsIgnoreCase(req.getRequesterId())) {
            rateeId = item.getDonorId();
        } else {
            throw new SecurityException("Only participants of this transaction can submit a rating.");
        }

        for (Rating existing : store.getRatings()) {
            if (existing.getRequestId().equalsIgnoreCase(requestId)
                    && existing.getRaterId().equalsIgnoreCase(rater.getUserId())) {
                throw new IllegalStateException("You have already submitted a rating for request " + requestId + ".");
            }
        }

        String ratingId = "RAT-" + (store.getRatings().size() + 1);
        Rating rating = new Rating(
                ratingId,
                requestId,
                rater.getUserId(),
                rateeId,
                score,
                comment,
                LocalDateTime.now().toString()
        );
        store.getRatings().add(rating);

        User ratee = authController.findUserById(rateeId);
        if (ratee != null) {
            double totalPoints = ratee.getAverageRating() * ratee.getRatingCount() + score;
            int newCount = ratee.getRatingCount() + 1;
            double roundedAvg = Math.round((totalPoints / newCount) * 100.0) / 100.0;
            ratee.setAverageRating(roundedAvg);
            ratee.setRatingCount(newCount);
            ratee.setUpdatedAt(LocalDateTime.now().toString());
        }

        store.save();
        return rating;
    }

    public DonationRequest findRequestById(String requestId) {
        for (DonationRequest r : store.getRequests()) {
            if (r.getRequestId().equalsIgnoreCase(requestId)) {
                return r;
            }
        }
        return null;
    }

    public PickupSchedule findScheduleByRequestId(String requestId) {
        for (PickupSchedule s : store.getSchedules()) {
            if (s.getRequestId().equalsIgnoreCase(requestId)) {
                return s;
            }
        }
        return null;
    }
}