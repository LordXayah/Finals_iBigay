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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SwingView {

    private static final Color BG_CANVAS = new Color(246, 244, 239);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color BG_HEADER = new Color(27, 67, 50);
    private static final Color ACCENT_PRIMARY = new Color(34, 87, 65);
    private static final Color ACCENT_SECONDARY = new Color(233, 239, 236);
    private static final Color BORDER_SUBTLE = new Color(216, 212, 204);
    private static final Color TEXT_PRIMARY = new Color(31, 36, 40);
    private static final Color TEXT_MUTED = new Color(98, 106, 115);

    private static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    private static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 12);
    private static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    private static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 22);

    private final AuthController authController;
    private final ItemController itemController;
    private final RequestController requestController;
    private final DriveController driveController;
    private final AnalyticsController analyticsController;

    private JFrame frame;
    private JLabel sessionStatusLabel;
    private JButton authActionButton;
    private JTabbedPane tabbedPane;

    // Browse & Request components
    private JTextField searchKeywordField;
    private JTextField searchCategoryField;
    private JTextField searchLocationField;
    private JTextField searchDateFromField;
    private DefaultTableModel browseTableModel;
    private JTable browseTable;
    private JTextField requestItemIdField;
    private JTextArea requestReasonArea;

    // Post Donation components
    private JTextField postCategoryField;
    private JTextField postDriveIdField;
    private JTextField postTitleField;
    private JTextArea postDescriptionArea;
    private JComboBox<String> postConditionBox;
    private JTextField postValueField;
    private JTextField postLocationField;
    private JTextField postPhotoField;
    private DefaultTableModel myListingsModel;

    // Requests & Pickup components
    private DefaultTableModel incomingRequestsModel;
    private DefaultTableModel myRequestsModel;
    private JTextField decideRequestIdField;
    private JTextField decideNoteField;
    private JTextField scheduleRequestIdField;
    private JTextField scheduleDateTimeField;
    private JTextField scheduleLocationField;
    private JComboBox<String> scheduleMethodBox;

    // Donation Drives components
    private DefaultTableModel drivesTableModel;
    private JTextField driveTitleField;
    private JTextArea driveDescriptionArea;
    private JTextField driveStartDateField;
    private JTextField driveEndDateField;
    private JTextField driveLocationField;

    // Ratings & Notifications components
    private JTextField ratingRequestIdField;
    private JComboBox<Integer> ratingScoreBox;
    private JTextField ratingCommentField;
    private DefaultTableModel notificationsModel;

    // Impact components
    private JLabel kpiCompletedLabel;
    private JLabel kpiAvailableLabel;
    private JLabel kpiDrivesLabel;
    private JLabel kpiVerifiedLabel;
    private JLabel kpiValueLabel;

    // Admin components
    private JPanel adminTabPanel;
    private DefaultTableModel unverifiedUsersModel;
    private DefaultTableModel flaggedItemsModel;
    private JTextField verifyUserIdField;
    private JTextField moderateItemIdField;
    private JTextField moderateNoteField;

    private final Map<String, Component> optionalTabs = new LinkedHashMap<>();

    public SwingView(AuthController authController,
                     ItemController itemController,
                     RequestController requestController,
                     DriveController driveController,
                     AnalyticsController analyticsController) {
        this.authController = authController;
        this.itemController = itemController;
        this.requestController = requestController;
        this.driveController = driveController;
        this.analyticsController = analyticsController;
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            buildFrame();
            refreshAllData();
            frame.setVisible(true);
        });
    }

    private void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel
        }
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("OptionPane.background", BG_CANVAS);
    }

    private void buildFrame() {
        frame = new JFrame("iBigay - Community Donation and Item-Sharing System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1120, 740);
        frame.setMinimumSize(new Dimension(920, 620));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG_CANVAS);
        frame.setLayout(new BorderLayout(0, 12));

        frame.add(buildTopHeader(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_BOLD);
        tabbedPane.setBackground(BG_CANVAS);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected != null) {
                refreshTab(selected);
            }
        });

        JPanel browsePanel = buildBrowseAndRequestTab();
        JPanel postPanel = buildPostDonationTab();
        JPanel workflowPanel = buildRequestsAndPickupTab();
        JPanel drivesPanel = buildDrivesTab();
        JPanel ratingsAlertsPanel = buildRatingsAndNotificationsTab();
        JPanel impactPanel = buildImpactTab();
        adminTabPanel = buildAdminTab();

        tabbedPane.addTab("Browse & Request", browsePanel);
        tabbedPane.addTab("Post Donation", postPanel);
        tabbedPane.addTab("Requests & Pickup", workflowPanel);
        tabbedPane.addTab("Donation Drives", drivesPanel);
        tabbedPane.addTab("Ratings & Alerts", ratingsAlertsPanel);
        tabbedPane.addTab("Impact Summary", impactPanel);

        optionalTabs.put("Post Donation", postPanel);
        optionalTabs.put("Requests & Pickup", workflowPanel);
        optionalTabs.put("Ratings & Alerts", ratingsAlertsPanel);
        optionalTabs.put("Admin", adminTabPanel);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(BG_CANVAS);
        centerWrapper.setBorder(new EmptyBorder(0, 16, 16, 16));
        centerWrapper.add(tabbedPane, BorderLayout.CENTER);

        frame.add(centerWrapper, BorderLayout.CENTER);
        updateSessionUi();
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(BG_HEADER);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("iBigay");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Community-Based Donation and Item-Sharing Platform");
        subtitleLabel.setFont(FONT_SUBTITLE);
        subtitleLabel.setForeground(new Color(214, 228, 221));

        titleGroup.add(titleLabel);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(subtitleLabel);

        JPanel sessionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sessionGroup.setOpaque(false);

        sessionStatusLabel = new JLabel("Guest Mode");
        sessionStatusLabel.setFont(FONT_BODY);
        sessionStatusLabel.setForeground(Color.WHITE);

        JButton registerBtn = createSecondaryButton("Register");
        registerBtn.addActionListener(e -> openRegisterDialog());

        authActionButton = createPrimaryButton("Log In");
        authActionButton.addActionListener(e -> {
            if (authController.getCurrentUser() == null) {
                openLoginDialog();
            } else {
                authController.logout();
                updateSessionUi();
                refreshAllData();
                showInfo("You have logged out.");
            }
        });

        sessionGroup.add(sessionStatusLabel);
        sessionGroup.add(registerBtn);
        sessionGroup.add(authActionButton);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(sessionGroup, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBrowseAndRequestTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        JPanel filterCard = createCardPanel();
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        searchKeywordField = new JTextField(14);
        searchCategoryField = new JTextField(14);
        searchLocationField = new JTextField(14);
        searchDateFromField = new JTextField(10);
        searchDateFromField.setToolTipText("YYYY-MM-DD");

        JButton searchBtn = createPrimaryButton("Search / Filter");
        searchBtn.addActionListener(e -> refreshBrowseTable());

        JButton resetBtn = createSecondaryButton("Clear Filters");
        resetBtn.addActionListener(e -> {
            searchKeywordField.setText("");
            searchCategoryField.setText("");
            searchLocationField.setText("");
            searchDateFromField.setText("");
            refreshBrowseTable();
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        filterCard.add(createFieldLabel("Keyword:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        filterCard.add(searchKeywordField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        filterCard.add(createFieldLabel("Category:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        filterCard.add(searchCategoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        filterCard.add(createFieldLabel("Location:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        filterCard.add(searchLocationField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        filterCard.add(createFieldLabel("From Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        filterCard.add(searchDateFromField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(resetBtn);
        btnPanel.add(searchBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        filterCard.add(btnPanel, gbc);

        browseTableModel = new DefaultTableModel(
                new Object[]{"Item ID", "Title", "Category", "Condition", "Est. Value (PHP)", "Pickup Location", "Posted"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        browseTable = new JTable(browseTableModel);
        styleTable(browseTable);
        browseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && browseTable.getSelectedRow() >= 0) {
                Object idVal = browseTableModel.getValueAt(browseTable.getSelectedRow(), 0);
                if (idVal != null && requestItemIdField != null) {
                    requestItemIdField.setText(idVal.toString());
                }
            }
        });

        JPanel requestCard = createCardPanel();
        requestCard.setLayout(new BorderLayout(8, 8));

        JLabel reqTitle = createSectionLabel("Submit Item Request");
        requestCard.add(reqTitle, BorderLayout.NORTH);

        JPanel reqForm = new JPanel(new GridBagLayout());
        reqForm.setOpaque(false);
        GridBagConstraints rg = new GridBagConstraints();
        rg.insets = new Insets(4, 4, 4, 4);
        rg.fill = GridBagConstraints.HORIZONTAL;

        requestItemIdField = new JTextField(12);
        requestReasonArea = new JTextArea(3, 30);
        requestReasonArea.setFont(FONT_BODY);
        requestReasonArea.setLineWrap(true);
        requestReasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(requestReasonArea);
        reasonScroll.setBorder(new LineBorder(BORDER_SUBTLE));

        JButton submitReqBtn = createPrimaryButton("Send Request");
        submitReqBtn.addActionListener(e -> handleSubmitRequest());

        rg.gridx = 0; rg.gridy = 0; rg.weightx = 0;
        reqForm.add(createFieldLabel("Selected Item ID:"), rg);
        rg.gridx = 1; rg.weightx = 0.3;
        reqForm.add(requestItemIdField, rg);

        rg.gridx = 2; rg.weightx = 0;
        reqForm.add(createFieldLabel("Reason for Request:"), rg);
        rg.gridx = 3; rg.weightx = 1.0;
        reqForm.add(reasonScroll, rg);

        rg.gridx = 4; rg.weightx = 0;
        reqForm.add(submitReqBtn, rg);

        requestCard.add(reqForm, BorderLayout.CENTER);

        panel.add(filterCard, BorderLayout.NORTH);
        panel.add(wrapTableInCard("Available Community Donations", browseTable), BorderLayout.CENTER);
        panel.add(requestCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildPostDonationTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        JPanel formCard = createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        postCategoryField = new JTextField(18);
        postDriveIdField = new JTextField(12);
        postDriveIdField.setText("NONE");
        postTitleField = new JTextField(22);
        postConditionBox = new JComboBox<>(new String[]{"NEW", "LIKE_NEW", "GOOD", "FAIR"});
        postConditionBox.setFont(FONT_BODY);
        postValueField = new JTextField(12);
        postLocationField = new JTextField(22);
        postPhotoField = new JTextField(22);

        postDescriptionArea = new JTextArea(3, 30);
        postDescriptionArea.setFont(FONT_BODY);
        postDescriptionArea.setLineWrap(true);
        postDescriptionArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(postDescriptionArea);
        descScroll.setBorder(new LineBorder(BORDER_SUBTLE));

        JButton publishBtn = createPrimaryButton("Publish Listing");
        publishBtn.addActionListener(e -> handleCreateListing());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        formCard.add(createSectionLabel("Create Donation Listing"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formCard.add(createFieldLabel("Category:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(postCategoryField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createFieldLabel("Drive ID (or NONE):"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(postDriveIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formCard.add(createFieldLabel("Item Title:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(postTitleField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createFieldLabel("Condition:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(postConditionBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formCard.add(createFieldLabel("Est. Value (PHP):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        formCard.add(postValueField, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formCard.add(createFieldLabel("Pickup Location:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        formCard.add(postLocationField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formCard.add(createFieldLabel("Photo Reference:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCard.add(postPhotoField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formCard.add(createFieldLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        formCard.add(descScroll, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 3; gbc.gridy = 6; gbc.weightx = 0;
        formCard.add(publishBtn, gbc);

        myListingsModel = new DefaultTableModel(
                new Object[]{"Item ID", "Title", "Category", "Status", "Est. Value (PHP)", "Flagged"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable myListingsTable = new JTable(myListingsModel);
        styleTable(myListingsTable);

        panel.add(formCard, BorderLayout.NORTH);
        panel.add(wrapTableInCard("My Posted Listings", myListingsTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRequestsAndPickupTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        JPanel tablesGrid = new JPanel(new GridLayout(2, 1, 0, 10));
        tablesGrid.setOpaque(false);

        incomingRequestsModel = new DefaultTableModel(
                new Object[]{"Request ID", "Item ID", "Requester ID", "Status", "Reason", "Note"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable incomingTable = new JTable(incomingRequestsModel);
        styleTable(incomingTable);
        incomingTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && incomingTable.getSelectedRow() >= 0) {
                Object id = incomingRequestsModel.getValueAt(incomingTable.getSelectedRow(), 0);
                if (id != null) {
                    decideRequestIdField.setText(id.toString());
                }
            }
        });

        myRequestsModel = new DefaultTableModel(
                new Object[]{"Request ID", "Item ID", "Status", "Decision Note", "Requested At"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable myReqTable = new JTable(myRequestsModel);
        styleTable(myReqTable);
        myReqTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && myReqTable.getSelectedRow() >= 0) {
                Object id = myRequestsModel.getValueAt(myReqTable.getSelectedRow(), 0);
                if (id != null) {
                    scheduleRequestIdField.setText(id.toString());
                }
            }
        });

        tablesGrid.add(wrapTableInCard("Incoming Requests on My Listings (Donor)", incomingTable));
        tablesGrid.add(wrapTableInCard("My Submitted Requests (Requester)", myReqTable));

        JPanel actionsGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        actionsGrid.setOpaque(false);

        // Decision panel
        JPanel decisionCard = createCardPanel();
        decisionCard.setLayout(new GridBagLayout());
        GridBagConstraints dg = new GridBagConstraints();
        dg.insets = new Insets(4, 4, 4, 4);
        dg.fill = GridBagConstraints.HORIZONTAL;

        decideRequestIdField = new JTextField(12);
        decideNoteField = new JTextField(20);
        JButton approveBtn = createPrimaryButton("Approve");
        JButton declineBtn = createSecondaryButton("Decline");

        approveBtn.addActionListener(e -> handleDecideRequest(true));
        declineBtn.addActionListener(e -> handleDecideRequest(false));

        dg.gridx = 0; dg.gridy = 0; dg.gridwidth = 3;
        decisionCard.add(createSectionLabel("Review Incoming Request"), dg);
        dg.gridwidth = 1;

        dg.gridx = 0; dg.gridy = 1;
        decisionCard.add(createFieldLabel("Request ID:"), dg);
        dg.gridx = 1; dg.gridwidth = 2;
        decisionCard.add(decideRequestIdField, dg);
        dg.gridwidth = 1;

        dg.gridx = 0; dg.gridy = 2;
        decisionCard.add(createFieldLabel("Decision Note:"), dg);
        dg.gridx = 1; dg.gridwidth = 2;
        decisionCard.add(decideNoteField, dg);
        dg.gridwidth = 1;

        JPanel decBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        decBtns.setOpaque(false);
        decBtns.add(declineBtn);
        decBtns.add(approveBtn);
        dg.gridx = 0; dg.gridy = 3; dg.gridwidth = 3;
        decisionCard.add(decBtns, dg);

        // Pickup & completion panel
        JPanel scheduleCard = createCardPanel();
        scheduleCard.setLayout(new GridBagLayout());
        GridBagConstraints sg = new GridBagConstraints();
        sg.insets = new Insets(4, 4, 4, 4);
        sg.fill = GridBagConstraints.HORIZONTAL;

        scheduleRequestIdField = new JTextField(12);
        scheduleDateTimeField = new JTextField(16);
        scheduleDateTimeField.setToolTipText("e.g., 2026-12-01 14:00");
        scheduleLocationField = new JTextField(18);
        scheduleMethodBox = new JComboBox<>(new String[]{"PICKUP", "DROP_OFF"});
        scheduleMethodBox.setFont(FONT_BODY);

        JButton proposeBtn = createSecondaryButton("Propose Schedule");
        JButton confirmCompleteBtn = createPrimaryButton("Confirm & Complete");

        proposeBtn.addActionListener(e -> handleProposeSchedule());
        confirmCompleteBtn.addActionListener(e -> handleConfirmComplete());

        sg.gridx = 0; sg.gridy = 0; sg.gridwidth = 4;
        scheduleCard.add(createSectionLabel("Pickup Schedule and Completion"), sg);
        sg.gridwidth = 1;

        sg.gridx = 0; sg.gridy = 1;
        scheduleCard.add(createFieldLabel("Request ID:"), sg);
        sg.gridx = 1;
        scheduleCard.add(scheduleRequestIdField, sg);
        sg.gridx = 2;
        scheduleCard.add(createFieldLabel("Method:"), sg);
        sg.gridx = 3;
        scheduleCard.add(scheduleMethodBox, sg);

        sg.gridx = 0; sg.gridy = 2;
        scheduleCard.add(createFieldLabel("Date & Time:"), sg);
        sg.gridx = 1;
        scheduleCard.add(scheduleDateTimeField, sg);
        sg.gridx = 2;
        scheduleCard.add(createFieldLabel("Location:"), sg);
        sg.gridx = 3;
        scheduleCard.add(scheduleLocationField, sg);

        JPanel schBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        schBtns.setOpaque(false);
        schBtns.add(proposeBtn);
        schBtns.add(confirmCompleteBtn);
        sg.gridx = 0; sg.gridy = 3; sg.gridwidth = 4;
        scheduleCard.add(schBtns, sg);

        actionsGrid.add(decisionCard);
        actionsGrid.add(scheduleCard);

        panel.add(tablesGrid, BorderLayout.CENTER);
        panel.add(actionsGrid, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDrivesTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        drivesTableModel = new DefaultTableModel(
                new Object[]{"Drive ID", "Title", "Start Date", "End Date", "Location", "Status"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable drivesTable = new JTable(drivesTableModel);
        styleTable(drivesTable);

        JPanel createCard = createCardPanel();
        createCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        driveTitleField = new JTextField(22);
        driveStartDateField = new JTextField(12);
        driveStartDateField.setToolTipText("YYYY-MM-DD");
        driveEndDateField = new JTextField(12);
        driveEndDateField.setToolTipText("YYYY-MM-DD");
        driveLocationField = new JTextField(22);
        driveDescriptionArea = new JTextArea(2, 30);
        driveDescriptionArea.setFont(FONT_BODY);
        driveDescriptionArea.setLineWrap(true);
        driveDescriptionArea.setWrapStyleWord(true);
        JScrollPane driveDescScroll = new JScrollPane(driveDescriptionArea);
        driveDescScroll.setBorder(new LineBorder(BORDER_SUBTLE));

        JButton createDriveBtn = createPrimaryButton("Launch Donation Drive");
        createDriveBtn.addActionListener(e -> handleCreateDrive());

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        createCard.add(createSectionLabel("Create Donation Drive (Organization Partner / Admin)"), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        createCard.add(createFieldLabel("Drive Title:"), gbc);
        gbc.gridx = 1;
        createCard.add(driveTitleField, gbc);
        gbc.gridx = 2;
        createCard.add(createFieldLabel("Location:"), gbc);
        gbc.gridx = 3;
        createCard.add(driveLocationField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        createCard.add(createFieldLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        createCard.add(driveStartDateField, gbc);
        gbc.gridx = 2;
        createCard.add(createFieldLabel("End Date:"), gbc);
        gbc.gridx = 3;
        createCard.add(driveEndDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        createCard.add(createFieldLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        createCard.add(driveDescScroll, gbc);
        gbc.gridwidth = 1; gbc.gridx = 3;
        createCard.add(createDriveBtn, gbc);

        panel.add(wrapTableInCard("Community Donation Drives", drivesTable), BorderLayout.CENTER);
        panel.add(createCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRatingsAndNotificationsTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        JPanel ratingCard = createCardPanel();
        ratingCard.setLayout(new GridBagLayout());
        GridBagConstraints rg = new GridBagConstraints();
        rg.insets = new Insets(4, 6, 4, 6);
        rg.fill = GridBagConstraints.HORIZONTAL;

        ratingRequestIdField = new JTextField(12);
        ratingScoreBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        ratingScoreBox.setFont(FONT_BODY);
        ratingCommentField = new JTextField(28);
        JButton submitRatingBtn = createPrimaryButton("Submit Rating");
        submitRatingBtn.addActionListener(e -> handleSubmitRating());

        rg.gridx = 0; rg.gridy = 0; rg.gridwidth = 5;
        ratingCard.add(createSectionLabel("Submit Post-Transaction Rating"), rg);
        rg.gridwidth = 1;

        rg.gridx = 0; rg.gridy = 1;
        ratingCard.add(createFieldLabel("Completed Request ID:"), rg);
        rg.gridx = 1;
        ratingCard.add(ratingRequestIdField, rg);
        rg.gridx = 2;
        ratingCard.add(createFieldLabel("Score (1-5):"), rg);
        rg.gridx = 3;
        ratingCard.add(ratingScoreBox, rg);
        rg.gridx = 4;
        ratingCard.add(submitRatingBtn, rg);

        rg.gridx = 0; rg.gridy = 2;
        ratingCard.add(createFieldLabel("Feedback:"), rg);
        rg.gridx = 1; rg.gridwidth = 4;
        ratingCard.add(ratingCommentField, rg);

        notificationsModel = new DefaultTableModel(
                new Object[]{"Status", "Timestamp", "Message"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable notifTable = new JTable(notificationsModel);
        styleTable(notifTable);

        JPanel notifCard = wrapTableInCard("Notifications", notifTable);
        JButton markReadBtn = createSecondaryButton("Mark All as Read");
        markReadBtn.addActionListener(e -> {
            User current = authController.getCurrentUser();
            if (current != null) {
                analyticsController.markAllAsRead(current.getUserId());
                refreshNotificationsTable();
                updateSessionUi();
            }
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        footer.setOpaque(false);
        footer.add(markReadBtn);
        notifCard.add(footer, BorderLayout.SOUTH);

        panel.add(ratingCard, BorderLayout.NORTH);
        panel.add(notifCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildImpactTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(16, 12, 12, 12));

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setOpaque(false);

        kpiCompletedLabel = new JLabel("0", SwingConstants.LEFT);
        kpiAvailableLabel = new JLabel("0", SwingConstants.LEFT);
        kpiDrivesLabel = new JLabel("0", SwingConstants.LEFT);
        kpiVerifiedLabel = new JLabel("0", SwingConstants.LEFT);
        kpiValueLabel = new JLabel("PHP 0.00", SwingConstants.LEFT);

        grid.add(createKpiCard("Completed Donations", kpiCompletedLabel, "Items diverted from waste/disposal"));
        grid.add(createKpiCard("Available Items", kpiAvailableLabel, "Active listings ready for request"));
        grid.add(createKpiCard("Active Drives", kpiDrivesLabel, "Ongoing community collection drives"));
        grid.add(createKpiCard("Verified Members", kpiVerifiedLabel, "Administrator-verified accounts"));
        grid.add(createKpiCard("Estimated Value Diverted", kpiValueLabel, "Cumulative reuse value in PHP"));

        JPanel refreshBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshBar.setOpaque(false);
        JButton refreshBtn = createSecondaryButton("Refresh Metrics");
        refreshBtn.addActionListener(e -> refreshImpactDashboard());
        refreshBar.add(refreshBtn);

        panel.add(grid, BorderLayout.CENTER);
        panel.add(refreshBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String caption) {
        JPanel card = createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BOLD);
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(ACCENT_PRIMARY);

        JLabel capLbl = new JLabel(caption);
        capLbl.setFont(FONT_SUBTITLE);
        capLbl.setForeground(TEXT_MUTED);

        card.add(titleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(capLbl);
        return card;
    }

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(12, 8, 8, 8));

        // Left: Verify pending users
        JPanel userPanel = new JPanel(new BorderLayout(8, 8));
        userPanel.setOpaque(false);

        unverifiedUsersModel = new DefaultTableModel(
                new Object[]{"User ID", "Full Name", "Role", "Email", "Address"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable unverifiedTable = new JTable(unverifiedUsersModel);
        styleTable(unverifiedTable);
        unverifiedTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && unverifiedTable.getSelectedRow() >= 0) {
                Object id = unverifiedUsersModel.getValueAt(unverifiedTable.getSelectedRow(), 0);
                if (id != null) {
                    verifyUserIdField.setText(id.toString());
                }
            }
        });

        JPanel verifyForm = createCardPanel();
        verifyForm.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        verifyUserIdField = new JTextField(12);
        JButton verifyBtn = createPrimaryButton("Verify Account");
        verifyBtn.addActionListener(e -> {
            try {
                User verified = authController.verifyUser(verifyUserIdField.getText());
                verifyUserIdField.setText("");
                refreshAllData();
                showInfo("Account verified: " + verified.getUserId() + " (" + verified.getFullName() + ")");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });
        verifyForm.add(createFieldLabel("User ID:"));
        verifyForm.add(verifyUserIdField);
        verifyForm.add(verifyBtn);

        userPanel.add(wrapTableInCard("Pending Account Verifications", unverifiedTable), BorderLayout.CENTER);
        userPanel.add(verifyForm, BorderLayout.SOUTH);

        // Right: Moderate flagged items
        JPanel modPanel = new JPanel(new BorderLayout(8, 8));
        modPanel.setOpaque(false);

        flaggedItemsModel = new DefaultTableModel(
                new Object[]{"Item ID", "Title", "Status", "Flag Reason"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable flaggedTable = new JTable(flaggedItemsModel);
        styleTable(flaggedTable);
        flaggedTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && flaggedTable.getSelectedRow() >= 0) {
                Object id = flaggedItemsModel.getValueAt(flaggedTable.getSelectedRow(), 0);
                if (id != null) {
                    moderateItemIdField.setText(id.toString());
                }
            }
        });

        JPanel modForm = createCardPanel();
        modForm.setLayout(new GridBagLayout());
        GridBagConstraints mg = new GridBagConstraints();
        mg.insets = new Insets(4, 4, 4, 4);
        mg.fill = GridBagConstraints.HORIZONTAL;

        moderateItemIdField = new JTextField(10);
        moderateNoteField = new JTextField(18);
        JButton approveItemBtn = createPrimaryButton("Approve");
        JButton removeItemBtn = createSecondaryButton("Take Down");

        approveItemBtn.addActionListener(e -> handleModerate(true));
        removeItemBtn.addActionListener(e -> handleModerate(false));

        mg.gridx = 0; mg.gridy = 0;
        modForm.add(createFieldLabel("Item ID:"), mg);
        mg.gridx = 1;
        modForm.add(moderateItemIdField, mg);
        mg.gridx = 2;
        modForm.add(createFieldLabel("Note:"), mg);
        mg.gridx = 3;
        modForm.add(moderateNoteField, mg);

        JPanel mBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        mBtns.setOpaque(false);
        mBtns.add(removeItemBtn);
        mBtns.add(approveItemBtn);
        mg.gridx = 0; mg.gridy = 1; mg.gridwidth = 4;
        modForm.add(mBtns, mg);

        modPanel.add(wrapTableInCard("Flagged / Pending Listings", flaggedTable), BorderLayout.CENTER);
        modPanel.add(modForm, BorderLayout.SOUTH);

        panel.add(userPanel);
        panel.add(modPanel);
        return panel;
    }

    private void openLoginDialog() {
        JDialog dialog = new JDialog(frame, "Log In to iBigay", true);
        dialog.setSize(400, 210);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(new EmptyBorder(16, 16, 8, 16));
        JTextField emailField = new JTextField();
        JPasswordField passField = new JPasswordField();

        form.add(createFieldLabel("Email:"));
        form.add(emailField);
        form.add(createFieldLabel("Password:"));
        form.add(passField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton cancelBtn = createSecondaryButton("Cancel");
        JButton loginBtn = createPrimaryButton("Log In");

        cancelBtn.addActionListener(e -> dialog.dispose());
        loginBtn.addActionListener(e -> {
            try {
                User user = authController.login(emailField.getText(), new String(passField.getPassword()));
                dialog.dispose();
                updateSessionUi();
                refreshAllData();
                showInfo("Signed in as " + user.getFullName() + " (" + user.getRole() + ").");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        buttons.add(cancelBtn);
        buttons.add(loginBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void openRegisterDialog() {
        JDialog dialog = new JDialog(frame, "Register Account", true);
        dialog.setSize(460, 420);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 6));
        form.setBorder(new EmptyBorder(14, 16, 8, 16));

        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"DONOR", "REQUESTER", "ORG_PARTNER"});
        roleBox.setFont(FONT_BODY);
        JTextField addressField = new JTextField();
        JTextField orgNameField = new JTextField();
        JTextField orgTypeField = new JTextField();

        form.add(createFieldLabel("Full Name:"));
        form.add(nameField);
        form.add(createFieldLabel("Email:"));
        form.add(emailField);
        form.add(createFieldLabel("Phone (09XXXXXXXXX):"));
        form.add(phoneField);
        form.add(createFieldLabel("Password:"));
        form.add(passField);
        form.add(createFieldLabel("Role:"));
        form.add(roleBox);
        form.add(createFieldLabel("Address:"));
        form.add(addressField);
        form.add(createFieldLabel("Organization Name:"));
        form.add(orgNameField);
        form.add(createFieldLabel("Organization Type:"));
        form.add(orgTypeField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton cancelBtn = createSecondaryButton("Cancel");
        JButton registerBtn = createPrimaryButton("Create Account");

        cancelBtn.addActionListener(e -> dialog.dispose());
        registerBtn.addActionListener(e -> {
            try {
                User created = authController.registerUser(
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        new String(passField.getPassword()),
                        String.valueOf(roleBox.getSelectedItem()),
                        addressField.getText(),
                        orgNameField.getText(),
                        orgTypeField.getText()
                );
                dialog.dispose();
                refreshAllData();
                showInfo("Account registered (" + created.getUserId() + "). Awaiting administrator verification.");
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        buttons.add(cancelBtn);
        buttons.add(registerBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void handleSubmitRequest() {
        try {
            DonationRequest req = requestController.submitRequest(
                    requestItemIdField.getText(),
                    requestReasonArea.getText()
            );
            requestReasonArea.setText("");
            refreshAllData();
            showInfo("Request submitted: " + req.getRequestId() + " (" + req.getStatus() + ")");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCreateListing() {
        try {
            double val = Double.parseDouble(postValueField.getText().trim());
            Item item = itemController.createListing(
                    postCategoryField.getText(),
                    postDriveIdField.getText(),
                    postTitleField.getText(),
                    postDescriptionArea.getText(),
                    String.valueOf(postConditionBox.getSelectedItem()),
                    val,
                    postLocationField.getText(),
                    postPhotoField.getText()
            );
            postTitleField.setText("");
            postDescriptionArea.setText("");
            postValueField.setText("");
            refreshAllData();
            if (item.isFlagged()) {
                showInfo("Listing " + item.getItemId() + " saved with status FLAGGED: " + item.getFlagReason());
            } else {
                showInfo("Listing published with ID " + item.getItemId() + ".");
            }
        } catch (NumberFormatException nfe) {
            showError("Estimated value must be a valid number.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDecideRequest(boolean approve) {
        try {
            DonationRequest updated = requestController.decideRequest(
                    decideRequestIdField.getText(),
                    approve,
                    decideNoteField.getText()
            );
            decideNoteField.setText("");
            refreshAllData();
            showInfo("Request " + updated.getRequestId() + " updated to " + updated.getStatus() + ".");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleProposeSchedule() {
        try {
            PickupSchedule sch = requestController.proposePickupSchedule(
                    scheduleRequestIdField.getText(),
                    scheduleDateTimeField.getText(),
                    scheduleLocationField.getText(),
                    String.valueOf(scheduleMethodBox.getSelectedItem())
            );
            refreshAllData();
            showInfo("Pickup schedule " + sch.getScheduleId() + " saved (" + sch.getStatus() + ").");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleConfirmComplete() {
        try {
            PickupSchedule sch = requestController.confirmScheduleAndComplete(
                    scheduleRequestIdField.getText()
            );
            refreshAllData();
            showInfo("Schedule status: " + sch.getStatus());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCreateDrive() {
        try {
            DonationDrive drive = driveController.createDrive(
                    driveTitleField.getText(),
                    driveDescriptionArea.getText(),
                    driveStartDateField.getText(),
                    driveEndDateField.getText(),
                    driveLocationField.getText()
            );
            driveTitleField.setText("");
            driveDescriptionArea.setText("");
            driveLocationField.setText("");
            refreshAllData();
            showInfo("Donation drive created: " + drive.getDriveId() + " - " + drive.getTitle());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSubmitRating() {
        try {
            Integer scoreObj = (Integer) ratingScoreBox.getSelectedItem();
            int score = scoreObj == null ? 5 : scoreObj;
            Rating r = requestController.submitRating(
                    ratingRequestIdField.getText(),
                    score,
                    ratingCommentField.getText()
            );
            ratingCommentField.setText("");
            refreshAllData();
            showInfo("Rating " + r.getRatingId() + " submitted (" + r.getScore() + "/5).");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleModerate(boolean approve) {
        try {
            Item item = itemController.moderateItem(
                    moderateItemIdField.getText(),
                    approve,
                    moderateNoteField.getText()
            );
            moderateNoteField.setText("");
            refreshAllData();
            showInfo("Listing " + item.getItemId() + " is now " + item.getStatus() + ".");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void updateSessionUi() {
        User current = authController.getCurrentUser();
        if (current == null) {
            sessionStatusLabel.setText("Guest Mode");
            authActionButton.setText("Log In");
            removeOptionalTab("Admin");
        } else {
            long unread = analyticsController.getNotificationsForUser(current.getUserId())
                    .stream().filter(n -> !n.isRead()).count();
            sessionStatusLabel.setText(String.format(
                    "%s | %s | %s | Rating: %.2f | Alerts: %d",
                    current.getFullName(),
                    current.getRole(),
                    current.isVerified() ? "Verified" : "Unverified",
                    current.getAverageRating(),
                    unread
            ));
            authActionButton.setText("Log Out");
            if (current.getRole() == Role.ADMIN) {
                ensureOptionalTab("Admin", adminTabPanel);
            } else {
                removeOptionalTab("Admin");
            }
        }
    }

    private void ensureOptionalTab(String title, Component comp) {
        int idx = tabbedPane.indexOfComponent(comp);
        if (idx == -1) {
            tabbedPane.addTab(title, comp);
        }
    }

    private void removeOptionalTab(String title) {
        Component comp = optionalTabs.get(title);
        if (comp != null) {
            int idx = tabbedPane.indexOfComponent(comp);
            if (idx != -1) {
                tabbedPane.removeTabAt(idx);
            }
        }
    }

    private void refreshAllData() {
        refreshBrowseTable();
        refreshDrivesTable();
        refreshImpactDashboard();

        User current = authController.getCurrentUser();
        if (current != null) {
            refreshMyListings(current.getUserId());
            refreshWorkflowTables(current.getUserId());
            refreshNotificationsTable();
            if (current.getRole() == Role.ADMIN) {
                refreshAdminTables();
            }
        } else {
            myListingsModel.setRowCount(0);
            incomingRequestsModel.setRowCount(0);
            myRequestsModel.setRowCount(0);
            notificationsModel.setRowCount(0);
            unverifiedUsersModel.setRowCount(0);
            flaggedItemsModel.setRowCount(0);
        }
    }

    private void refreshTab(Component tab) {
        if (tab == adminTabPanel && authController.getCurrentUser() != null
                && authController.getCurrentUser().getRole() == Role.ADMIN) {
            refreshAdminTables();
        } else {
            refreshAllData();
        }
    }

    private void refreshBrowseTable() {
        browseTableModel.setRowCount(0);
        try {
            List<Item> items = itemController.searchAvailableItems(
                    searchKeywordField.getText(),
                    searchCategoryField.getText(),
                    searchLocationField.getText(),
                    searchDateFromField.getText()
            );
            for (Item item : items) {
                String posted = item.getPostedAt() != null && item.getPostedAt().length() >= 10
                        ? item.getPostedAt().substring(0, 10)
                        : "";
                browseTableModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getTitle(),
                        item.getCategory(),
                        item.getCondition(),
                        String.format("%.2f", item.getEstimatedValue()),
                        item.getPickupLocation(),
                        posted
                });
            }
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshMyListings(String donorId) {
        myListingsModel.setRowCount(0);
        for (Item item : itemController.getListingsByDonor(donorId)) {
            myListingsModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getTitle(),
                    item.getCategory(),
                    item.getStatus(),
                    String.format("%.2f", item.getEstimatedValue()),
                    item.isFlagged() ? "Yes" : "No"
            });
        }
    }

    private void refreshWorkflowTables(String userId) {
        incomingRequestsModel.setRowCount(0);
        for (DonationRequest r : requestController.getIncomingRequestsForDonor(userId)) {
            incomingRequestsModel.addRow(new Object[]{
                    r.getRequestId(),
                    r.getItemId(),
                    r.getRequesterId(),
                    r.getStatus(),
                    r.getReason(),
                    r.getDecisionNote()
            });
        }

        myRequestsModel.setRowCount(0);
        for (DonationRequest r : requestController.getRequestsByRequester(userId)) {
            String reqDate = r.getRequestedAt() != null && r.getRequestedAt().length() >= 16
                    ? r.getRequestedAt().substring(0, 16).replace('T', ' ')
                    : r.getRequestedAt();
            myRequestsModel.addRow(new Object[]{
                    r.getRequestId(),
                    r.getItemId(),
                    r.getStatus(),
                    r.getDecisionNote(),
                    reqDate
            });
        }
    }

    private void refreshDrivesTable() {
        drivesTableModel.setRowCount(0);
        for (DonationDrive d : driveController.getAllDrives()) {
            drivesTableModel.addRow(new Object[]{
                    d.getDriveId(),
                    d.getTitle(),
                    d.getStartDate(),
                    d.getEndDate(),
                    d.getLocation(),
                    d.getStatus()
            });
        }
    }

    private void refreshNotificationsTable() {
        notificationsModel.setRowCount(0);
        User current = authController.getCurrentUser();
        if (current == null) {
            return;
        }
        for (Notification n : analyticsController.getNotificationsForUser(current.getUserId())) {
            String ts = n.getCreatedAt() != null && n.getCreatedAt().length() >= 16
                    ? n.getCreatedAt().substring(0, 16).replace('T', ' ')
                    : n.getCreatedAt();
            notificationsModel.addRow(new Object[]{
                    n.isRead() ? "Read" : "Unread",
                    ts,
                    n.getMessage()
            });
        }
    }

    private void refreshImpactDashboard() {
        ImpactSummary summary = analyticsController.computeImpactSummary();
        kpiCompletedLabel.setText(String.valueOf(summary.getTotalCompletedDonations()));
        kpiAvailableLabel.setText(String.valueOf(summary.getAvailableListingsCount()));
        kpiDrivesLabel.setText(String.valueOf(summary.getActiveDonationDrivesCount()));
        kpiVerifiedLabel.setText(String.valueOf(summary.getVerifiedUsersCount()));
        kpiValueLabel.setText(String.format("PHP %.2f", summary.getTotalEstimatedValueDiverted()));
    }

    private void refreshAdminTables() {
        unverifiedUsersModel.setRowCount(0);
        for (User u : authController.getUnverifiedUsers()) {
            unverifiedUsersModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getFullName(),
                    u.getRole(),
                    u.getEmail(),
                    u.getAddress()
            });
        }

        flaggedItemsModel.setRowCount(0);
        for (Item item : itemController.getFlaggedOrPendingItems()) {
            flaggedItemsModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getTitle(),
                    item.getStatus(),
                    item.getFlagReason()
            });
        }
    }

    private JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));
        return panel;
    }

    private JPanel wrapTableInCard(String title, JTable table) {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.add(createSectionLabel(title), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE));
        scroll.getViewport().setBackground(Color.WHITE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(26);
        table.setGridColor(new Color(235, 232, 226));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(ACCENT_SECONDARY);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(new Color(242, 240, 235));
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setReorderingAllowed(false);
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SECTION);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(ACCENT_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(ACCENT_SECONDARY);
        btn.setForeground(ACCENT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(184, 201, 192)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(frame, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}