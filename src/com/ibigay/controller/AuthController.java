package com.ibigay.controller;

import com.ibigay.model.Organization;
import com.ibigay.model.Role;
import com.ibigay.model.User;
import com.ibigay.repository.DatabaseStore;
import com.ibigay.validation.InputValidator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

public class AuthController {

    private final DatabaseStore store;
    private final InputValidator validator;
    private final AnalyticsController analyticsController;
    private User currentUser;

    public AuthController(DatabaseStore store, InputValidator validator, AnalyticsController analyticsController) {
        this.store = store;
        this.validator = validator;
        this.analyticsController = analyticsController;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public User login(String emailInput, String passwordInput) {
        String email = validator.validateEmail(emailInput);
        String password = validator.requireNonBlank(passwordInput, "Password", 1, 64);
        String candidateHash = hashPassword(password);

        for (User u : store.getUsers()) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getPasswordHash().equals(candidateHash)) {
                currentUser = u;
                return u;
            }
        }
        throw new IllegalArgumentException("Invalid email or password.");
    }

    public User registerUser(String fullNameInput, String emailInput, String phoneInput,
                             String passwordInput, String roleInput, String addressInput,
                             String orgNameInput, String orgTypeInput) {
        String fullName = validator.requireNonBlank(fullNameInput, "Full name", 2, 120);
        String email = validator.validateEmail(emailInput);
        String phone = validator.validatePhone(phoneInput);
        String password = validator.validatePassword(passwordInput);
        Role role = validator.validateRegistrableRole(roleInput);
        String address = validator.requireNonBlank(addressInput, "Address", 4, 200);

        for (User existing : store.getUsers()) {
            if (existing.getEmail().equalsIgnoreCase(email)) {
                throw new IllegalArgumentException("An account with this email already exists.");
            }
        }

        String now = LocalDateTime.now().toString();
        String orgId = null;

        if (role == Role.ORG_PARTNER) {
            String orgName = validator.requireNonBlank(orgNameInput, "Organization name", 2, 150);
            String orgType = validator.requireNonBlank(orgTypeInput, "Organization type", 2, 60);
            orgId = nextId("ORG-", store.getOrganizations().size() + 1);
            Organization org = new Organization(
                    orgId,
                    orgName,
                    orgType,
                    email,
                    phone,
                    address,
                    false,
                    null,
                    now
            );
            store.getOrganizations().add(org);
        }

        String userId = nextId("USR-", store.getUsers().size() + 1);
        User newUser = new User(
                userId,
                fullName,
                email,
                phone,
                hashPassword(password),
                role,
                orgId,
                false,
                null,
                address,
                0.0,
                0,
                now,
                now
        );
        store.getUsers().add(newUser);
        store.save();

        notifyAdmins("New account pending verification: " + fullName + " (" + role + ")");
        return newUser;
    }

    public List<User> getUnverifiedUsers() {
        requireAdmin();
        List<User> pending = new ArrayList<>();
        for (User u : store.getUsers()) {
            if (!u.isVerified()) {
                pending.add(u);
            }
        }
        return pending;
    }

    public User verifyUser(String targetUserId) {
        requireAdmin();
        String cleanId = validator.requireNonBlank(targetUserId, "User ID", 2, 30).toUpperCase(Locale.ROOT);
        User target = findUserById(cleanId);
        if (target == null) {
            throw new IllegalArgumentException("User not found: " + cleanId);
        }
        if (target.isVerified()) {
            throw new IllegalArgumentException("User " + cleanId + " is already verified.");
        }

        String now = LocalDateTime.now().toString();
        target.setVerified(true);
        target.setVerifiedBy(currentUser.getUserId());
        target.setUpdatedAt(now);

        if (target.getOrgId() != null) {
            for (Organization org : store.getOrganizations()) {
                if (org.getOrgId().equals(target.getOrgId())) {
                    org.setVerified(true);
                    org.setVerifiedBy(currentUser.getUserId());
                }
            }
        }

        store.save();
        analyticsController.createNotification(
                target.getUserId(),
                "Your iBigay account has been verified by an administrator."
        );
        return target;
    }

    public void requireAuthenticated() {
        if (currentUser == null) {
            throw new IllegalStateException("You must be logged in to perform this action.");
        }
    }

    public void requireVerified() {
        requireAuthenticated();
        if (!currentUser.isVerified() && currentUser.getRole() != Role.ADMIN) {
            throw new IllegalStateException("Your account is awaiting administrator verification.");
        }
    }

    public void requireAdmin() {
        requireAuthenticated();
        if (currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Administrator privileges are required.");
        }
    }

    public User findUserById(String userId) {
        for (User u : store.getUsers()) {
            if (u.getUserId().equalsIgnoreCase(userId)) {
                return u;
            }
        }
        return null;
    }

    private void notifyAdmins(String message) {
        for (User u : store.getUsers()) {
            if (u.getRole() == Role.ADMIN) {
                analyticsController.createNotification(u.getUserId(), message);
            }
        }
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable.", e);
        }
    }

    private String nextId(String prefix, int sequence) {
        return prefix + sequence;
    }
}