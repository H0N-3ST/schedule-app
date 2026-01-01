import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.RowFilter;
import javax.swing.border.Border;
import javax.swing.text.DefaultFormatter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.prefs.Preferences;
import java.util.Set;
import java.io.BufferedWriter;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class JobCalendarFrame extends JFrame {
    private final JTextField ticketField = new JTextField(8);
    private final JTextField poField = new JTextField(8);
    private final JTextField jobField = new JTextField(16);
    private final JTextField descriptionField = new JTextField(24);
    private final JTextField runTimeField = new JTextField(10);
    private final JTextField startTimeField = new JTextField(8);
    private final JTextField skusField = new JTextField(8);
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"RRNC", "RRWC", "NEW"});
    private final JCheckBox proofCheck = new JCheckBox("Proof");
    private final JCheckBox platesSleevesCheck = new JCheckBox("Plates/Sleeves");
    private final JCheckBox toolingCheck = new JCheckBox("Tooling");
    private final JSpinner proofSentSpinner = new JSpinner(new SpinnerDateModel());
    private final JTextField platesPoField = new JTextField(10);
    private final JTextField toolingPoField = new JTextField(10);
    private final JSpinner approvalDateSpinner = new JSpinner(new SpinnerDateModel());
    private final JTextField standardTurnField = new JTextField(12);
    private final List<Machine> machines = buildMachines();
    private final Map<String, Machine> machineByName = buildMachineMap(machines);
    private final JComboBox<Machine> machineBox = new JComboBox<>();
    private final JSpinner pressDateSpinner = new JSpinner(new SpinnerDateModel());
    private final JSpinner shipDateSpinner = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{
            "Planned", "In Progress", "Ready To Ship", "Shipped"
    });
    private static final int COL_TICKET = 0;
    private static final int COL_PO = 1;
    private static final int COL_JOB = 2;
    private static final int COL_DESCRIPTION = 3;
    private static final int COL_RUN_TIME = 4;
    private static final int COL_APPROVAL_DATE = 5;
    private static final int COL_STANDARD_TURN = 6;
    private static final int COL_MACHINE = 7;
    private static final int COL_PRESS_DATE = 8;
    private static final int COL_START_TIME = 9;
    private static final int COL_SKUS = 10;
    private static final int COL_SKU_DETAILS = 11;
    private static final int COL_CATEGORY = 12;
    private static final int COL_PROOF = 13;
    private static final int COL_PLATES_SLEEVES = 14;
    private static final int COL_TOOLING = 15;
    private static final int COL_PROOF_SENT = 16;
    private static final int COL_PLATES_PO = 17;
    private static final int COL_TOOLING_PO = 18;
    private static final int COL_SHIP = 19;
    private static final int COL_STATUS = 20;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{
                    "TKT#",
                    "PO#",
                    "Customer",
                    "Description",
                    "Run Time",
                    "Approval Date",
                    "Standard Turn Date",
                    "Machine",
                    "Press Date",
                    "Start Time",
                    "SKUs",
                    "SKU Details",
                    "Category",
                    "Proof",
                    "Proof Sent",
                    "Plates/Sleeves",
                    "Plates PO",
                    "Tooling",
                    "Tooling PO",
                    "Ship",
                    "Status"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final DateTimeFormatter localDateFormat = DateTimeFormatter.ISO_LOCAL_DATE;
    private final DateTimeFormatter dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private ScheduleData scheduleData = new ScheduleData();
    private final File csvFile = new File("jobs.csv");
    private final CalendarView monthView = new CalendarView(false, true, true);
    private final CalendarView miniMonthView = new CalendarView(true, false, false);
    private final DayView dayView = new DayView();
    private final WeekView weekView = new WeekView();
    private final CardLayout viewLayout = new CardLayout();
    private final JPanel viewPanel = new JPanel(viewLayout);
    private final CardLayout mainContentLayout = new CardLayout();
    private final JPanel mainContentPanel = new JPanel(mainContentLayout);
    private LocalDate selectedDate = LocalDate.now();
    private JList<Machine> machineList;
    private final Color appBackground = new Color(244, 246, 248);
    private final Color panelBackground = new Color(252, 252, 253);
    private final Color panelElevated = new Color(255, 255, 255);
    private final Color borderColor = new Color(219, 224, 230);
    private final Color accentColor = new Color(34, 111, 109);
    private final Color accentSoft = new Color(216, 234, 231);
    private final Color navBackground = new Color(0, 255, 255);
    private final Color navHover = new Color(0, 220, 220);
    private final Color navActive = new Color(0, 190, 190);
    private final Color topBarLeft = new Color(0, 255, 255);
    private final Color topBarRight = new Color(0, 255, 255);
    private final Color warningColor = new Color(214, 90, 60);
    private final Map<String, Color> machineColors = buildMachineColorMap();
    private JButton activeNavButton;
    private JButton dashboardNavButton;
    private JButton scheduleNavButton;
    private JButton jobsNavButton;
    private JButton machinesNavButton;
    private JButton alertsNavButton;
    private JPanel actionsPanel;
    private JPanel viewSwitchPanel;
    private JTable scheduledTable;
    private JTable unscheduledTable;
    private DefaultListModel<String> upcomingJobsModel;
    private DefaultListModel<String> unscheduledJobsModel;
    private DefaultListModel<String> proofPendingModel;
    private DefaultListModel<String> platesPendingModel;
    private DefaultListModel<String> toolingPendingModel;
    private DefaultListModel<String> alertsModel;
    private DefaultTableModel machineTableModel;
    private JLabel totalJobsValue;
    private JLabel dueSoonValue;
    private JLabel lateJobsValue;
    private JLabel inProgressValue;
    private JLabel readyToShipValue;
    private JLabel shippedValue;
    private JLabel scheduledValue;
    private JLabel unscheduledValue;
    private JLabel machinesDateLabel;
    private JSpinner machinesDateSpinner;
    private JButton undoButton;
    private JButton redoButton;
    private JComboBox<String> statusFilterBox;
    private JSpinner shipFromSpinner;
    private JSpinner shipToSpinner;
    private JTextField customerFilterField;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> scheduledSorter;
    private TableRowSorter<DefaultTableModel> unscheduledSorter;
    private JCheckBox shipFromCheck;
    private JCheckBox shipToCheck;
    private JLabel scheduledCountLabel;
    private JLabel unscheduledCountLabel;
    private List<SkuItem> skuDetails = new ArrayList<>();
    private final Deque<UndoAction> undoStack = new ArrayDeque<>();
    private final Deque<UndoAction> redoStack = new ArrayDeque<>();
    private final Preferences preferences = Preferences.userNodeForPackage(JobCalendarFrame.class);
    private String currentCard;
    private String scheduleView = "MONTH";
    private boolean suspendUndo;
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_SCHEDULE = "SCHEDULE";
    private static final String CARD_JOBS = "JOBS";
    private static final String CARD_MACHINES = "MACHINES";
    private static final String CARD_ALERTS = "ALERTS";
    private final Font baseFont = resolveFont(Font.PLAIN, 12f);
    private final Font titleFont = resolveFont(Font.BOLD, 16f);
    private final Font subtitleFont = resolveFont(Font.PLAIN, 12f);

    public JobCalendarFrame() {
        super("Job Schedule");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 560);
        setLocationRelativeTo(null);

        actionsPanel = buildActionsPanel();
        viewSwitchPanel = buildViewSwitchPanel();

        viewPanel.add(dayView, "DAY");
        viewPanel.add(weekView, "WEEK");
        viewPanel.add(monthView, "MONTH");
        viewLayout.show(viewPanel, "MONTH");

        JPanel navRail = buildNavRail();
        JPanel filterPanel = buildSidebar();
        JPanel topBar = buildTopBar(actionsPanel, viewSwitchPanel);

        JPanel contentPanel = new JPanel(new BorderLayout(12, 12));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contentPanel.add(filterPanel, BorderLayout.WEST);
        contentPanel.add(viewPanel, BorderLayout.CENTER);

        JPanel schedulePanel = new JPanel(new BorderLayout());
        schedulePanel.add(contentPanel, BorderLayout.CENTER);

        mainContentPanel.add(buildDashboardPanel(), CARD_DASHBOARD);
        mainContentPanel.add(schedulePanel, CARD_SCHEDULE);
        mainContentPanel.add(buildJobsPanel(), CARD_JOBS);
        mainContentPanel.add(buildMachinesPanel(), CARD_MACHINES);
        mainContentPanel.add(buildAlertsPanel(), CARD_ALERTS);
        mainContentLayout.show(mainContentPanel, CARD_SCHEDULE);
        currentCard = CARD_SCHEDULE;

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(mainContentPanel, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(navRail, BorderLayout.WEST);
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        applyTheme(topBar, actionsPanel, viewSwitchPanel, filterPanel, viewPanel, navRail, contentPanel, mainPanel);

        configureDateSpinner(approvalDateSpinner);
        configureDateSpinner(pressDateSpinner);
        configureDateSpinner(shipDateSpinner);
        configureDateSpinner(proofSentSpinner);
        machineBox.setModel(new DefaultComboBoxModel<>(buildMachineOptions().toArray(new Machine[0])));
        machineBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                                                          boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Machine) {
                    String name = ((Machine) value).getName();
                    setText(name == null || name.isEmpty() ? "None" : name);
                }
                return this;
            }
        });
        machineBox.setSelectedIndex(0);
        standardTurnField.setEditable(false);
        approvalDateSpinner.addChangeListener(e -> updateStandardTurnDate());
        JFormattedTextField approvalField = getSpinnerField(approvalDateSpinner);
        if (approvalField != null) {
            approvalField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent e) {
                    updateStandardTurnDate();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent e) {
                    updateStandardTurnDate();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent e) {
                    updateStandardTurnDate();
                }
            });
        }
        updateStandardTurnDate();
        loadCsv();
        loadPreferences();
        refreshAllViews();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                savePreferences();
            }
        });
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addField(panel, gbc, row++, "TKT#", ticketField);
        addField(panel, gbc, row++, "PO#", poField);
        addField(panel, gbc, row++, "Customer", jobField);
        addField(panel, gbc, row++, "Description", descriptionField);
        addField(panel, gbc, row++, "Run Time", runTimeField);
        addField(panel, gbc, row++, "Category", categoryBox);
        addCheckboxRow(panel, gbc, row++, "Requirements", proofCheck, platesSleevesCheck, toolingCheck);
        addField(panel, gbc, row++, "Proof Sent", proofSentSpinner);
        addField(panel, gbc, row++, "Plates PO", platesPoField);
        addField(panel, gbc, row++, "Tooling PO", toolingPoField);
        addField(panel, gbc, row++, "Approval Date", approvalDateSpinner);
        addField(panel, gbc, row++, "Standard Turn Date", standardTurnField);
        addField(panel, gbc, row++, "Machine", machineBox);
        addField(panel, gbc, row++, "Press Date", pressDateSpinner);
        addField(panel, gbc, row++, "Start Time", startTimeField);
        addField(panel, gbc, row++, "SKUs", skusField);
        addField(panel, gbc, row++, "Ship", shipDateSpinner);
        addField(panel, gbc, row, "Status", statusBox);

        return panel;
    }

    private JPanel buildActionsPanel() {
        JButton addButton = new RoundedButton("New Job", 14);
        JButton findPressButton = new RoundedButton("Find Press", 14);
        undoButton = new RoundedButton("Undo", 12);
        redoButton = new RoundedButton("Redo", 12);
        JButton printButton = new RoundedButton("Print Schedule", 12);

        addButton.addActionListener(e -> showJobDialog());
        findPressButton.addActionListener(e -> showFindPressDialog());
        undoButton.addActionListener(e -> undo());
        redoButton.addActionListener(e -> redo());
        printButton.addActionListener(e -> printComponent(viewPanel, "Schedule"));

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        panel.add(addButton);
        panel.add(findPressButton);
        panel.add(undoButton);
        panel.add(redoButton);
        panel.add(printButton);
        styleButton(addButton, true);
        styleButton(findPressButton, false);
        styleButton(undoButton, false);
        styleButton(redoButton, false);
        styleButton(printButton, false);
        updateUndoRedoButtons();

        return panel;
    }

    private JPanel buildViewSwitchPanel() {
        JButton dayButton = new RoundedButton("Day", 12);
        JButton weekButton = new RoundedButton("Week", 12);
        JButton monthButton = new RoundedButton("Month", 12);

        dayButton.addActionListener(e -> {
            viewLayout.show(viewPanel, "DAY");
            scheduleView = "DAY";
            dayView.refresh();
        });
        weekButton.addActionListener(e -> {
            viewLayout.show(viewPanel, "WEEK");
            scheduleView = "WEEK";
            weekView.refresh();
        });
        monthButton.addActionListener(e -> {
            viewLayout.show(viewPanel, "MONTH");
            scheduleView = "MONTH";
            monthView.refresh();
        });

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        panel.setOpaque(false);
        panel.add(dayButton);
        panel.add(weekButton);
        panel.add(monthButton);
        styleButton(dayButton, false);
        styleButton(weekButton, false);
        styleButton(monthButton, false);
        return panel;
    }

    private JPanel buildTopBar(JPanel actionsPanel, JPanel viewSwitchPanel) {
        JLabel dateLabel = new JLabel();
        dateLabel.setForeground(Color.BLACK);
        dateLabel.setFont(subtitleFont);
        updateDateTimeLabel(dateLabel);
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> updateDateTimeLabel(dateLabel));
        timer.start();

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        leftPanel.setOpaque(false);
        leftPanel.add(actionsPanel);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        centerPanel.setOpaque(false);
        centerPanel.add(dateLabel);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        rightPanel.setOpaque(false);
        rightPanel.add(viewSwitchPanel);

        JPanel topBar = new GradientPanel(topBarLeft, topBarRight);
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        topBar.add(leftPanel, BorderLayout.WEST);
        topBar.add(centerPanel, BorderLayout.CENTER);
        topBar.add(rightPanel, BorderLayout.EAST);
        return topBar;
    }

    private void updateDateTimeLabel(JLabel label) {
        LocalDateTime now = LocalDateTime.now();
        String text = now.format(DateTimeFormatter.ofPattern("yyyy/MM/dd   HH:mm:ss"));
        label.setText(text);
    }

    private JPanel buildNavRail() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setPreferredSize(new Dimension(104, 0));
        nav.setBackground(navBackground);

        JLabel logo = new JLabel("MF", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(navActive);
        logo.setForeground(Color.BLACK);
        logo.setFont(resolveFont(Font.BOLD, 18f));
        logo.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        nav.add(logo);
        nav.add(Box.createVerticalStrut(12));
        dashboardNavButton = buildNavButton("Dashboard", CARD_DASHBOARD);
        nav.add(dashboardNavButton);
        nav.add(Box.createVerticalStrut(8));
        scheduleNavButton = buildNavButton("Schedule", CARD_SCHEDULE);
        nav.add(scheduleNavButton);
        nav.add(Box.createVerticalStrut(8));
        jobsNavButton = buildNavButton("Jobs", CARD_JOBS);
        nav.add(jobsNavButton);
        nav.add(Box.createVerticalStrut(8));
        machinesNavButton = buildNavButton("Machines", CARD_MACHINES);
        nav.add(machinesNavButton);
        nav.add(Box.createVerticalStrut(8));
        alertsNavButton = buildNavButton("Alerts", CARD_ALERTS);
        nav.add(alertsNavButton);
        nav.add(Box.createVerticalGlue());

        return nav;
    }

    private JButton buildNavButton(String title, String cardName) {
        JButton button = new RoundedButton("<html><center>" + title + "</center></html>", 16);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setForeground(Color.BLACK);
        button.setBackground(navBackground);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        button.setFont(resolveFont(Font.PLAIN, 11f));
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != activeNavButton) {
                    button.setBackground(navHover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != activeNavButton) {
                    button.setBackground(navBackground);
                }
            }
        });
        button.addActionListener(e -> showCard(cardName, button));
        if (CARD_SCHEDULE.equals(cardName)) {
            setActiveNavButton(button);
        }
        return button;
    }

    private void showCard(String cardName, JButton sourceButton) {
        mainContentLayout.show(mainContentPanel, cardName);
        setActiveNavButton(sourceButton);
        currentCard = cardName;
        boolean scheduleVisible = CARD_SCHEDULE.equals(cardName);
        viewSwitchPanel.setVisible(scheduleVisible);
        if (!scheduleVisible) {
            refreshAllViews();
        }
    }

    private void setActiveNavButton(JButton button) {
        if (activeNavButton != null) {
            activeNavButton.setBackground(navBackground);
            activeNavButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        }
        activeNavButton = button;
        if (activeNavButton != null) {
            activeNavButton.setBackground(navActive);
            activeNavButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, accentSoft),
                    BorderFactory.createEmptyBorder(10, 7, 10, 10)
            ));
        }
    }

    private JPanel buildSidebar() {
        machineList = new JList<>(machines.toArray(new Machine[0]));
        machineList.setVisibleRowCount(10);
        machineList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        machineList.setBackground(panelBackground);
        machineList.setSelectionBackground(accentSoft);
        machineList.setSelectionForeground(Color.DARK_GRAY);
        machineList.setFont(resolveFont(Font.PLAIN, 12f));
        machineList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshAllViews();
            }
        });
        JScrollPane machineScroll = new JScrollPane(machineList);
        machineScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        machineScroll.getViewport().setBackground(panelBackground);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        panel.setOpaque(false);

        scheduledCountLabel = new JLabel("Scheduled: 0");
        scheduledCountLabel.setFont(resolveFont(Font.BOLD, 12f));
        scheduledCountLabel.setForeground(new Color(54, 63, 69));
        unscheduledCountLabel = new JLabel("Unscheduled: 0");
        unscheduledCountLabel.setFont(resolveFont(Font.PLAIN, 12f));
        unscheduledCountLabel.setForeground(new Color(91, 99, 105));
        JPanel summaryPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        summaryPanel.setOpaque(false);
        summaryPanel.add(scheduledCountLabel);
        summaryPanel.add(unscheduledCountLabel);

        JPanel machinesSection = new JPanel(new BorderLayout(6, 6));
        machinesSection.setOpaque(false);
        machinesSection.add(buildSectionHeader("Machines"), BorderLayout.NORTH);
        machinesSection.add(machineScroll, BorderLayout.CENTER);
        panel.add(miniMonthView);
        panel.add(Box.createVerticalStrut(8));
        panel.add(summaryPanel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(machinesSection);
        panel.add(Box.createVerticalGlue());
        panel.setPreferredSize(new Dimension(240, 0));
        return panel;
    }

    private JPanel buildSectionHeader(String title) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(resolveFont(Font.BOLD, 13f));
        label.setForeground(new Color(54, 63, 69));
        header.add(label, BorderLayout.WEST);
        return header;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String labelText, Component field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText + ":"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    private void addCheckboxRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JCheckBox... boxes) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(labelText + ":"), gbc);

        JPanel boxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        boxPanel.setOpaque(false);
        for (JCheckBox box : boxes) {
            box.setOpaque(false);
            boxPanel.add(box);
        }
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(boxPanel, gbc);
    }

    private void configureDateSpinner(JSpinner spinner) {
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        JFormattedTextField field = editor.getTextField();
        field.setEditable(true);
        field.setFocusLostBehavior(JFormattedTextField.PERSIST);
        if (field.getFormatter() instanceof DefaultFormatter) {
            ((DefaultFormatter) field.getFormatter()).setAllowsInvalid(true);
        }
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showDatePicker(spinner);
            }
        });
        spinner.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showDatePicker(spinner);
            }
        });
    }

    private String getSpinnerText(JSpinner spinner) {
        JFormattedTextField field = getSpinnerField(spinner);
        return field == null ? "" : field.getText().trim();
    }

    private void setSpinnerText(JSpinner spinner, String text) {
        JFormattedTextField field = getSpinnerField(spinner);
        if (field != null) {
            field.setText(text == null ? "" : text);
        }
    }

    private JFormattedTextField getSpinnerField(JSpinner spinner) {
        if (spinner.getEditor() instanceof JSpinner.DateEditor) {
            return ((JSpinner.DateEditor) spinner.getEditor()).getTextField();
        }
        return null;
    }

    private Date parseDateInput(String text, String label) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return dateFormat.parse(text.trim());
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " must be yyyy-MM-dd.");
        }
    }

    private boolean addJob() {
        return saveJobToRow(null);
    }

    private boolean saveJobToRow(Integer rowIndex) {
        String jobName = jobField.getText().trim();
        if (jobName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        Date approvalDate;
        Date pressDate;
        Date shipDate;
        Date proofSentDate;
        try {
            approvalDate = parseDateInput(getSpinnerText(approvalDateSpinner), "Approval date");
            pressDate = parseDateInput(getSpinnerText(pressDateSpinner), "Press date");
            shipDate = parseDateInput(getSpinnerText(shipDateSpinner), "Ship date");
            proofSentDate = parseDateInput(getSpinnerText(proofSentSpinner), "Proof sent date");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (pressDate != null && shipDate != null && shipDate.before(pressDate)) {
            JOptionPane.showMessageDialog(this, "Ship date must be after press date.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String ticket = ticketField.getText().trim();
        String po = poField.getText().trim();
        String description = descriptionField.getText().trim();
        double runTime = parseRunTime(runTimeField.getText().trim());
        if (runTime <= 0) {
            JOptionPane.showMessageDialog(this, "Run time must be a number greater than 0.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        String startTime = startTimeField.getText().trim();
        LocalTime startTimeValue = parseStartTimeInput(startTime);
        if (!startTime.isEmpty() && startTimeValue == null) {
            return false;
        }
        if (startTime.isEmpty()) {
            startTimeValue = null;
        }
        String skus = skusField.getText().trim();
        Integer skusValue = parseSkus(skus);
        if (skus.isEmpty()) {
            JOptionPane.showMessageDialog(this, "SKUs is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (skusValue == null || skusValue <= 0) {
            JOptionPane.showMessageDialog(this, "SKUs must be a whole number greater than 0.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        Machine machine = (Machine) machineBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String machineName = machine == null ? "" : machine.getName();
        String pressDateValue = pressDate == null ? "" : formatPressDate(pressDate, startTimeValue);
        String skuDetailsValue = encodeSkuDetails(skuDetails);
        String proofSent = proofSentDate == null ? "" : dateFormat.format(proofSentDate);
        String platesPo = platesPoField.getText().trim();
        String toolingPo = toolingPoField.getText().trim();
        if (!proofCheck.isSelected()) {
            proofSent = "";
        }
        if (!platesSleevesCheck.isSelected()) {
            platesPo = "";
        }
        if (!toolingCheck.isSelected()) {
            toolingPo = "";
        }

        Object[] values = new Object[]{
                ticket,
                po,
                jobName,
                description,
                formatHours(runTime),
                approvalDate == null ? "" : dateFormat.format(approvalDate),
                approvalDate == null ? "" : standardTurnField.getText(),
                machineName,
                pressDateValue,
                startTime,
                skus,
                skuDetailsValue,
                toText(categoryBox.getSelectedItem()),
                proofCheck.isSelected() ? "Yes" : "",
                proofSent,
                platesSleevesCheck.isSelected() ? "Yes" : "",
                platesPo,
                toolingCheck.isSelected() ? "Yes" : "",
                toolingPo,
                shipDate == null ? "" : dateFormat.format(shipDate),
                status
        };
        if (rowIndex == null) {
            tableModel.addRow(values);
            int addedIndex = tableModel.getRowCount() - 1;
            pushUndoAction(new UndoAction(ActionType.ADD, addedIndex, null, values));
        } else {
            Object[] before = getRowValues(rowIndex);
            for (int col = 0; col < values.length; col++) {
                tableModel.setValueAt(values[col], rowIndex, col);
            }
            recordUpdate(rowIndex, before, values);
        }

        clearForm();
        refreshAllViews();
        saveCsv();
        return true;
    }

    private void clearForm() {
        ticketField.setText("");
        poField.setText("");
        jobField.setText("");
        descriptionField.setText("");
        runTimeField.setText("");
        startTimeField.setText("");
        skusField.setText("");
        skuDetails = new ArrayList<>();
        categoryBox.setSelectedIndex(0);
        proofCheck.setSelected(false);
        platesSleevesCheck.setSelected(false);
        toolingCheck.setSelected(false);
        setSpinnerText(proofSentSpinner, "");
        platesPoField.setText("");
        toolingPoField.setText("");
        setSpinnerText(approvalDateSpinner, "");
        setSpinnerText(pressDateSpinner, "");
        setSpinnerText(shipDateSpinner, "");
        machineBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        updateStandardTurnDate();
    }

    private void showJobDialog() {
        clearForm();
        JPanel formPanel = buildFormPanel();
        JButton addButton = new RoundedButton("Add Job", 12);
        JButton cancelButton = new RoundedButton("Cancel", 12);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        JDialog dialog = new JDialog(this, "New Job", true);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        addButton.addActionListener(e -> {
            if (addJob()) {
                dialog.dispose();
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void showDayDialog(LocalDate date) {
        List<JobRow> jobs = getFilteredJobs(date);
        if (jobs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No jobs scheduled for " + date + ".", "Schedule", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultListModel<JobRow> listModel = new DefaultListModel<>();
        for (JobRow job : jobs) {
            listModel.addElement(job);
        }

        JList<JobRow> jobList = new JList<>(listModel);
        jobList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(jobList);

        JButton removeButton = new RoundedButton("Remove Selected", 12);
        JButton closeButton = new RoundedButton("Close", 12);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(removeButton);
        buttonPanel.add(closeButton);

        JDialog dialog = new JDialog(this, "Jobs for " + date, true);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(520, 320);
        dialog.setLocationRelativeTo(this);

        jobList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    JobRow selected = jobList.getSelectedValue();
                    if (selected != null) {
                        showJobDetailsDialog(selected.rowIndex);
                    }
                }
            }
        });

        removeButton.addActionListener(e -> {
            JobRow selected = jobList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Select a job to remove.", "Remove", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            removeRowWithUndo(selected.rowIndex);
            refreshAllViews();
            saveCsv();
            dialog.dispose();
        });
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private String buildJobDisplay(int row, double allocatedHours) {
        String ticket = toText(tableModel.getValueAt(row, COL_TICKET));
        String job = toText(tableModel.getValueAt(row, COL_JOB));
        String machine = toText(tableModel.getValueAt(row, COL_MACHINE));
        String shipDate = toText(tableModel.getValueAt(row, COL_SHIP));
        String status = toText(tableModel.getValueAt(row, COL_STATUS));
        return ticket + " - " + job + " (" + machine + ", " + formatHours(allocatedHours)
                + "h, ship " + shipDate + ", " + status + ")";
    }

    private String toText(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private void updateStandardTurnDate() {
        String approvalText = getSpinnerText(approvalDateSpinner);
        if (approvalText.isEmpty()) {
            standardTurnField.setText("");
            return;
        }
        try {
            Date approvalDate = dateFormat.parse(approvalText);
            Date standardTurnDate = addWorkdays(approvalDate, 15);
            standardTurnField.setText(dateFormat.format(standardTurnDate));
        } catch (Exception ex) {
            standardTurnField.setText("");
        }
    }

    private Date addWorkdays(Date start, int workdays) {
        int added = 0;
        Date cursor = start;
        while (added < workdays) {
            cursor = addDays(cursor, 1);
            if (isWorkday(cursor)) {
                added++;
            }
        }
        return cursor;
    }

    private Date addDays(Date base, int days) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(base);
        cal.add(java.util.Calendar.DATE, days);
        return cal.getTime();
    }

    private boolean isWorkday(Date date) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTime(date);
        int dow = cal.get(java.util.Calendar.DAY_OF_WEEK);
        return dow != java.util.Calendar.SATURDAY && dow != java.util.Calendar.SUNDAY;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JobCalendarFrame().setVisible(true));
    }

    private void refreshAllViews() {
        scheduleData = buildSchedule();
        monthView.setMonthStart(selectedDate.withDayOfMonth(1));
        miniMonthView.setMonthStart(selectedDate.withDayOfMonth(1));
        monthView.refresh();
        miniMonthView.refresh();
        dayView.refresh();
        weekView.refresh();
        refreshDashboard();
        refreshScheduleSummary();
        refreshMachinesPanel();
        refreshAlertsPanel();
        applyJobsFilter();
    }

    private void refreshScheduleSummary() {
        if (scheduledCountLabel == null || unscheduledCountLabel == null) {
            return;
        }
        int scheduled = countScheduledRows();
        int unscheduled = countUnscheduledRows();
        scheduledCountLabel.setText("Scheduled: " + scheduled);
        unscheduledCountLabel.setText("Unscheduled: " + unscheduled);
    }

    private class CalendarView extends JPanel {
        private final boolean compact;
        private final boolean showSummaries;
        private final boolean showNav;
        private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        private final JPanel gridPanel = new JPanel(new GridLayout(6, 7, 6, 6));
        private final List<JButton> dayButtons = new ArrayList<>();
        private LocalDate monthStart = LocalDate.now().withDayOfMonth(1);

        CalendarView(boolean compact, boolean showSummaries, boolean showNav) {
            this.compact = compact;
            this.showSummaries = showSummaries;
            this.showNav = showNav;
            setLayout(new BorderLayout(8, 8));
            setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

            JButton prevButton = new RoundedButton("<", 10);
            JButton nextButton = new RoundedButton(">", 10);

            JPanel headerPanel = new JPanel(new BorderLayout(8, 0));
            headerPanel.add(monthLabel, BorderLayout.CENTER);
            headerPanel.setBackground(panelBackground);
            if (showNav) {
                headerPanel.add(prevButton, BorderLayout.WEST);
                headerPanel.add(nextButton, BorderLayout.EAST);
                styleButton(prevButton, false);
                styleButton(nextButton, false);
            }

            JPanel weekdayPanel = new JPanel(new GridLayout(1, 7, 4, 4));
            weekdayPanel.setBackground(panelBackground);
            String[] weekdays = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            for (String day : weekdays) {
                JLabel label = new JLabel(day, SwingConstants.CENTER);
                if (compact) {
                    label.setFont(resolveFont(Font.PLAIN, 10f));
                } else {
                    label.setFont(resolveFont(Font.PLAIN, 11f));
                }
                weekdayPanel.add(label);
            }

            for (int i = 0; i < 42; i++) {
                JButton dayButton = new RoundedButton("", 8);
                if (compact) {
                    dayButton.setMargin(new Insets(1, 1, 1, 1));
                    dayButton.setFont(resolveFont(Font.PLAIN, 10f));
                } else {
                    dayButton.setMargin(new Insets(6, 8, 6, 8));
                    dayButton.setFont(resolveFont(Font.PLAIN, 12f));
                }
                dayButton.setHorizontalAlignment(SwingConstants.LEFT);
                dayButton.setVerticalAlignment(SwingConstants.TOP);
                dayButtons.add(dayButton);
                gridPanel.add(dayButton);
            }

            JPanel centerPanel = new JPanel(new BorderLayout(0, 6));
            centerPanel.setBackground(panelBackground);
            gridPanel.setBackground(panelBackground);
            centerPanel.add(weekdayPanel, BorderLayout.NORTH);
            centerPanel.add(gridPanel, BorderLayout.CENTER);

            add(headerPanel, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);

            if (showNav) {
                prevButton.addActionListener(e -> {
                    monthStart = monthStart.minusMonths(1);
                    selectedDate = monthStart.withDayOfMonth(1);
                    refreshAllViews();
                });
                nextButton.addActionListener(e -> {
                    monthStart = monthStart.plusMonths(1);
                    selectedDate = monthStart.withDayOfMonth(1);
                    refreshAllViews();
                });
            }

            refresh();
        }

        void setMonthStart(LocalDate monthStart) {
            this.monthStart = monthStart;
        }

        void refresh() {
            monthLabel.setText(monthStart.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
            monthLabel.setFont(resolveFont(Font.BOLD, compact ? 11f : 16f));
            YearMonth yearMonth = YearMonth.from(monthStart);
            int daysInMonth = yearMonth.lengthOfMonth();
            int startIndex = monthStart.getDayOfWeek().getValue() % 7;

            Map<LocalDate, Integer> counts = getFilteredCounts();
            LocalDate today = LocalDate.now();

            for (int i = 0; i < dayButtons.size(); i++) {
                JButton button = dayButtons.get(i);
                for (java.awt.event.ActionListener listener : button.getActionListeners()) {
                    button.removeActionListener(listener);
                }

                int dayNumber = i - startIndex + 1;
                if (dayNumber < 1 || dayNumber > daysInMonth) {
                    button.setText("");
                    button.setEnabled(false);
                    button.setBackground(panelBackground);
                    button.setForeground(Color.GRAY);
                    button.setToolTipText(null);
                    button.setBorder(new RoundedBorder(8, borderColor));
                    button.setTransferHandler(null);
                    continue;
                }

                LocalDate date = monthStart.withDayOfMonth(dayNumber);
                button.setTransferHandler(new JobDropHandler(rowIndex -> updateJobPressDate(rowIndex, date)));
                if (showSummaries) {
                    button.setText(buildDayLabel(dayNumber, date));
                    button.setToolTipText(buildDayTooltip(date));
                } else {
                    int count = counts.getOrDefault(date, 0);
                    String label = count > 0 ? dayNumber + " (" + count + ")" : Integer.toString(dayNumber);
                    button.setText(label);
                    button.setToolTipText(null);
                }
                button.setEnabled(true);
                if (date.equals(selectedDate)) {
                    button.setBackground(accentSoft);
                    button.setBorder(new RoundedBorder(8, accentColor));
                    button.setForeground(Color.DARK_GRAY);
                } else if (date.equals(today)) {
                    button.setBackground(new Color(236, 240, 241));
                    button.setBorder(new RoundedBorder(8, borderColor));
                    button.setForeground(Color.DARK_GRAY);
                } else {
                    button.setBackground(panelBackground);
                    button.setBorder(new RoundedBorder(8, borderColor));
                    button.setForeground(Color.DARK_GRAY);
                }
                if (dayHasConflicts(date)) {
                    button.setBorder(new RoundedBorder(8, warningColor));
                }
                button.addActionListener(e -> {
                    selectDate(date);
                    if (showSummaries) {
                        showDayDialog(date);
                    }
                });
            }
        }
    }

    private Map<LocalDate, Integer> getJobCounts() {
        return getFilteredCounts();
    }

    private static class JobRow {
        private final int rowIndex;
        private final String display;
        private final String machineName;
        private final double allocatedHours;
        private final double startHour;

        JobRow(int rowIndex, String display, String machineName, double allocatedHours, double startHour) {
            this.rowIndex = rowIndex;
            this.display = display;
            this.machineName = machineName;
            this.allocatedHours = allocatedHours;
            this.startHour = startHour;
        }

        @Override
        public String toString() {
            return display;
        }
    }

    private ScheduleData buildSchedule() {
        ScheduleData data = new ScheduleData();
        Map<String, Map<LocalDate, Double>> usageByMachine = new HashMap<>();

        int rowCount = tableModel.getRowCount();
        for (int row = 0; row < rowCount; row++) {
            String pressDateValue = toText(tableModel.getValueAt(row, COL_PRESS_DATE));
            String machineName = toText(tableModel.getValueAt(row, COL_MACHINE));
            String runTimeValue = toText(tableModel.getValueAt(row, COL_RUN_TIME));

            if (pressDateValue.isEmpty() || machineName.isEmpty()) {
                continue;
            }

            Machine machine = machineByName.get(machineName);
            if (machine == null) {
                continue;
            }

            LocalDateTime pressDateTime = parsePressDateTime(pressDateValue);
            if (pressDateTime == null) {
                continue;
            }
            LocalDate pressDate = pressDateTime.toLocalDate();
            double pressStartHour = pressDateTime.getHour() + pressDateTime.getMinute() / 60.0;

            double remaining = calculateTotalHours(row);
            if (remaining <= 0) {
                continue;
            }

            Map<LocalDate, Double> usage = usageByMachine.computeIfAbsent(machineName, k -> new HashMap<>());
            LocalDate cursor = pressDate;
            double maxHours = machine.getMaxHoursPerDay();

            while (remaining > 0) {
                double used = usage.getOrDefault(cursor, 0.0);
                double effectiveUsed = used;
                if (cursor.equals(pressDate) && pressStartHour > used) {
                    effectiveUsed = pressStartHour;
                }
                double available = maxHours - effectiveUsed;
                if (available <= 0) {
                    usage.put(cursor, Math.max(used, effectiveUsed));
                    cursor = cursor.plusDays(1);
                    continue;
                }

                double allocated = Math.min(remaining, available);
                usage.put(cursor, effectiveUsed + allocated);
                data.addUsage(machineName, cursor, allocated);
                data.add(cursor, new JobRow(row, buildJobDisplay(row, allocated), machineName, allocated, effectiveUsed));
                remaining -= allocated;

                if (remaining > 0) {
                    cursor = cursor.plusDays(1);
                }
            }
        }

        return data;
    }

    private double parseRunTime(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        String trimmed = value.trim();
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException ex) {
            // Extract first number in strings like "3hr NEW"
            StringBuilder digits = new StringBuilder();
            boolean seenDigit = false;
            for (int i = 0; i < trimmed.length(); i++) {
                char ch = trimmed.charAt(i);
                if ((ch >= '0' && ch <= '9') || (ch == '.' && seenDigit)) {
                    digits.append(ch);
                    seenDigit = true;
                } else if (seenDigit) {
                    break;
                }
            }
            if (digits.length() == 0) {
                return 0;
            }
            try {
                return Double.parseDouble(digits.toString());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
    }

    private Integer parseSkus(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private double calculateTotalHours(int rowIndex) {
        double printTime = parseRunTime(toText(tableModel.getValueAt(rowIndex, COL_RUN_TIME)));
        if (printTime <= 0) {
            return 0;
        }
        int skus = 1;
        Integer skusValue = parseSkus(toText(tableModel.getValueAt(rowIndex, COL_SKUS)));
        if (skusValue != null && skusValue > 0) {
            skus = skusValue;
        }
        double setupHours = 2.0;
        double additionalSkuHours = 1.5;
        return printTime + setupHours + additionalSkuHours * Math.max(0, skus - 1);
    }

    private LocalDateTime parsePressDateTime(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        try {
            return LocalDateTime.parse(trimmed, dateTimeFormat);
        } catch (Exception ex) {
            try {
                return LocalDate.parse(trimmed, localDateFormat).atTime(defaultStartTime());
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    private LocalTime parseStartTimeInput(String value) {
        return parseStartTimeInternal(value, true);
    }

    private LocalTime parseStartTimeQuiet(String value) {
        return parseStartTimeInternal(value, false);
    }

    private LocalTime parseStartTimeInternal(String value, boolean showDialog) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        DateTimeFormatter[] formats = new DateTimeFormatter[]{
                DateTimeFormatter.ofPattern("H:mm"),
                DateTimeFormatter.ofPattern("HH:mm"),
                DateTimeFormatter.ofPattern("H"),
                DateTimeFormatter.ofPattern("HH")
        };
        for (DateTimeFormatter formatter : formats) {
            try {
                return LocalTime.parse(trimmed, formatter);
            } catch (Exception ignored) {
                // Try next format.
            }
        }
        if (showDialog) {
            JOptionPane.showMessageDialog(this, "Start time must be like 8, 08, 8:00, or 08:00.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

    private String formatPressDate(LocalDate date, LocalTime startTime) {
        if (startTime != null) {
            return LocalDateTime.of(date, startTime).format(dateTimeFormat);
        }
        return date.format(localDateFormat);
    }

    private String formatPressDate(Date date, LocalTime startTime) {
        LocalDate localDate = LocalDate.parse(dateFormat.format(date), localDateFormat);
        return formatPressDate(localDate, startTime);
    }

    private String formatStartTime(LocalTime time) {
        return time.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private LocalTime defaultStartTime() {
        return LocalTime.of(8, 0);
    }

    private String encodeSkuDetails(List<SkuItem> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (SkuItem item : items) {
            if (sb.length() > 0) {
                sb.append(";;");
            }
            sb.append(escapeSkuToken(item.sku))
                    .append("|")
                    .append(item.qty)
                    .append("|")
                    .append(escapeSkuToken(item.notes));
        }
        return sb.toString();
    }

    private List<SkuItem> decodeSkuDetails(String value) {
        List<SkuItem> items = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) {
            return items;
        }
        List<String> fields = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaped = false;
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (escaped) {
                current.append(ch);
                escaped = false;
                continue;
            }
            if (ch == '\\') {
                escaped = true;
                continue;
            }
            if (ch == '|') {
                fields.add(current.toString());
                current.setLength(0);
                continue;
            }
            if (ch == ';' && i + 1 < value.length() && value.charAt(i + 1) == ';') {
                fields.add(current.toString());
                current.setLength(0);
                rows.add(fields);
                fields = new ArrayList<>();
                i++;
                continue;
            }
            current.append(ch);
        }
        fields.add(current.toString());
        rows.add(fields);

        for (List<String> row : rows) {
            if (row.isEmpty()) {
                continue;
            }
            String sku = row.size() > 0 ? row.get(0) : "";
            String qtyText = row.size() > 1 ? row.get(1) : "";
            String notes = row.size() > 2 ? row.get(2) : "";
            int qty = parseIntSafe(qtyText);
            if (sku.isEmpty() && qty == 0 && notes.isEmpty()) {
                continue;
            }
            items.add(new SkuItem(sku, qty, notes));
        }
        return items;
    }

    private String escapeSkuToken(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("|", "\\|").replace(";", "\\;");
    }

    private static class SkuItem {
        private final String sku;
        private final int qty;
        private final String notes;

        SkuItem(String sku, int qty, String notes) {
            this.sku = sku == null ? "" : sku;
            this.qty = qty;
            this.notes = notes == null ? "" : notes;
        }
    }

    private String formatHours(double hours) {
        if (hours == Math.floor(hours)) {
            return String.format("%.0f", hours);
        }
        return String.format("%.2f", hours);
    }

    private List<Machine> buildMachines() {
        double maxHours = 8;
        List<Machine> list = new ArrayList<>();
        list.add(new Machine2510(maxHours));
        list.add(new Machine1608(maxHours));
        list.add(new Machine1604(maxHours));
        list.add(new Machine2509(maxHours, 9));
        list.add(new Machine750(maxHours, 7));
        list.add(new Digital1(maxHours, 0));
        list.add(new Digital2(maxHours, 0));
        list.add(new Digital3(maxHours, 0));
        list.add(new Digital4(maxHours, 0));
        list.add(new Digital5(maxHours, 0));
        return list;
    }

    private List<Machine> buildMachineOptions() {
        List<Machine> options = new ArrayList<>();
        options.add(new Machine("", 0, 0) {});
        options.addAll(machines);
        return options;
    }

    private Map<String, Machine> buildMachineMap(List<Machine> machines) {
        Map<String, Machine> map = new HashMap<>();
        for (Machine machine : machines) {
            map.put(machine.getName(), machine);
        }
        return map;
    }

    private static class ScheduleData {
        private final Map<LocalDate, List<JobRow>> jobsByDate = new HashMap<>();
        private final Map<String, Map<LocalDate, Double>> usageByMachine = new HashMap<>();

        private void add(LocalDate date, JobRow jobRow) {
            jobsByDate.computeIfAbsent(date, k -> new ArrayList<>()).add(jobRow);
        }

        private void addUsage(String machineName, LocalDate date, double hours) {
            Map<LocalDate, Double> usage = usageByMachine.computeIfAbsent(machineName, k -> new HashMap<>());
            usage.put(date, usage.getOrDefault(date, 0.0) + hours);
        }
    }

    private void selectDate(LocalDate date) {
        selectedDate = date;
        refreshAllViews();
    }

    private void updateJobForDrop(int rowIndex, String machineName, int hour) {
        updateRowWithUndo(rowIndex, () -> {
            tableModel.setValueAt(machineName, rowIndex, COL_MACHINE);
            LocalTime time = LocalTime.of(hour, 0);
            LocalDateTime dateTime = LocalDateTime.of(selectedDate, time);
            tableModel.setValueAt(dateTime.format(dateTimeFormat), rowIndex, COL_PRESS_DATE);
            tableModel.setValueAt(formatStartTime(time), rowIndex, COL_START_TIME);
        });
    }

    private boolean isMachineSelected(String machineName) {
        if (machineList == null) {
            return true;
        }
        List<Machine> selected = machineList.getSelectedValuesList();
        if (selected.isEmpty()) {
            return true;
        }
        for (Machine machine : selected) {
            if (machine.getName().equals(machineName)) {
                return true;
            }
        }
        return false;
    }

    private List<Machine> getVisibleMachines() {
        if (machineList == null) {
            return machines;
        }
        List<Machine> selected = machineList.getSelectedValuesList();
        return selected.isEmpty() ? machines : selected;
    }

    private List<JobRow> getFilteredJobs(LocalDate date) {
        List<JobRow> jobs = scheduleData.jobsByDate.getOrDefault(date, new ArrayList<>());
        if (jobs.isEmpty()) {
            return jobs;
        }
        List<JobRow> filtered = new ArrayList<>();
        for (JobRow job : jobs) {
            if (isMachineSelected(job.machineName)) {
                filtered.add(job);
            }
        }
        return filtered;
    }

    private List<JobRow> getJobsForDate(LocalDate date) {
        return scheduleData.jobsByDate.getOrDefault(date, new ArrayList<>());
    }

    private List<Machine> getMachinesWithJobs(LocalDate date) {
        List<JobRow> jobs = getJobsForDate(date);
        if (jobs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Machine> result = new ArrayList<>();
        for (JobRow job : jobs) {
            Machine machine = machineByName.get(job.machineName);
            if (machine != null && !result.contains(machine)) {
                result.add(machine);
            }
        }
        return result;
    }

    private boolean isScheduledRow(int rowIndex) {
        String machineName = toText(tableModel.getValueAt(rowIndex, COL_MACHINE));
        if (machineName.isEmpty()) {
            return false;
        }
        String pressValue = toText(tableModel.getValueAt(rowIndex, COL_PRESS_DATE));
        return parsePressDateTime(pressValue) != null;
    }

    private int countScheduledRows() {
        int scheduled = 0;
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (isScheduledRow(row)) {
                scheduled++;
            }
        }
        return scheduled;
    }

    private int countUnscheduledRows() {
        return tableModel.getRowCount() - countScheduledRows();
    }

    private Map<LocalDate, Integer> getFilteredCounts() {
        Map<LocalDate, Integer> counts = new HashMap<>();
        for (Map.Entry<LocalDate, List<JobRow>> entry : scheduleData.jobsByDate.entrySet()) {
            int count = 0;
            for (JobRow job : entry.getValue()) {
                if (isMachineSelected(job.machineName)) {
                    count++;
                }
            }
            if (count > 0) {
                counts.put(entry.getKey(), count);
            }
        }
        return counts;
    }

    private class DayView extends JPanel {
        private static final int HOUR_HEIGHT = 36;
        private static final int TIME_COL_WIDTH = 70;
        private static final int MACHINE_COL_WIDTH = 190;
        private final JLabel dayLabel = new JLabel();
        private final JPanel timeColumnPanel = new JPanel(new GridLayout(24, 1, 0, 0));
        private final JPanel machineColumnsPanel = new JPanel();
        private final JPanel headerPanel = new JPanel(new BorderLayout());
        private final JPanel machineHeaderPanel = new JPanel();
        private final List<MachineTimelinePanel> machineColumns = new ArrayList<>();
        private final JScrollPane scrollPane;
        private List<Machine> visibleMachines = new ArrayList<>();

        DayView() {
            setLayout(new BorderLayout(8, 8));

            JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JButton prevButton = new RoundedButton("<", 10);
            JButton nextButton = new RoundedButton(">", 10);
            styleButton(prevButton, false);
            styleButton(nextButton, false);
            dayLabel.setFont(resolveFont(Font.BOLD, 12f));
            navPanel.setOpaque(false);
            navPanel.add(prevButton);
            navPanel.add(nextButton);
            navPanel.add(dayLabel);

            JPanel body = new JPanel(new BorderLayout());
            body.setBackground(panelBackground);
            body.add(timeColumnPanel, BorderLayout.WEST);
            body.add(machineColumnsPanel, BorderLayout.CENTER);

            scrollPane = new JScrollPane(body);
            scrollPane.setBorder(BorderFactory.createLineBorder(borderColor));
            scrollPane.getViewport().setBackground(panelBackground);
            scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setColumnHeaderView(headerPanel);

            prevButton.addActionListener(e -> {
                selectedDate = selectedDate.minusDays(1);
                refreshAllViews();
            });
            nextButton.addActionListener(e -> {
                selectedDate = selectedDate.plusDays(1);
                refreshAllViews();
            });

            add(navPanel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
        }

        void refresh() {
            timeColumnPanel.removeAll();
            machineColumnsPanel.removeAll();
            machineColumns.clear();
            machineHeaderPanel.removeAll();

            visibleMachines = getMachinesWithJobs(selectedDate);
            if (visibleMachines.isEmpty()) {
                visibleMachines = machines;
            }

            dayLabel.setText(selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d yyyy")));

            for (int h = 0; h < 24; h++) {
                JLabel label = new JLabel(String.format("%02d:00", h), SwingConstants.RIGHT);
                label.setFont(resolveFont(Font.PLAIN, 11f));
                label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
                timeColumnPanel.add(label);
            }
            timeColumnPanel.setPreferredSize(new Dimension(TIME_COL_WIDTH, HOUR_HEIGHT * 24));
            timeColumnPanel.setBackground(panelBackground);

            machineColumnsPanel.setLayout(new GridLayout(1, visibleMachines.size(), 8, 0));
            machineColumnsPanel.setBackground(panelBackground);

            machineHeaderPanel.setLayout(new GridLayout(1, visibleMachines.size(), 8, 0));
            machineHeaderPanel.setBackground(panelBackground);
            for (Machine machine : visibleMachines) {
                JLabel label = new JLabel(machine.getName(), SwingConstants.CENTER);
                label.setFont(resolveFont(Font.BOLD, 12f));
                label.setBorder(BorderFactory.createLineBorder(borderColor));
                label.setOpaque(true);
                label.setBackground(panelBackground);
                machineHeaderPanel.add(label);

                List<JobRow> jobs = getJobsForDate(selectedDate);
                List<JobRow> machineJobs = new ArrayList<>();
                for (JobRow job : jobs) {
                    if (machine.getName().equals(job.machineName)) {
                        machineJobs.add(job);
                    }
                }
                machineJobs.sort((a, b) -> Double.compare(a.startHour, b.startHour));
                MachineTimelinePanel column = new MachineTimelinePanel(machine, machineJobs);
                machineColumns.add(column);
                machineColumnsPanel.add(column);
            }

            int totalWidth = visibleMachines.size() * MACHINE_COL_WIDTH;
            machineColumnsPanel.setPreferredSize(new Dimension(totalWidth, HOUR_HEIGHT * 24));

            JPanel timeHeader = new JPanel(new BorderLayout());
            timeHeader.setPreferredSize(new Dimension(TIME_COL_WIDTH, 34));
            timeHeader.setBackground(panelBackground);
            JLabel timeLabel = new JLabel("Time", SwingConstants.CENTER);
            timeLabel.setFont(resolveFont(Font.BOLD, 12f));
            timeHeader.add(timeLabel, BorderLayout.CENTER);

            headerPanel.removeAll();
            headerPanel.setBackground(panelBackground);
            headerPanel.add(timeHeader, BorderLayout.WEST);
            headerPanel.add(machineHeaderPanel, BorderLayout.CENTER);

            revalidate();
            repaint();
        }

        private class MachineTimelinePanel extends JPanel {
            private final Machine machine;
            private final List<JobRow> jobs;

            MachineTimelinePanel(Machine machine, List<JobRow> jobs) {
                this.machine = machine;
                this.jobs = jobs;
                setLayout(null);
                setBackground(panelBackground);
                setPreferredSize(new Dimension(MACHINE_COL_WIDTH, HOUR_HEIGHT * 24));
                rebuild();
            }

            private void rebuild() {
                removeAll();
                for (JobRow job : jobs) {
                    int y = (int) Math.round(job.startHour * HOUR_HEIGHT);
                    int height = (int) Math.max(14, Math.round(job.allocatedHours * HOUR_HEIGHT));
                    JobBlock block = new JobBlock(job);
                    block.setBounds(6, y + 2, MACHINE_COL_WIDTH - 12, Math.max(14, height - 4));
                    add(block);
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(230, 232, 236));
                for (int h = 0; h <= 24; h++) {
                    int y = h * HOUR_HEIGHT;
                    g.drawLine(0, y, getWidth(), y);
                }
            }
        }

        private class JobBlock extends JPanel {
            private final JobRow job;

            JobBlock(JobRow job) {
                this.job = job;
                setLayout(new BorderLayout());
                setBackground(panelElevated);
                Color border = hasRequirements(job.rowIndex) ? warningColor : JobCalendarFrame.this.borderColor;
                setBorder(BorderFactory.createLineBorder(border));

                JPanel card = buildJobCardPanel(job, getMachineColor(job.machineName), true);
                add(card, BorderLayout.CENTER);

                MouseAdapter adapter = new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 1) {
                            showJobDetailsDialog(job.rowIndex);
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        handleDrop(JobBlock.this, e);
                    }
                };
                addMouseListener(adapter);
                addMouseListenerRecursively(card, adapter);
            }
        }

        private void handleDrop(JobBlock block, MouseEvent e) {
            Point panelPoint = SwingUtilities.convertPoint(block, e.getPoint(), machineColumnsPanel);
            for (int i = 0; i < machineColumns.size(); i++) {
                MachineTimelinePanel column = machineColumns.get(i);
                Rectangle bounds = column.getBounds();
                if (bounds.contains(panelPoint)) {
                    Point columnPoint = SwingUtilities.convertPoint(block, e.getPoint(), column);
                    int dropHour = Math.max(0, Math.min(23, columnPoint.y / HOUR_HEIGHT));
                    Machine target = visibleMachines.get(i);
                    updateJobForDrop(block.job.rowIndex, target.getName(), dropHour);
                    break;
                }
            }
        }
    }

    private class WeekView extends JPanel {
        private final JLabel weekLabel = new JLabel();
        private final JPanel header = new JPanel(new GridLayout(1, 7, 4, 4));
        private final JPanel grid = new JPanel(new GridLayout(1, 7, 4, 4));

        WeekView() {
            setLayout(new BorderLayout(8, 8));
            JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JButton prevButton = new RoundedButton("<", 10);
            JButton nextButton = new RoundedButton(">", 10);
            styleButton(prevButton, false);
            styleButton(nextButton, false);
            weekLabel.setFont(resolveFont(Font.BOLD, 12f));
            navPanel.setOpaque(false);
            navPanel.add(prevButton);
            navPanel.add(nextButton);
            navPanel.add(weekLabel);

            JPanel top = new JPanel(new BorderLayout(0, 6));
            top.setOpaque(false);
            top.add(navPanel, BorderLayout.NORTH);
            top.add(header, BorderLayout.SOUTH);
            header.setBackground(panelBackground);
            grid.setBackground(panelBackground);
            add(top, BorderLayout.NORTH);
            add(new JScrollPane(grid), BorderLayout.CENTER);

            prevButton.addActionListener(e -> {
                selectedDate = selectedDate.minusWeeks(1);
                refreshAllViews();
            });
            nextButton.addActionListener(e -> {
                selectedDate = selectedDate.plusWeeks(1);
                refreshAllViews();
            });
        }

        void refresh() {
            header.removeAll();
            grid.removeAll();

            LocalDate weekStart = selectedDate.minusDays(selectedDate.getDayOfWeek().getValue() % 7);
            LocalDate weekEnd = weekStart.plusDays(6);
            weekLabel.setText(weekStart.format(DateTimeFormatter.ofPattern("MMM d")) + " - "
                    + weekEnd.format(DateTimeFormatter.ofPattern("MMM d yyyy")));
            for (int i = 0; i < 7; i++) {
                LocalDate date = weekStart.plusDays(i);
                JLabel label = new JLabel(date.getDayOfWeek().toString().substring(0, 3) + " " + date);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(resolveFont(Font.BOLD, 12f));
                header.add(label);

                JPanel dayPanel = new JPanel();
                dayPanel.setLayout(new BoxLayout(dayPanel, BoxLayout.Y_AXIS));
                dayPanel.setBorder(BorderFactory.createLineBorder(borderColor));
                dayPanel.setBackground(panelBackground);
                dayPanel.setTransferHandler(new JobDropHandler(rowIndex -> updateJobPressDate(rowIndex, date)));
                List<JobRow> jobs = getJobsForDate(date);
                if (dayHasConflicts(date)) {
                    dayPanel.setBorder(BorderFactory.createLineBorder(warningColor));
                }
                if (jobs.isEmpty()) {
                    JLabel empty = new JLabel("No jobs");
                    empty.setFont(resolveFont(Font.PLAIN, 11f));
                    dayPanel.add(empty);
                } else {
                    for (JobRow job : jobs) {
                        dayPanel.add(createJobCardRow(job, false));
                        dayPanel.add(Box.createVerticalStrut(8));
                    }
                }
                grid.add(dayPanel);
            }

            header.revalidate();
            header.repaint();
            grid.revalidate();
            grid.repaint();
        }
    }

    private void showFindPressDialog() {
        JTextField cylinderField = new JTextField(8);
        JTextField stationsField = new JTextField(6);
        JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
        JTextField hoursField = new JTextField(6);

        configureDateSpinner(dateSpinner);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addField(form, gbc, row++, "Cylinder Size (optional)", cylinderField);
        addField(form, gbc, row++, "Stations Needed", stationsField);
        addField(form, gbc, row++, "Date (optional)", dateSpinner);
        addField(form, gbc, row++, "Hours Needed (optional)", hoursField);

        JButton searchButton = new RoundedButton("Search", 12);
        JButton closeButton = new RoundedButton("Close", 12);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(searchButton);
        buttonPanel.add(closeButton);

        JDialog dialog = new JDialog(this, "Find Available Press", true);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        searchButton.addActionListener(e -> {
            String stationsText = stationsField.getText().trim();
            int stationsNeeded = parseIntSafe(stationsText);
            if (stationsNeeded <= 0) {
                JOptionPane.showMessageDialog(dialog, "Stations needed must be a number greater than 0.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Integer cylinderSize = parseIntNullable(cylinderField.getText().trim());
            Double hoursNeeded = parseDoubleNullable(hoursField.getText().trim());
            LocalDate date = null;
            if (!hoursField.getText().trim().isEmpty()) {
                Date selected = (Date) dateSpinner.getValue();
                date = LocalDate.parse(dateFormat.format(selected), localDateFormat);
            }

            List<String> matches = findAvailablePresses(stationsNeeded, cylinderSize, date, hoursNeeded);
            if (matches.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "No available presses found.", "Search Results", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(dialog, String.join("\n", matches), "Available Presses", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private List<String> findAvailablePresses(int stationsNeeded, Integer cylinderSize, LocalDate date, Double hoursNeeded) {
        List<String> matches = new ArrayList<>();
        for (Machine machine : machines) {
            if (machine.getStations() < stationsNeeded) {
                continue;
            }
            if (cylinderSize != null) {
                if (!(machine instanceof FlexoMachine)) {
                    continue;
                }
                FlexoMachine flexo = (FlexoMachine) machine;
                if (!flexo.getAniloxInventory().containsKey(cylinderSize)) {
                    continue;
                }
            }
            if (date != null && hoursNeeded != null && hoursNeeded > 0) {
                double used = scheduleData.usageByMachine
                        .getOrDefault(machine.getName(), new HashMap<>())
                        .getOrDefault(date, 0.0);
                double available = machine.getMaxHoursPerDay() - used;
                if (available < hoursNeeded) {
                    continue;
                }
            }
            matches.add(machine.getName());
        }
        return matches;
    }

    private int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Integer parseIntNullable(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Double parseDoubleNullable(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String buildDayLabel(int dayNumber, LocalDate date) {
        List<JobRow> jobs = scheduleData.jobsByDate.get(date);
        if (jobs == null || jobs.isEmpty()) {
            return Integer.toString(dayNumber);
        }

        StringBuilder html = new StringBuilder("<html><b>")
                .append(dayNumber)
                .append("</b><br><table cellspacing='0' cellpadding='0'>");
        int shown = Math.min(2, jobs.size());
            for (int i = 0; i < shown; i++) {
                String line = buildDaySummary(jobs.get(i));
                html.append(line);
            }
        if (jobs.size() > shown) {
            html.append("<tr><td colspan='2' style='padding-top:2px;'>+")
                    .append(jobs.size() - shown)
                    .append(" more</td></tr>");
        }
        html.append("</table></html>");
        return html.toString();
    }

    private String buildDayTooltip(LocalDate date) {
        List<JobRow> jobs = scheduleData.jobsByDate.get(date);
        if (jobs == null || jobs.isEmpty()) {
            return null;
        }
        StringBuilder html = new StringBuilder("<html>");
        for (JobRow job : jobs) {
            html.append(job.display).append("<br>");
        }
        html.append("</html>");
        return html.toString();
    }

    private String buildDaySummary(JobRow job) {
        String ticket = toText(tableModel.getValueAt(job.rowIndex, COL_TICKET));
        String title = toText(tableModel.getValueAt(job.rowIndex, COL_JOB));
        String name = ticket.isEmpty() ? title : ticket + " " + title;
        String summary = shorten(name, 18) + " " + formatHours(job.allocatedHours) + "h";
        String color = hasRequirements(job.rowIndex) ? toHex(warningColor) : toHex(getMachineColor(job.machineName));
        return "<tr><td width='6' height='12' bgcolor='" + color + "'></td><td style='padding-left:6px;'>"
                + shorten(summary, 28) + "</td></tr>";
    }

    private String shorten(String value, int max) {
        if (value == null) {
            return "";
        }
        if (value.length() <= max) {
            return value;
        }
        if (max <= 3) {
            return value.substring(0, max);
        }
        return value.substring(0, max - 3) + "...";
    }

    private JPanel createJobCardRow(JobRow job, boolean compact) {
        JPanel card = buildJobCardPanel(job, getMachineColor(job.machineName), compact);
        card.setToolTipText(job.display);
        card.putClientProperty("rowIndex", job.rowIndex);
        card.setTransferHandler(new JobRowTransferHandler(job.rowIndex));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, compact ? 70 : 90));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                JComponent comp = (JComponent) e.getSource();
                TransferHandler handler = comp.getTransferHandler();
                if (handler != null) {
                    handler.exportAsDrag(comp, e, TransferHandler.MOVE);
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    showJobDetailsDialog(job.rowIndex);
                }
            }
        };
        card.addMouseListener(adapter);
        addMouseListenerRecursively(card, adapter);
        return card;
    }

    private void addMouseListenerRecursively(Component component, MouseAdapter adapter) {
        component.addMouseListener(adapter);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                addMouseListenerRecursively(child, adapter);
            }
        }
    }

    private Color getMachineColor(String machineName) {
        String key = machineName == null ? "" : machineName;
        Color color = machineColors.get(key);
        return color == null ? accentColor : color;
    }

    private Color getTextColorForBackground(Color color) {
        int brightness = (int) (color.getRed() * 0.299 + color.getGreen() * 0.587 + color.getBlue() * 0.114);
        return brightness < 140 ? Color.WHITE : Color.DARK_GRAY;
    }

    private String toHex(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    private Map<String, Color> buildMachineColorMap() {
        Map<String, Color> map = new HashMap<>();
        map.put("2510", new Color(255, 44, 84));
        map.put("1608", new Color(85, 216, 42));
        map.put("1604", new Color(25, 174, 249));
        map.put("2509", new Color(19, 26, 255));
        map.put("750", new Color(253, 131, 9));
        map.put("Digital 1", new Color(208, 222, 255));
        map.put("Digital 2", new Color(245, 240, 64));
        map.put("Digital 3", new Color(37, 207, 195));
        map.put("Digital 4", new Color(0, 0, 0));
        map.put("Digital 5", new Color(181, 145, 223));
        return map;
    }

    private JPanel buildJobCardPanel(JobRow job, Color accent, boolean compact) {
        String ticket = toText(tableModel.getValueAt(job.rowIndex, COL_TICKET));
        String customer = toText(tableModel.getValueAt(job.rowIndex, COL_JOB));
        String description = toText(tableModel.getValueAt(job.rowIndex, COL_DESCRIPTION));
        String category = toText(tableModel.getValueAt(job.rowIndex, COL_CATEGORY));
        String skus = toText(tableModel.getValueAt(job.rowIndex, COL_SKUS));

        String ticketText = ticket.isEmpty() ? "No Ticket" : ticket;
        String typeText = category.isEmpty() ? "-" : category;
        String skusText = skus.isEmpty() ? "-" : skus;
        int maxLen = compact ? 18 : 26;

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(panelElevated);
        Color border = hasRequirements(job.rowIndex) ? warningColor : borderColor;
        card.setBorder(BorderFactory.createLineBorder(border));

        JLabel header = new JLabel(ticketText);
        header.setOpaque(true);
        header.setBackground(accent);
        header.setForeground(getTextColorForBackground(accent));
        header.setFont(resolveFont(Font.BOLD, compact ? 10f : 12f));
        header.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        card.add(header, BorderLayout.NORTH);

        StringBuilder bodyText = new StringBuilder("<html>")
                .append("Customer: ").append(shorten(customer, maxLen)).append("<br>")
                .append("Description: ").append(shorten(description, maxLen)).append("<br>")
                .append("Type: ").append(typeText).append("<br>")
                .append("SKUs: ").append(skusText)
                .append("</html>");
        JLabel body = new JLabel(bodyText.toString());
        body.setFont(resolveFont(Font.PLAIN, compact ? 9f : 10f));
        body.setForeground(new Color(45, 52, 58));
        body.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        card.add(body, BorderLayout.CENTER);

        return card;
    }

    private void updateRowWithUndo(int rowIndex, Runnable updater) {
        Object[] before = getRowValues(rowIndex);
        updater.run();
        Object[] after = getRowValues(rowIndex);
        recordUpdate(rowIndex, before, after);
        saveCsv();
        refreshAllViews();
    }

    private void updateJobPressDate(int rowIndex, LocalDate date) {
        updateRowWithUndo(rowIndex, () -> {
            String startTime = toText(tableModel.getValueAt(rowIndex, COL_START_TIME));
            LocalTime startTimeValue = parseStartTimeQuiet(startTime);
            tableModel.setValueAt(formatPressDate(date, startTimeValue), rowIndex, COL_PRESS_DATE);
        });
    }

    private void removeRowWithUndo(int rowIndex) {
        Object[] values = getRowValues(rowIndex);
        tableModel.removeRow(rowIndex);
        if (!suspendUndo) {
            pushUndoAction(new UndoAction(ActionType.REMOVE, rowIndex, values, null));
        }
        updateUndoRedoButtons();
    }

    private Object[] getRowValues(int rowIndex) {
        int columns = tableModel.getColumnCount();
        Object[] values = new Object[columns];
        for (int col = 0; col < columns; col++) {
            values[col] = tableModel.getValueAt(rowIndex, col);
        }
        return values;
    }

    private void setRowValues(int rowIndex, Object[] values) {
        for (int col = 0; col < values.length; col++) {
            tableModel.setValueAt(values[col], rowIndex, col);
        }
    }

    private void insertRowAt(int rowIndex, Object[] values) {
        int index = Math.min(rowIndex, tableModel.getRowCount());
        tableModel.insertRow(index, values);
    }

    private void recordUpdate(int rowIndex, Object[] before, Object[] after) {
        if (suspendUndo || rowsEqual(before, after)) {
            return;
        }
        pushUndoAction(new UndoAction(ActionType.UPDATE, rowIndex, before, after));
    }

    private boolean rowsEqual(Object[] left, Object[] right) {
        if (left == null || right == null || left.length != right.length) {
            return false;
        }
        for (int i = 0; i < left.length; i++) {
            if (!Objects.equals(left[i], right[i])) {
                return false;
            }
        }
        return true;
    }

    private void pushUndoAction(UndoAction action) {
        if (suspendUndo) {
            return;
        }
        undoStack.push(action);
        redoStack.clear();
        updateUndoRedoButtons();
    }

    private void undo() {
        if (undoStack.isEmpty()) {
            return;
        }
        UndoAction action = undoStack.pop();
        suspendUndo = true;
        switch (action.type) {
            case ADD:
                if (action.rowIndex >= 0 && action.rowIndex < tableModel.getRowCount()) {
                    tableModel.removeRow(action.rowIndex);
                }
                break;
            case REMOVE:
                insertRowAt(action.rowIndex, action.before);
                break;
            case UPDATE:
                setRowValues(action.rowIndex, action.before);
                break;
            default:
                break;
        }
        suspendUndo = false;
        redoStack.push(action);
        updateUndoRedoButtons();
        saveCsv();
        refreshAllViews();
    }

    private void redo() {
        if (redoStack.isEmpty()) {
            return;
        }
        UndoAction action = redoStack.pop();
        suspendUndo = true;
        switch (action.type) {
            case ADD:
                insertRowAt(action.rowIndex, action.after);
                break;
            case REMOVE:
                if (action.rowIndex >= 0 && action.rowIndex < tableModel.getRowCount()) {
                    tableModel.removeRow(action.rowIndex);
                }
                break;
            case UPDATE:
                setRowValues(action.rowIndex, action.after);
                break;
            default:
                break;
        }
        suspendUndo = false;
        undoStack.push(action);
        updateUndoRedoButtons();
        saveCsv();
        refreshAllViews();
    }

    private void updateUndoRedoButtons() {
        if (undoButton != null) {
            undoButton.setEnabled(!undoStack.isEmpty());
        }
        if (redoButton != null) {
            redoButton.setEnabled(!redoStack.isEmpty());
        }
    }

    private boolean dayHasConflicts(LocalDate date) {
        for (Machine machine : machines) {
            double used = scheduleData.usageByMachine
                    .getOrDefault(machine.getName(), new HashMap<>())
                    .getOrDefault(date, 0.0);
            if (used > machine.getMaxHoursPerDay()) {
                return true;
            }
        }
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            LocalDate press = parseLocalDateFromPressCell(toText(tableModel.getValueAt(row, COL_PRESS_DATE)));
            if (press == null || !press.equals(date)) {
                continue;
            }
            String machineName = toText(tableModel.getValueAt(row, COL_MACHINE));
            if (machineName.isEmpty()) {
                return true;
            }
            LocalDate ship = parseLocalDateCell(toText(tableModel.getValueAt(row, COL_SHIP)));
            if (ship != null && ship.isBefore(press)) {
                return true;
            }
        }
        return false;
    }

    private void applyJobsFilter() {
        if (scheduledSorter == null || unscheduledSorter == null) {
            return;
        }
        scheduledSorter.setRowFilter(buildJobsRowFilter(true));
        unscheduledSorter.setRowFilter(buildJobsRowFilter(false));
    }

    private RowFilter<DefaultTableModel, Integer> buildJobsRowFilter(boolean scheduledBucket) {
        String searchText = searchField == null ? "" : searchField.getText().trim().toLowerCase();
        String customerText = customerFilterField == null ? "" : customerFilterField.getText().trim().toLowerCase();
        String statusText = statusFilterBox == null ? "" : statusFilterBox.getSelectedItem().toString();

        LocalDate shipFromValue = null;
        LocalDate shipToValue = null;
        if (shipFromCheck != null && shipFromCheck.isSelected()) {
            Date value = (Date) shipFromSpinner.getValue();
            shipFromValue = LocalDate.parse(dateFormat.format(value), localDateFormat);
        }
        if (shipToCheck != null && shipToCheck.isSelected()) {
            Date value = (Date) shipToSpinner.getValue();
            shipToValue = LocalDate.parse(dateFormat.format(value), localDateFormat);
        }
        final LocalDate shipFrom = shipFromValue;
        final LocalDate shipTo = shipToValue;

        return new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                int row = entry.getIdentifier();
                if (scheduledBucket != isScheduledRow(row)) {
                    return false;
                }
                if (!searchText.isEmpty()) {
                    boolean match = false;
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        String value = toText(entry.getValue(col)).toLowerCase();
                        if (value.contains(searchText)) {
                            match = true;
                            break;
                        }
                    }
                    if (!match) {
                        return false;
                    }
                }
                if (!customerText.isEmpty()) {
                    String job = toText(entry.getValue(COL_JOB)).toLowerCase();
                    String description = toText(entry.getValue(COL_DESCRIPTION)).toLowerCase();
                    String po = toText(entry.getValue(COL_PO)).toLowerCase();
                    if (!job.contains(customerText) && !description.contains(customerText) && !po.contains(customerText)) {
                        return false;
                    }
                }
                if (!"All Statuses".equals(statusText)) {
                    String status = toText(entry.getValue(COL_STATUS));
                    if (!statusText.equalsIgnoreCase(status)) {
                        return false;
                    }
                }
                if (shipFrom != null || shipTo != null) {
                    LocalDate ship = parseLocalDateCell(toText(entry.getValue(COL_SHIP)));
                    if (ship == null) {
                        return false;
                    }
                    if (shipFrom != null && ship.isBefore(shipFrom)) {
                        return false;
                    }
                    if (shipTo != null && ship.isAfter(shipTo)) {
                        return false;
                    }
                }
                return true;
            }
        };
    }

    private void exportJobs() {
        if (scheduledTable == null || unscheduledTable == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("jobs_export.csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            int columnCount = tableModel.getColumnCount();
            for (int col = 0; col < columnCount; col++) {
                if (col > 0) {
                    writer.write(",");
                }
                writer.write(csvEscape(tableModel.getColumnName(col)));
            }
            writer.newLine();

            Set<Integer> exportedRows = new HashSet<>();
            for (int viewRow = 0; viewRow < scheduledTable.getRowCount(); viewRow++) {
                int modelRow = scheduledTable.convertRowIndexToModel(viewRow);
                if (exportedRows.add(modelRow)) {
                    writeRow(writer, modelRow, columnCount);
                }
            }
            for (int viewRow = 0; viewRow < unscheduledTable.getRowCount(); viewRow++) {
                int modelRow = unscheduledTable.convertRowIndexToModel(viewRow);
                if (exportedRows.add(modelRow)) {
                    writeRow(writer, modelRow, columnCount);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to export CSV: " + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void writeRow(BufferedWriter writer, int modelRow, int columnCount) throws IOException {
        for (int col = 0; col < columnCount; col++) {
            if (col > 0) {
                writer.write(",");
            }
            Object value = tableModel.getValueAt(modelRow, col);
            writer.write(csvEscape(value == null ? "" : value.toString()));
        }
        writer.newLine();
    }

    private void printComponent(Component component, String jobName) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(jobName);
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return java.awt.print.Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics;
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            double scaleX = pageFormat.getImageableWidth() / component.getWidth();
            double scaleY = pageFormat.getImageableHeight() / component.getHeight();
            double scale = Math.min(scaleX, scaleY);
            g2.scale(scale, scale);
            component.printAll(g2);
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage(),
                        "Print Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadPreferences() {
        int width = preferences.getInt("window.w", -1);
        int height = preferences.getInt("window.h", -1);
        int x = preferences.getInt("window.x", -1);
        int y = preferences.getInt("window.y", -1);
        if (width > 0 && height > 0) {
            setSize(width, height);
        }
        if (x >= 0 && y >= 0) {
            setLocation(x, y);
        }

        scheduleView = preferences.get("schedule.view", scheduleView);
        viewLayout.show(viewPanel, scheduleView);
        if ("DAY".equals(scheduleView)) {
            dayView.refresh();
        } else if ("WEEK".equals(scheduleView)) {
            weekView.refresh();
        } else {
            monthView.refresh();
        }

        String card = preferences.get("nav.card", CARD_SCHEDULE);
        JButton button = getNavButtonForCard(card);
        if (button != null) {
            showCard(card, button);
        }

        if (machineList != null) {
            String saved = preferences.get("machines.selected", "");
            if (!saved.isEmpty()) {
                List<Integer> indices = new ArrayList<>();
                for (int i = 0; i < machines.size(); i++) {
                    String name = machines.get(i).getName();
                    for (String token : saved.split("\\|")) {
                        if (name.equals(token)) {
                            indices.add(i);
                            break;
                        }
                    }
                }
                int[] idx = indices.stream().mapToInt(Integer::intValue).toArray();
                machineList.setSelectedIndices(idx);
            }
        }

        if (statusFilterBox != null) {
            String status = preferences.get("filter.status", "All Statuses");
            statusFilterBox.setSelectedItem(status);
        }
        if (searchField != null) {
            searchField.setText(preferences.get("filter.search", ""));
        }
        if (customerFilterField != null) {
            customerFilterField.setText(preferences.get("filter.customer", ""));
        }
        if (shipFromCheck != null) {
            shipFromCheck.setSelected(preferences.getBoolean("filter.shipFrom.enabled", false));
            long from = preferences.getLong("filter.shipFrom.value", -1);
            if (from > 0) {
                shipFromSpinner.setValue(new Date(from));
            }
        }
        if (shipToCheck != null) {
            shipToCheck.setSelected(preferences.getBoolean("filter.shipTo.enabled", false));
            long to = preferences.getLong("filter.shipTo.value", -1);
            if (to > 0) {
                shipToSpinner.setValue(new Date(to));
            }
        }

        applyJobsFilter();
    }

    private void savePreferences() {
        preferences.putInt("window.w", getWidth());
        preferences.putInt("window.h", getHeight());
        preferences.putInt("window.x", getX());
        preferences.putInt("window.y", getY());
        preferences.put("nav.card", currentCard == null ? CARD_SCHEDULE : currentCard);
        preferences.put("schedule.view", scheduleView == null ? "MONTH" : scheduleView);

        if (machineList != null) {
            List<Machine> selected = machineList.getSelectedValuesList();
            StringBuilder value = new StringBuilder();
            for (int i = 0; i < selected.size(); i++) {
                if (i > 0) {
                    value.append("|");
                }
                value.append(selected.get(i).getName());
            }
            preferences.put("machines.selected", value.toString());
        }

        if (statusFilterBox != null) {
            preferences.put("filter.status", statusFilterBox.getSelectedItem().toString());
        }
        if (searchField != null) {
            preferences.put("filter.search", searchField.getText().trim());
        }
        if (customerFilterField != null) {
            preferences.put("filter.customer", customerFilterField.getText().trim());
        }
        if (shipFromCheck != null) {
            preferences.putBoolean("filter.shipFrom.enabled", shipFromCheck.isSelected());
            preferences.putLong("filter.shipFrom.value", ((Date) shipFromSpinner.getValue()).getTime());
        }
        if (shipToCheck != null) {
            preferences.putBoolean("filter.shipTo.enabled", shipToCheck.isSelected());
            preferences.putLong("filter.shipTo.value", ((Date) shipToSpinner.getValue()).getTime());
        }
    }

    private JButton getNavButtonForCard(String card) {
        if (CARD_DASHBOARD.equals(card)) {
            return dashboardNavButton;
        }
        if (CARD_SCHEDULE.equals(card)) {
            return scheduleNavButton;
        }
        if (CARD_JOBS.equals(card)) {
            return jobsNavButton;
        }
        if (CARD_MACHINES.equals(card)) {
            return machinesNavButton;
        }
        if (CARD_ALERTS.equals(card)) {
            return alertsNavButton;
        }
        return scheduleNavButton;
    }

    private void showDatePicker(JSpinner spinner) {
        Date value = (Date) spinner.getValue();
        LocalDate selected = LocalDate.parse(dateFormat.format(value), localDateFormat);
        DatePickerPopup popup = new DatePickerPopup(selected, date -> {
            spinner.setValue(java.sql.Date.valueOf(date));
        });
        popup.showRelativeTo(spinner);
    }

    private Font resolveFont(int style, float size) {
        String[] candidates = {"Avenir Next", "Segoe UI", "Helvetica Neue", "SansSerif"};
        for (String name : candidates) {
            Font font = new Font(name, style, Math.round(size));
            if (font.getFamily().equals(name)) {
                return font.deriveFont(style, size);
            }
        }
        return new Font("SansSerif", style, Math.round(size));
    }

    private void applyFontRecursively(Component component, Font font) {
        if (component == null || font == null) {
            return;
        }
        Font current = component.getFont();
        if (current == null || (("Dialog".equals(current.getFamily()) || "SansSerif".equals(current.getFamily()))
                && current.getStyle() == Font.PLAIN)) {
            component.setFont(font);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyFontRecursively(child, font);
            }
        }
    }

    private enum ActionType {
        ADD,
        REMOVE,
        UPDATE
    }

    private static class UndoAction {
        private final ActionType type;
        private final int rowIndex;
        private final Object[] before;
        private final Object[] after;

        UndoAction(ActionType type, int rowIndex, Object[] before, Object[] after) {
            this.type = type;
            this.rowIndex = rowIndex;
            this.before = before;
            this.after = after;
        }
    }

    private static class RoundedButton extends JButton {
        private final int radius;

        RoundedButton(String text) {
            this(text, 12);
        }

        RoundedButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Border border = getBorder();
            if (border != null) {
                border.paintBorder(this, g, 0, 0, getWidth(), getHeight());
            }
        }
    }

    private class JobRowTransferHandler extends TransferHandler {
        private final int rowIndex;

        JobRowTransferHandler(int rowIndex) {
            this.rowIndex = rowIndex;
        }

        @Override
        public int getSourceActions(JComponent c) {
            return MOVE;
        }

        @Override
        protected Transferable createTransferable(JComponent c) {
            return new StringSelection(Integer.toString(rowIndex));
        }
    }

    private class JobDropHandler extends TransferHandler {
        private final java.util.function.Consumer<Integer> onDrop;

        JobDropHandler(java.util.function.Consumer<Integer> onDrop) {
            this.onDrop = onDrop;
        }

        @Override
        public boolean canImport(TransferSupport support) {
            return support.isDataFlavorSupported(DataFlavor.stringFlavor);
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }
            try {
                String data = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                int rowIndex = Integer.parseInt(data.trim());
                onDrop.accept(rowIndex);
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }

    private class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            String status = value == null ? "" : value.toString();
            Color bg = panelElevated;
            Color fg = new Color(45, 52, 58);
            if ("Planned".equalsIgnoreCase(status)) {
                bg = new Color(231, 236, 243);
            } else if ("In Progress".equalsIgnoreCase(status)) {
                bg = new Color(255, 231, 190);
            } else if ("Ready To Ship".equalsIgnoreCase(status)) {
                bg = new Color(207, 238, 210);
            } else if ("Shipped".equalsIgnoreCase(status)) {
                bg = new Color(215, 225, 236);
            }
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
            } else {
                label.setBackground(bg);
                label.setForeground(fg);
            }
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            return label;
        }
    }

    private class JobsTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            if (!isSelected && hasRequirements(modelRow)) {
                label.setBackground(new Color(255, 219, 219));
            }
            return label;
        }
    }

    private static class RoundedBorder implements Border {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radius, radius));
            g2.dispose();
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;

        RoundedPanel(int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GradientPanel extends JPanel {
        private final Color left;
        private final Color right;

        GradientPanel(Color left, Color right) {
            this.left = left;
            this.right = right;
            setOpaque(false);
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint paint = new GradientPaint(0, 0, left, getWidth(), 0, right);
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class DatePickerPopup extends JPopupMenu {
        private final JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        private final JPanel gridPanel = new JPanel(new GridLayout(7, 7, 4, 4));
        private final JPanel content = new JPanel(new BorderLayout(6, 6));
        private final JButton prevButton = new RoundedButton("<", 10);
        private final JButton nextButton = new RoundedButton(">", 10);
        private LocalDate monthStart;
        private LocalDate selected;
        private final java.util.function.Consumer<LocalDate> onSelect;

        DatePickerPopup(LocalDate selected, java.util.function.Consumer<LocalDate> onSelect) {
            this.selected = selected;
            this.onSelect = onSelect;
            this.monthStart = selected.withDayOfMonth(1);
            setLayout(new BorderLayout(6, 6));

            prevButton.addActionListener(e -> {
                monthStart = monthStart.minusMonths(1);
                rebuild();
            });
            nextButton.addActionListener(e -> {
                monthStart = monthStart.plusMonths(1);
                rebuild();
            });

            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(panelElevated);
            monthLabel.setFont(resolveFont(Font.BOLD, 12f));
            header.add(prevButton, BorderLayout.WEST);
            header.add(monthLabel, BorderLayout.CENTER);
            header.add(nextButton, BorderLayout.EAST);

            gridPanel.setBackground(panelElevated);
            content.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, borderColor),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
            content.setBackground(panelElevated);
            content.add(header, BorderLayout.NORTH);
            content.add(gridPanel, BorderLayout.CENTER);

            add(content, BorderLayout.CENTER);
            rebuild();
        }

        void showRelativeTo(Component anchor) {
            show(anchor, 0, anchor.getHeight());
        }

        private void rebuild() {
            String monthText = monthStart.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
            monthLabel.setText(monthText);
            gridPanel.removeAll();
            String[] weekdays = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
            for (String day : weekdays) {
                JLabel label = new JLabel(day, SwingConstants.CENTER);
                label.setFont(resolveFont(Font.BOLD, 10f));
                label.setForeground(new Color(96, 104, 110));
                gridPanel.add(label);
            }

            YearMonth yearMonth = YearMonth.from(monthStart);
            int daysInMonth = yearMonth.lengthOfMonth();
            int startIndex = monthStart.getDayOfWeek().getValue() % 7;
            LocalDate today = LocalDate.now();

            for (int i = 0; i < 42; i++) {
                int dayNumber = i - startIndex + 1;
                if (dayNumber < 1 || dayNumber > daysInMonth) {
                    gridPanel.add(new JLabel(""));
                    continue;
                }
                LocalDate date = monthStart.withDayOfMonth(dayNumber);
                JButton dayButton = new RoundedButton(Integer.toString(dayNumber), 8);
                dayButton.setPreferredSize(new Dimension(34, 26));
                dayButton.setFont(resolveFont(Font.PLAIN, 11f));
                dayButton.setForeground(new Color(48, 56, 62));
                dayButton.setBackground(panelElevated);
                dayButton.setBorder(new RoundedBorder(8, borderColor));
                if (date.equals(selected)) {
                    dayButton.setBackground(accentSoft);
                    dayButton.setBorder(new RoundedBorder(8, accentColor));
                } else if (date.equals(today)) {
                    dayButton.setBackground(new Color(236, 240, 241));
                }
                dayButton.addActionListener(e -> {
                    selected = date;
                    onSelect.accept(date);
                    setVisible(false);
                });
                gridPanel.add(dayButton);
            }

            FontMetrics metrics = monthLabel.getFontMetrics(monthLabel.getFont());
            int labelWidth = metrics.stringWidth(monthText);
            int headerWidth = labelWidth
                    + prevButton.getPreferredSize().width
                    + nextButton.getPreferredSize().width
                    + 32;
            int gridWidth = (7 * 34) + (6 * 4) + 16;
            int width = Math.max(headerWidth, gridWidth);
            int height = 28 + (7 * 26) + (6 * 4) + 24;
            content.setPreferredSize(new Dimension(width, height));
            gridPanel.revalidate();
            gridPanel.repaint();
        }
    }

    private void applyTheme(JPanel topBar, JPanel actionsPanel, JPanel viewSwitchPanel, JPanel filterPanel,
                            JPanel viewPanel, JPanel navRail, JPanel contentPanel, JPanel mainPanel) {
        getContentPane().setBackground(appBackground);
        actionsPanel.setBackground(navBackground);
        viewSwitchPanel.setBackground(navBackground);
        filterPanel.setBackground(appBackground);
        viewPanel.setBackground(appBackground);
        navRail.setBackground(navBackground);
        contentPanel.setBackground(appBackground);
        mainPanel.setBackground(appBackground);
        topBar.setBackground(navBackground);

        miniMonthView.setBackground(panelBackground);
        monthView.setBackground(panelBackground);
        dayView.setBackground(panelBackground);
        weekView.setBackground(panelBackground);
        applyFontRecursively(mainPanel, baseFont);
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFocusPainted(false);
        Color border = primary ? accentColor : borderColor;
        Color fill = primary ? accentColor : panelElevated;
        Color text = primary ? Color.WHITE : new Color(45, 52, 58);
        button.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(10, border),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        button.setBackground(fill);
        button.setForeground(text);
        button.setOpaque(true);
        button.setFont(resolveFont(Font.PLAIN, 12f));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void saveCsv() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(csvFile))) {
            int columnCount = tableModel.getColumnCount();
            for (int col = 0; col < columnCount; col++) {
                if (col > 0) {
                    writer.write(",");
                }
                writer.write(csvEscape(tableModel.getColumnName(col)));
            }
            writer.newLine();

            int rowCount = tableModel.getRowCount();
            for (int row = 0; row < rowCount; row++) {
                for (int col = 0; col < columnCount; col++) {
                    if (col > 0) {
                        writer.write(",");
                    }
                    Object value = tableModel.getValueAt(row, col);
                    writer.write(csvEscape(value == null ? "" : value.toString()));
                }
                writer.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to write CSV: " + ex.getMessage(),
                    "CSV Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String csvEscape(String value) {
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    private void loadCsv() {
        if (!csvFile.exists()) {
            return;
        }
        tableModel.setRowCount(0);
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            String line = reader.readLine(); // header
            if (line == null) {
                return;
            }
            int columnCount = tableModel.getColumnCount();
            while ((line = reader.readLine()) != null) {
                String[] values = parseCsvLine(line, columnCount);
                tableModel.addRow(values);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to read CSV: " + ex.getMessage(),
                    "CSV Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String[] parseCsvLine(String line, int columnCount) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    values.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }
        values.add(current.toString());
        if (values.size() > columnCount) {
            values = new ArrayList<>(values.subList(0, columnCount));
        }
        while (values.size() < columnCount) {
            values.add("");
        }
        return values.toArray(new String[0]);
    }

    private JPanel buildDashboardPanel() {
        totalJobsValue = new JLabel("0");
        scheduledValue = new JLabel("0");
        unscheduledValue = new JLabel("0");
        dueSoonValue = new JLabel("0");
        lateJobsValue = new JLabel("0");
        inProgressValue = new JLabel("0");
        readyToShipValue = new JLabel("0");
        shippedValue = new JLabel("0");

        JPanel stats = new JPanel(new GridLayout(2, 4, 12, 12));
        stats.setOpaque(false);
        stats.add(buildStatCard("Total Jobs", totalJobsValue));
        stats.add(buildStatCard("Scheduled", scheduledValue));
        stats.add(buildStatCard("Unscheduled", unscheduledValue));
        stats.add(buildStatCard("Due Next 7 Days", dueSoonValue));
        stats.add(buildStatCard("Late Jobs", lateJobsValue));
        stats.add(buildStatCard("In Progress", inProgressValue));
        stats.add(buildStatCard("Ready To Ship", readyToShipValue));
        stats.add(buildStatCard("Shipped", shippedValue));

        upcomingJobsModel = new DefaultListModel<>();
        JList<String> upcomingList = new JList<>(upcomingJobsModel);
        upcomingList.setVisibleRowCount(8);
        upcomingList.setBackground(panelElevated);
        JScrollPane upcomingScroll = new JScrollPane(upcomingList);
        upcomingScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        unscheduledJobsModel = new DefaultListModel<>();
        JList<String> unscheduledList = new JList<>(unscheduledJobsModel);
        unscheduledList.setVisibleRowCount(8);
        unscheduledList.setBackground(panelElevated);
        JScrollPane unscheduledScroll = new JScrollPane(unscheduledList);
        unscheduledScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        proofPendingModel = new DefaultListModel<>();
        JList<String> proofPendingList = new JList<>(proofPendingModel);
        proofPendingList.setVisibleRowCount(6);
        proofPendingList.setBackground(panelElevated);
        JScrollPane proofPendingScroll = new JScrollPane(proofPendingList);
        proofPendingScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        platesPendingModel = new DefaultListModel<>();
        JList<String> platesPendingList = new JList<>(platesPendingModel);
        platesPendingList.setVisibleRowCount(6);
        platesPendingList.setBackground(panelElevated);
        JScrollPane platesPendingScroll = new JScrollPane(platesPendingList);
        platesPendingScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        toolingPendingModel = new DefaultListModel<>();
        JList<String> toolingPendingList = new JList<>(toolingPendingModel);
        toolingPendingList.setVisibleRowCount(6);
        toolingPendingList.setBackground(panelElevated);
        JScrollPane toolingPendingScroll = new JScrollPane(toolingPendingList);
        toolingPendingScroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(appBackground);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(buildSectionHeader("Overview"), BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);

        JPanel upcomingPanel = new JPanel(new BorderLayout(6, 6));
        upcomingPanel.setOpaque(false);
        upcomingPanel.add(buildSectionHeader("Upcoming Shipments"), BorderLayout.NORTH);
        upcomingPanel.add(upcomingScroll, BorderLayout.CENTER);
        JPanel unscheduledPanel = new JPanel(new BorderLayout(6, 6));
        unscheduledPanel.setOpaque(false);
        unscheduledPanel.add(buildSectionHeader("Unscheduled Jobs"), BorderLayout.NORTH);
        unscheduledPanel.add(unscheduledScroll, BorderLayout.CENTER);

        JPanel listsPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        listsPanel.setOpaque(false);
        listsPanel.add(upcomingPanel);
        listsPanel.add(unscheduledPanel);
        panel.add(listsPanel, BorderLayout.CENTER);

        JPanel proofPanel = new JPanel(new BorderLayout(6, 6));
        proofPanel.setOpaque(false);
        proofPanel.add(buildSectionHeader("Waiting on Proof"), BorderLayout.NORTH);
        proofPanel.add(proofPendingScroll, BorderLayout.CENTER);

        JPanel platesPanel = new JPanel(new BorderLayout(6, 6));
        platesPanel.setOpaque(false);
        platesPanel.add(buildSectionHeader("Plates Needed"), BorderLayout.NORTH);
        platesPanel.add(platesPendingScroll, BorderLayout.CENTER);

        JPanel toolingPanel = new JPanel(new BorderLayout(6, 6));
        toolingPanel.setOpaque(false);
        toolingPanel.add(buildSectionHeader("Tooling Needed"), BorderLayout.NORTH);
        toolingPanel.add(toolingPendingScroll, BorderLayout.CENTER);

        JPanel pendingPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        pendingPanel.setOpaque(false);
        pendingPanel.add(proofPanel);
        pendingPanel.add(platesPanel);
        pendingPanel.add(toolingPanel);

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(listsPanel, BorderLayout.NORTH);
        centerPanel.add(pendingPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel) {
        JPanel card = new RoundedPanel(12, panelElevated);
        card.setLayout(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(resolveFont(Font.PLAIN, 12f));
        titleLabel.setForeground(new Color(91, 99, 105));
        valueLabel.setFont(resolveFont(Font.BOLD, 22f));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildJobsPanel() {
        scheduledTable = new JTable(tableModel);
        unscheduledTable = new JTable(tableModel);
        scheduledTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        unscheduledTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduledTable.setRowHeight(22);
        unscheduledTable.setRowHeight(22);
        scheduledTable.getTableHeader().setFont(resolveFont(Font.BOLD, 12f));
        unscheduledTable.getTableHeader().setFont(resolveFont(Font.BOLD, 12f));
        JScrollPane scheduledScroll = new JScrollPane(scheduledTable);
        JScrollPane unscheduledScroll = new JScrollPane(unscheduledTable);

        searchField = new JTextField(14);
        customerFilterField = new JTextField(12);
        statusFilterBox = new JComboBox<>(new String[]{
                "All Statuses", "Planned", "In Progress", "Ready To Ship", "Shipped"
        });
        shipFromSpinner = new JSpinner(new SpinnerDateModel());
        shipToSpinner = new JSpinner(new SpinnerDateModel());
        shipFromCheck = new JCheckBox();
        shipToCheck = new JCheckBox();
        shipFromCheck.setOpaque(false);
        shipToCheck.setOpaque(false);
        configureDateSpinner(shipFromSpinner);
        configureDateSpinner(shipToSpinner);
        scheduledSorter = new TableRowSorter<>(tableModel);
        unscheduledSorter = new TableRowSorter<>(tableModel);
        scheduledTable.setRowSorter(scheduledSorter);
        unscheduledTable.setRowSorter(unscheduledSorter);
        JobsTableCellRenderer jobsRenderer = new JobsTableCellRenderer();
        for (int col = 0; col < scheduledTable.getColumnModel().getColumnCount(); col++) {
            int modelIndex = scheduledTable.getColumnModel().getColumn(col).getModelIndex();
            if (modelIndex != COL_STATUS) {
                scheduledTable.getColumnModel().getColumn(col).setCellRenderer(jobsRenderer);
            }
        }
        for (int col = 0; col < unscheduledTable.getColumnModel().getColumnCount(); col++) {
            int modelIndex = unscheduledTable.getColumnModel().getColumn(col).getModelIndex();
            if (modelIndex != COL_STATUS) {
                unscheduledTable.getColumnModel().getColumn(col).setCellRenderer(jobsRenderer);
            }
        }
        scheduledTable.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusBadgeRenderer());
        unscheduledTable.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusBadgeRenderer());
        hideTableColumn(scheduledTable, COL_SKU_DETAILS);
        hideTableColumn(unscheduledTable, COL_SKU_DETAILS);
        hideTableColumn(scheduledTable, COL_CATEGORY);
        hideTableColumn(unscheduledTable, COL_CATEGORY);
        hideTableColumn(scheduledTable, COL_PROOF);
        hideTableColumn(unscheduledTable, COL_PROOF);
        hideTableColumn(scheduledTable, COL_PROOF_SENT);
        hideTableColumn(unscheduledTable, COL_PROOF_SENT);
        hideTableColumn(scheduledTable, COL_PLATES_SLEEVES);
        hideTableColumn(unscheduledTable, COL_PLATES_SLEEVES);
        hideTableColumn(scheduledTable, COL_PLATES_PO);
        hideTableColumn(unscheduledTable, COL_PLATES_PO);
        hideTableColumn(scheduledTable, COL_TOOLING);
        hideTableColumn(unscheduledTable, COL_TOOLING);
        hideTableColumn(scheduledTable, COL_TOOLING_PO);
        hideTableColumn(unscheduledTable, COL_TOOLING_PO);
        scheduledTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && scheduledTable.getSelectedRow() >= 0) {
                unscheduledTable.clearSelection();
            }
        });
        unscheduledTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && unscheduledTable.getSelectedRow() >= 0) {
                scheduledTable.clearSelection();
            }
        });
        MouseAdapter detailsAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    JTable table = (JTable) e.getSource();
                    int viewRow = table.getSelectedRow();
                    if (viewRow >= 0) {
                        int modelRow = table.convertRowIndexToModel(viewRow);
                        showJobDetailsDialog(modelRow);
                    }
                }
            }
        };
        scheduledTable.addMouseListener(detailsAdapter);
        unscheduledTable.addMouseListener(detailsAdapter);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }
        });
        customerFilterField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyJobsFilter();
            }
        });
        statusFilterBox.addActionListener(e -> applyJobsFilter());
        shipFromSpinner.addChangeListener(e -> applyJobsFilter());
        shipToSpinner.addChangeListener(e -> applyJobsFilter());
        shipFromCheck.addActionListener(e -> applyJobsFilter());
        shipToCheck.addActionListener(e -> applyJobsFilter());

        JButton addButton = new RoundedButton("Add", 12);
        JButton editButton = new RoundedButton("Edit", 12);
        JButton removeButton = new RoundedButton("Remove", 12);
        JButton exportButton = new RoundedButton("Export CSV", 12);
        JButton printButton = new RoundedButton("Print", 12);
        addButton.addActionListener(e -> showJobDialog());
        editButton.addActionListener(e -> editSelectedJob());
        removeButton.addActionListener(e -> removeSelectedJob());
        exportButton.addActionListener(e -> exportJobs());
        printButton.addActionListener(e -> {
            JTable activeTable = getSelectedJobsTable();
            if (activeTable != null) {
                printComponent(activeTable, "Jobs");
            }
        });
        styleButton(addButton, true);
        styleButton(editButton, false);
        styleButton(removeButton, false);
        styleButton(exportButton, false);
        styleButton(printButton, false);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel header = new JLabel("Jobs");
        header.setFont(resolveFont(Font.BOLD, 13f));
        header.setForeground(new Color(54, 63, 69));
        topBar.add(header);
        topBar.add(Box.createHorizontalStrut(12));
        topBar.add(new JLabel("Search:"));
        topBar.add(searchField);
        topBar.add(new JLabel("Customer/Keyword:"));
        topBar.add(customerFilterField);
        topBar.add(new JLabel("Status:"));
        topBar.add(statusFilterBox);
        topBar.add(new JLabel("Ship From:"));
        topBar.add(shipFromCheck);
        topBar.add(shipFromSpinner);
        topBar.add(new JLabel("Ship To:"));
        topBar.add(shipToCheck);
        topBar.add(shipToSpinner);
        topBar.add(Box.createHorizontalStrut(6));
        topBar.add(addButton);
        topBar.add(editButton);
        topBar.add(removeButton);
        topBar.add(exportButton);
        topBar.add(printButton);
        topBar.setBackground(appBackground);

        JLabel scheduledLabel = new JLabel("Scheduled Jobs");
        scheduledLabel.setFont(resolveFont(Font.BOLD, 13f));
        scheduledLabel.setForeground(new Color(54, 63, 69));
        JLabel unscheduledLabel = new JLabel("Unscheduled Jobs");
        unscheduledLabel.setFont(resolveFont(Font.BOLD, 13f));
        unscheduledLabel.setForeground(new Color(54, 63, 69));

        JPanel scheduledPanel = new JPanel(new BorderLayout(6, 6));
        scheduledPanel.setOpaque(false);
        scheduledPanel.add(scheduledLabel, BorderLayout.NORTH);
        scheduledPanel.add(scheduledScroll, BorderLayout.CENTER);

        JPanel unscheduledPanel = new JPanel(new BorderLayout(6, 6));
        unscheduledPanel.setOpaque(false);
        unscheduledPanel.add(unscheduledLabel, BorderLayout.NORTH);
        unscheduledPanel.add(unscheduledScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scheduledPanel, unscheduledPanel);
        splitPane.setResizeWeight(0.5);
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(appBackground);
        panel.add(topBar, BorderLayout.NORTH);
        panel.add(splitPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMachinesPanel() {
        machinesDateSpinner = new JSpinner(new SpinnerDateModel());
        configureDateSpinner(machinesDateSpinner);
        machinesDateSpinner.addChangeListener(e -> refreshMachinesPanel());
        machinesDateLabel = new JLabel();

        machineTableModel = new DefaultTableModel(new Object[]{
                "Machine", "Stations", "Max Hours", "Hours Scheduled", "Available"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable machineTable = new JTable(machineTableModel);
        machineTable.setRowHeight(22);
        machineTable.getTableHeader().setFont(resolveFont(Font.BOLD, 12f));
        JScrollPane scrollPane = new JScrollPane(machineTable);

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel titleLabel = new JLabel("Machine Load");
        titleLabel.setFont(resolveFont(Font.BOLD, 13f));
        titleLabel.setForeground(new Color(54, 63, 69));
        header.add(titleLabel);
        header.add(Box.createHorizontalStrut(12));
        header.add(new JLabel("Date:"));
        header.add(machinesDateSpinner);
        header.add(Box.createHorizontalStrut(12));
        header.add(machinesDateLabel);
        header.setBackground(appBackground);

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(appBackground);
        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAlertsPanel() {
        alertsModel = new DefaultListModel<>();
        JList<String> alertsList = new JList<>(alertsModel);
        alertsList.setBackground(panelElevated);
        JScrollPane scrollPane = new JScrollPane(alertsList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.setBackground(appBackground);
        panel.add(buildSectionHeader("Alerts"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void refreshDashboard() {
        if (totalJobsValue == null) {
            return;
        }
        int total = tableModel.getRowCount();
        int scheduled = 0;
        int unscheduled = 0;
        int dueSoon = 0;
        int late = 0;
        int inProgress = 0;
        int ready = 0;
        int shipped = 0;
        LocalDate today = LocalDate.now();
        LocalDate soon = today.plusDays(7);

        List<UpcomingRow> upcoming = new ArrayList<>();
        List<Integer> unscheduledRows = new ArrayList<>();
        List<Integer> proofPending = new ArrayList<>();
        List<Integer> platesPending = new ArrayList<>();
        List<Integer> toolingPending = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            if (isScheduledRow(row)) {
                scheduled++;
            } else {
                unscheduled++;
                unscheduledRows.add(row);
            }
            boolean proofNeeded = !toText(tableModel.getValueAt(row, COL_PROOF)).isEmpty();
            boolean platesNeeded = !toText(tableModel.getValueAt(row, COL_PLATES_SLEEVES)).isEmpty();
            boolean toolingNeeded = !toText(tableModel.getValueAt(row, COL_TOOLING)).isEmpty();
            boolean proofSent = !toText(tableModel.getValueAt(row, COL_PROOF_SENT)).isEmpty();
            boolean platesPoSent = !toText(tableModel.getValueAt(row, COL_PLATES_PO)).isEmpty();
            boolean toolingPoSent = !toText(tableModel.getValueAt(row, COL_TOOLING_PO)).isEmpty();
            if (proofNeeded && !proofSent) {
                proofPending.add(row);
            }
            if (platesNeeded && !platesPoSent) {
                platesPending.add(row);
            }
            if (toolingNeeded && !toolingPoSent) {
                toolingPending.add(row);
            }
            LocalDate shipDate = parseLocalDateCell(toText(tableModel.getValueAt(row, COL_SHIP)));
            String status = toText(tableModel.getValueAt(row, COL_STATUS));
            if (shipDate != null) {
                if (!shipDate.isAfter(soon)) {
                    dueSoon++;
                }
                if (shipDate.isBefore(today) && !"Shipped".equalsIgnoreCase(status)) {
                    late++;
                }
                upcoming.add(new UpcomingRow(row, shipDate));
            }
            if ("In Progress".equalsIgnoreCase(status)) {
                inProgress++;
            } else if ("Ready To Ship".equalsIgnoreCase(status)) {
                ready++;
            } else if ("Shipped".equalsIgnoreCase(status)) {
                shipped++;
            }
        }

        totalJobsValue.setText(Integer.toString(total));
        if (scheduledValue != null) {
            scheduledValue.setText(Integer.toString(scheduled));
        }
        if (unscheduledValue != null) {
            unscheduledValue.setText(Integer.toString(unscheduled));
        }
        dueSoonValue.setText(Integer.toString(dueSoon));
        lateJobsValue.setText(Integer.toString(late));
        inProgressValue.setText(Integer.toString(inProgress));
        readyToShipValue.setText(Integer.toString(ready));
        shippedValue.setText(Integer.toString(shipped));

        upcomingJobsModel.clear();
        upcoming.sort((a, b) -> a.shipDate.compareTo(b.shipDate));
        int limit = Math.min(8, upcoming.size());
        for (int i = 0; i < limit; i++) {
            UpcomingRow row = upcoming.get(i);
            String job = toText(tableModel.getValueAt(row.rowIndex, COL_JOB));
            String ticket = toText(tableModel.getValueAt(row.rowIndex, COL_TICKET));
            String label = ticket.isEmpty() ? job : ticket + " " + job;
            String dateText = row.shipDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
            upcomingJobsModel.addElement(dateText + "  " + shorten(label, 32));
        }

        if (unscheduledJobsModel != null) {
            unscheduledJobsModel.clear();
            int max = Math.min(8, unscheduledRows.size());
            for (int i = 0; i < max; i++) {
                int rowIndex = unscheduledRows.get(i);
                String job = toText(tableModel.getValueAt(rowIndex, COL_JOB));
                String ticket = toText(tableModel.getValueAt(rowIndex, COL_TICKET));
                String label = ticket.isEmpty() ? job : ticket + " " + job;
                unscheduledJobsModel.addElement(shorten(label, 36));
            }
            if (unscheduledJobsModel.isEmpty()) {
                unscheduledJobsModel.addElement("No unscheduled jobs.");
            }
        }

        if (proofPendingModel != null) {
            proofPendingModel.clear();
            int max = Math.min(6, proofPending.size());
            for (int i = 0; i < max; i++) {
                int rowIndex = proofPending.get(i);
                proofPendingModel.addElement(buildPendingLabel(rowIndex));
            }
            if (proofPendingModel.isEmpty()) {
                proofPendingModel.addElement("No proof needed.");
            }
        }
        if (platesPendingModel != null) {
            platesPendingModel.clear();
            int max = Math.min(6, platesPending.size());
            for (int i = 0; i < max; i++) {
                int rowIndex = platesPending.get(i);
                platesPendingModel.addElement(buildPendingLabel(rowIndex));
            }
            if (platesPendingModel.isEmpty()) {
                platesPendingModel.addElement("No plates needed.");
            }
        }
        if (toolingPendingModel != null) {
            toolingPendingModel.clear();
            int max = Math.min(6, toolingPending.size());
            for (int i = 0; i < max; i++) {
                int rowIndex = toolingPending.get(i);
                toolingPendingModel.addElement(buildPendingLabel(rowIndex));
            }
            if (toolingPendingModel.isEmpty()) {
                toolingPendingModel.addElement("No tooling needed.");
            }
        }
    }

    private String buildPendingLabel(int rowIndex) {
        String job = toText(tableModel.getValueAt(rowIndex, COL_JOB));
        String ticket = toText(tableModel.getValueAt(rowIndex, COL_TICKET));
        String label = ticket.isEmpty() ? job : ticket + " " + job;
        return shorten(label, 36);
    }

    private void refreshMachinesPanel() {
        if (machineTableModel == null || machinesDateSpinner == null) {
            return;
        }
        Date selected = (Date) machinesDateSpinner.getValue();
        LocalDate date = LocalDate.parse(dateFormat.format(selected), localDateFormat);
        machinesDateLabel.setText("Usage for " + date);
        machineTableModel.setRowCount(0);
        for (Machine machine : machines) {
            double used = scheduleData.usageByMachine
                    .getOrDefault(machine.getName(), new HashMap<>())
                    .getOrDefault(date, 0.0);
            double available = Math.max(0, machine.getMaxHoursPerDay() - used);
            machineTableModel.addRow(new Object[]{
                    machine.getName(),
                    machine.getStations(),
                    formatHours(machine.getMaxHoursPerDay()),
                    formatHours(used),
                    formatHours(available)
            });
        }
    }

    private void refreshAlertsPanel() {
        if (alertsModel == null) {
            return;
        }
        alertsModel.clear();
        LocalDate today = LocalDate.now();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            String job = toText(tableModel.getValueAt(row, COL_JOB));
            String ticket = toText(tableModel.getValueAt(row, COL_TICKET));
            String label = ticket.isEmpty() ? job : ticket + " " + job;

            LocalDate approval = parseLocalDateCell(toText(tableModel.getValueAt(row, COL_APPROVAL_DATE)));
            if (approval == null) {
                alertsModel.addElement("Missing approval date: " + label);
            }

            LocalDate press = parseLocalDateFromPressCell(toText(tableModel.getValueAt(row, COL_PRESS_DATE)));
            LocalDate ship = parseLocalDateCell(toText(tableModel.getValueAt(row, COL_SHIP)));
            if (press != null && ship != null && ship.isBefore(press)) {
                alertsModel.addElement("Ship date before press date: " + label);
            }

            String machineName = toText(tableModel.getValueAt(row, COL_MACHINE));
            if (press != null && machineName.isEmpty()) {
                alertsModel.addElement("Missing machine on " + press + ": " + label);
            }

            String status = toText(tableModel.getValueAt(row, COL_STATUS));
            if (ship != null && ship.isBefore(today) && !"Shipped".equalsIgnoreCase(status)) {
                alertsModel.addElement("Late job: " + label + " (ship " + ship + ")");
            }
        }

        for (Machine machine : machines) {
            Map<LocalDate, Double> usage = scheduleData.usageByMachine.get(machine.getName());
            if (usage == null) {
                continue;
            }
            for (Map.Entry<LocalDate, Double> entry : usage.entrySet()) {
                if (entry.getValue() > machine.getMaxHoursPerDay()) {
                    alertsModel.addElement("Overbooked: " + machine.getName() + " on "
                            + entry.getKey() + " (" + formatHours(entry.getValue()) + "h)");
                }
            }
        }

        if (alertsModel.isEmpty()) {
            alertsModel.addElement("No alerts found.");
        }
    }

    private void editSelectedJob() {
        JTable activeTable = getSelectedJobsTable();
        if (activeTable == null) {
            return;
        }
        int viewRow = activeTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a job to edit.", "Edit Job",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = activeTable.convertRowIndexToModel(viewRow);
        showEditJobDialog(modelRow);
    }

    private void removeSelectedJob() {
        JTable activeTable = getSelectedJobsTable();
        if (activeTable == null) {
            return;
        }
        int viewRow = activeTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a job to remove.", "Remove Job",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = activeTable.convertRowIndexToModel(viewRow);
        int confirm = JOptionPane.showConfirmDialog(this, "Remove selected job?", "Remove Job",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        removeRowWithUndo(modelRow);
        refreshAllViews();
        saveCsv();
    }

    private JTable getSelectedJobsTable() {
        if (scheduledTable != null && scheduledTable.getSelectedRow() >= 0) {
            return scheduledTable;
        }
        if (unscheduledTable != null && unscheduledTable.getSelectedRow() >= 0) {
            return unscheduledTable;
        }
        return scheduledTable;
    }

    private void showEditJobDialog(int rowIndex) {
        clearForm();
        loadFormFromRow(rowIndex);
        JPanel formPanel = buildFormPanel();
        JButton saveButton = new RoundedButton("Save Changes", 12);
        JButton cancelButton = new RoundedButton("Cancel", 12);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JDialog dialog = new JDialog(this, "Edit Job", true);
        dialog.setLayout(new BorderLayout(12, 12));
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        saveButton.addActionListener(e -> {
            if (saveJobToRow(rowIndex)) {
                dialog.dispose();
            }
        });
        cancelButton.addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void showJobDetailsDialog(int rowIndex) {
        JDialog dialog = new JDialog(this, "Job Details", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addDetailRow(detailsPanel, gbc, row++, "Ticket", toText(tableModel.getValueAt(rowIndex, COL_TICKET)));
        addDetailRow(detailsPanel, gbc, row++, "PO", toText(tableModel.getValueAt(rowIndex, COL_PO)));
        addDetailRow(detailsPanel, gbc, row++, "Customer", toText(tableModel.getValueAt(rowIndex, COL_JOB)));
        addDetailRow(detailsPanel, gbc, row++, "Description", toText(tableModel.getValueAt(rowIndex, COL_DESCRIPTION)));
        addDetailRow(detailsPanel, gbc, row++, "Print Time", toText(tableModel.getValueAt(rowIndex, COL_RUN_TIME)));
        addDetailRow(detailsPanel, gbc, row++, "Category", toText(tableModel.getValueAt(rowIndex, COL_CATEGORY)));
        addDetailRow(detailsPanel, gbc, row++, "Proof", toText(tableModel.getValueAt(rowIndex, COL_PROOF)));
        addDetailRow(detailsPanel, gbc, row++, "Proof Sent", toText(tableModel.getValueAt(rowIndex, COL_PROOF_SENT)));
        addDetailRow(detailsPanel, gbc, row++, "Plates/Sleeves", toText(tableModel.getValueAt(rowIndex, COL_PLATES_SLEEVES)));
        addDetailRow(detailsPanel, gbc, row++, "Plates PO", toText(tableModel.getValueAt(rowIndex, COL_PLATES_PO)));
        addDetailRow(detailsPanel, gbc, row++, "Tooling", toText(tableModel.getValueAt(rowIndex, COL_TOOLING)));
        addDetailRow(detailsPanel, gbc, row++, "Tooling PO", toText(tableModel.getValueAt(rowIndex, COL_TOOLING_PO)));
        addDetailRow(detailsPanel, gbc, row++, "Approval Date", toText(tableModel.getValueAt(rowIndex, COL_APPROVAL_DATE)));
        addDetailRow(detailsPanel, gbc, row++, "Standard Turn", toText(tableModel.getValueAt(rowIndex, COL_STANDARD_TURN)));
        addDetailRow(detailsPanel, gbc, row++, "Machine", toText(tableModel.getValueAt(rowIndex, COL_MACHINE)));
        addDetailRow(detailsPanel, gbc, row++, "Press Date", toText(tableModel.getValueAt(rowIndex, COL_PRESS_DATE)));
        addDetailRow(detailsPanel, gbc, row++, "Start Time", toText(tableModel.getValueAt(rowIndex, COL_START_TIME)));
        addDetailRow(detailsPanel, gbc, row++, "SKUs", toText(tableModel.getValueAt(rowIndex, COL_SKUS)));
        addDetailRow(detailsPanel, gbc, row++, "Ship", toText(tableModel.getValueAt(rowIndex, COL_SHIP)));
        addDetailRow(detailsPanel, gbc, row++, "Status", toText(tableModel.getValueAt(rowIndex, COL_STATUS)));

        List<SkuItem> items = decodeSkuDetails(toText(tableModel.getValueAt(rowIndex, COL_SKU_DETAILS)));
        DefaultTableModel skuModel = new DefaultTableModel(new Object[]{"SKU", "Qty", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        for (SkuItem item : items) {
            skuModel.addRow(new Object[]{item.sku, item.qty == 0 ? "" : Integer.toString(item.qty), item.notes});
        }
        JTable skuTable = new JTable(skuModel);
        skuTable.setRowHeight(22);
        JScrollPane skuScroll = new JScrollPane(skuTable);

        JButton addRowButton = new RoundedButton("Add SKU", 12);
        JButton removeRowButton = new RoundedButton("Remove SKU", 12);
        JButton saveSkuButton = new RoundedButton("Save SKUs", 12);
        JButton editButton = new RoundedButton("Edit Job", 12);
        JButton closeButton = new RoundedButton("Close", 12);
        styleButton(addRowButton, false);
        styleButton(removeRowButton, false);
        styleButton(saveSkuButton, true);
        styleButton(editButton, false);
        styleButton(closeButton, false);

        addRowButton.addActionListener(e -> skuModel.addRow(new Object[]{"", "", ""}));
        removeRowButton.addActionListener(e -> {
            int selected = skuTable.getSelectedRow();
            if (selected >= 0) {
                skuModel.removeRow(selected);
            }
        });
        saveSkuButton.addActionListener(e -> {
            List<SkuItem> updated = readSkuTable(dialog, skuModel);
            if (updated == null || updated.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Add at least one SKU.", "Validation",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            updateSkuDetails(rowIndex, updated);
            dialog.dispose();
        });
        editButton.addActionListener(e -> {
            dialog.dispose();
            showEditJobDialog(rowIndex);
        });
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel skuTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        skuTop.add(addRowButton);
        skuTop.add(removeRowButton);

        JPanel skuPanel = new JPanel(new BorderLayout(6, 6));
        skuPanel.add(skuTop, BorderLayout.NORTH);
        skuPanel.add(skuScroll, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(saveSkuButton);
        buttonPanel.add(editButton);
        buttonPanel.add(closeButton);

        JScrollPane detailsScroll = new JScrollPane(detailsPanel);
        detailsScroll.setBorder(BorderFactory.createEmptyBorder());

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, detailsScroll, skuPanel);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(BorderFactory.createEmptyBorder());

        dialog.add(splitPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(640, 620);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void loadFormFromRow(int row) {
        ticketField.setText(toText(tableModel.getValueAt(row, COL_TICKET)));
        poField.setText(toText(tableModel.getValueAt(row, COL_PO)));
        jobField.setText(toText(tableModel.getValueAt(row, COL_JOB)));
        descriptionField.setText(toText(tableModel.getValueAt(row, COL_DESCRIPTION)));
        runTimeField.setText(toText(tableModel.getValueAt(row, COL_RUN_TIME)));
        skuDetails = decodeSkuDetails(toText(tableModel.getValueAt(row, COL_SKU_DETAILS)));
        String category = toText(tableModel.getValueAt(row, COL_CATEGORY));
        if (!category.isEmpty()) {
            categoryBox.setSelectedItem(category);
        } else {
            categoryBox.setSelectedIndex(0);
        }
        proofCheck.setSelected(!toText(tableModel.getValueAt(row, COL_PROOF)).isEmpty());
        platesSleevesCheck.setSelected(!toText(tableModel.getValueAt(row, COL_PLATES_SLEEVES)).isEmpty());
        toolingCheck.setSelected(!toText(tableModel.getValueAt(row, COL_TOOLING)).isEmpty());
        Date proofSentDate = parseDateCell(toText(tableModel.getValueAt(row, COL_PROOF_SENT)));
        setSpinnerText(proofSentSpinner, proofSentDate == null ? "" : dateFormat.format(proofSentDate));
        platesPoField.setText(toText(tableModel.getValueAt(row, COL_PLATES_PO)));
        toolingPoField.setText(toText(tableModel.getValueAt(row, COL_TOOLING_PO)));
        String startTime = toText(tableModel.getValueAt(row, COL_START_TIME));
        if (startTime.isEmpty()) {
            String pressText = toText(tableModel.getValueAt(row, COL_PRESS_DATE));
            LocalDateTime pressDateTime = parsePressDateTime(pressText);
            if (pressDateTime != null && (pressDateTime.getHour() != 0 || pressDateTime.getMinute() != 0)) {
                startTime = formatStartTime(pressDateTime.toLocalTime());
            }
        }
        startTimeField.setText(startTime);
        String skusValue = toText(tableModel.getValueAt(row, COL_SKUS));
        if (!skuDetails.isEmpty()) {
            skusValue = Integer.toString(skuDetails.size());
        }
        skusField.setText(skusValue);

        Date approvalDate = parseDateCell(toText(tableModel.getValueAt(row, COL_APPROVAL_DATE)));
        Date pressDate = parseDateCell(toText(tableModel.getValueAt(row, COL_PRESS_DATE)));
        Date shipDate = parseDateCell(toText(tableModel.getValueAt(row, COL_SHIP)));

        setSpinnerText(approvalDateSpinner, approvalDate == null ? "" : dateFormat.format(approvalDate));
        setSpinnerText(pressDateSpinner, pressDate == null ? "" : dateFormat.format(pressDate));
        setSpinnerText(shipDateSpinner, shipDate == null ? "" : dateFormat.format(shipDate));

        String machineName = toText(tableModel.getValueAt(row, COL_MACHINE));
        Machine machine = machineByName.get(machineName);
        if (machine != null) {
            machineBox.setSelectedItem(machine);
        } else {
            machineBox.setSelectedIndex(0);
        }
        String status = toText(tableModel.getValueAt(row, COL_STATUS));
        statusBox.setSelectedItem(status.isEmpty() ? "Planned" : status);
        updateStandardTurnDate();
    }

    private void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel labelComp = new JLabel(label + ":");
        labelComp.setFont(resolveFont(Font.BOLD, 11f));
        panel.add(labelComp, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JLabel valueLabel = new JLabel(value == null || value.isEmpty() ? "—" : value);
        valueLabel.setFont(resolveFont(Font.PLAIN, 11f));
        panel.add(valueLabel, gbc);
    }

    private List<SkuItem> readSkuTable(Component parent, DefaultTableModel skuModel) {
        List<SkuItem> items = new ArrayList<>();
        for (int i = 0; i < skuModel.getRowCount(); i++) {
            String sku = toText(skuModel.getValueAt(i, 0));
            String qtyText = toText(skuModel.getValueAt(i, 1));
            String notes = toText(skuModel.getValueAt(i, 2));
            if (sku.isEmpty() && qtyText.isEmpty() && notes.isEmpty()) {
                continue;
            }
            int qty = 0;
            if (!qtyText.isEmpty()) {
                Integer parsed = parseSkus(qtyText);
                if (parsed == null || parsed <= 0) {
                    JOptionPane.showMessageDialog(parent, "Qty must be a whole number greater than 0.",
                            "Validation", JOptionPane.WARNING_MESSAGE);
                    return null;
                }
                qty = parsed;
            }
            items.add(new SkuItem(sku, qty, notes));
        }
        return items;
    }

    private void updateSkuDetails(int rowIndex, List<SkuItem> items) {
        updateRowWithUndo(rowIndex, () -> {
            tableModel.setValueAt(encodeSkuDetails(items), rowIndex, COL_SKU_DETAILS);
            tableModel.setValueAt(Integer.toString(items.size()), rowIndex, COL_SKUS);
        });
    }

    private boolean hasRequirements(int rowIndex) {
        boolean proofNeeded = !toText(tableModel.getValueAt(rowIndex, COL_PROOF)).isEmpty();
        boolean platesNeeded = !toText(tableModel.getValueAt(rowIndex, COL_PLATES_SLEEVES)).isEmpty();
        boolean toolingNeeded = !toText(tableModel.getValueAt(rowIndex, COL_TOOLING)).isEmpty();
        boolean proofSent = !toText(tableModel.getValueAt(rowIndex, COL_PROOF_SENT)).isEmpty();
        boolean platesPoSent = !toText(tableModel.getValueAt(rowIndex, COL_PLATES_PO)).isEmpty();
        boolean toolingPoSent = !toText(tableModel.getValueAt(rowIndex, COL_TOOLING_PO)).isEmpty();
        return (proofNeeded && !proofSent)
                || (platesNeeded && !platesPoSent)
                || (toolingNeeded && !toolingPoSent);
    }

    private void hideTableColumn(JTable table, int modelIndex) {
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            if (table.getColumnModel().getColumn(i).getModelIndex() == modelIndex) {
                table.getColumnModel().removeColumn(table.getColumnModel().getColumn(i));
                break;
            }
        }
    }

    private Date parseDateCell(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        try {
            return dateFormat.parse(trimmed);
        } catch (Exception ex) {
            LocalDateTime dateTime = parsePressDateTime(trimmed);
            if (dateTime != null) {
                return java.sql.Timestamp.valueOf(dateTime);
            }
            return null;
        }
    }

    private LocalDate parseLocalDateCell(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim(), localDateFormat);
        } catch (Exception ex) {
            return null;
        }
    }

    private LocalDate parseLocalDateFromPressCell(String value) {
        LocalDateTime dateTime = parsePressDateTime(value);
        return dateTime == null ? null : dateTime.toLocalDate();
    }

    private static class UpcomingRow {
        private final int rowIndex;
        private final LocalDate shipDate;

        UpcomingRow(int rowIndex, LocalDate shipDate) {
            this.rowIndex = rowIndex;
            this.shipDate = shipDate;
        }
    }
}
