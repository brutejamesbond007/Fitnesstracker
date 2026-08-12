import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;

import java.io.File;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FitnessTrackerGUI extends JFrame {

    // =========================================================
    // DATE / TIME FORMAT
    // =========================================================

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern(
                    "h:mm a",
                    Locale.US
            );


    // =========================================================
    // CARDIO INPUT
    // =========================================================

    private JTextField dateField;
    private JTextField machineField;
    private JTextField minutesField;
    private JTextField caloriesField;

    private JLabel totalLabel;


    // =========================================================
    // GYM INPUT
    // =========================================================

    private JTextField gymDateField;
    private JTextField gymCheckInField;
    private JTextField gymCheckOutField;


    // =========================================================
    // WEIGHT TRAINING INPUT
    // =========================================================

    private JTextField weightDateField;
    private JTextField exerciseField;

    private JComboBox<String> weightEquipmentBox;
    private JComboBox<String> bandResistanceBox;

    private JTextField leftWeightField;
    private JTextField rightWeightField;
    private JTextField barWeightField;
    private JTextField assistanceWeightField;
    private JTextField setsField;
    private JTextField repsField;

    private JLabel leftWeightLabel;
    private JLabel rightWeightLabel;
    private JLabel barWeightLabel;
    private JLabel leftWeightUnitLabel;
    private JLabel rightWeightUnitLabel;
    private JLabel barWeightUnitLabel;
    private JLabel plateWeightTextLabel;
    private JLabel totalWeightTextLabel;
    private JLabel bandResistanceLabel;
    private JLabel assistanceWeightLabel;
    private JLabel assistanceWeightUnitLabel;

    private JLabel plateWeightLabel;
    private JLabel weightTotalLabel;


    // =========================================================
    // HOLD TRAINING INPUT
    // =========================================================

    private JTextField holdDateField;
    private JTextField holdExerciseField;
    private JTextField holdMinutesField;
    private JTextField holdSecondsField;
    private JTextField holdSetsField;
    private JLabel holdTotalLabel;


    // =========================================================
    // CARDIO HISTORY
    // =========================================================

    private JTextField searchDateField;

    private JTable detailTable;
    private DefaultTableModel tableModel;

    private JLabel summaryDateLabel;
    private JLabel summaryCaloriesLabel;
    private JLabel summaryMinutesLabel;
    private JLabel summaryExercisesLabel;


    // =========================================================
    // GYM HISTORY
    // =========================================================

    private JTable gymSessionTable;
    private DefaultTableModel gymSessionTableModel;

    private JLabel gymStatusLabel;


    // =========================================================
    // WEIGHT TRAINING HISTORY
    // =========================================================

    private JTable weightTrainingTable;
    private DefaultTableModel weightTrainingTableModel;
    private JTextField weightHistoryDateField;


    // =========================================================
    // HOLD TRAINING HISTORY
    // =========================================================

    private JTable holdTrainingTable;
    private DefaultTableModel holdTrainingTableModel;


    // =========================================================
    // GRAPHS
    // =========================================================

    private ProgressChartPanel barChartPanel;

    private MachineComparisonPanel machineComparisonPanel;

    private ProgressChartPanel lineChartPanel;
    
    private WeightProgressPanel weightProgressPanel;
    private HoldProgressPanel holdProgressPanel;


    // =========================================================
    // DATABASE
    // =========================================================

    private WorkoutDAO workoutDAO;
    private GymSessionDAO gymSessionDAO;
    private WeightTrainingDAO weightTrainingDAO;
    private HoldTrainingDAO holdTrainingDAO;
    private BodyMetricsDAO bodyMetricsDAO;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public FitnessTrackerGUI() {

        workoutDAO =
                new WorkoutDAO();

        gymSessionDAO =
                new GymSessionDAO();

        weightTrainingDAO =
                new WeightTrainingDAO();

        holdTrainingDAO =
                new HoldTrainingDAO();

        bodyMetricsDAO =
                new BodyMetricsDAO();


        workoutDAO.mergeDuplicateExercises();


        // =====================================================
        // WINDOW
        // =====================================================

        setTitle(
                "Fitness Tracker"
        );


        ImageIcon appIcon =
                new ImageIcon(
                        "/home/u-gene/FitnessTracker/fitness-tracker.png"
                );


        setIconImage(
                appIcon.getImage()
        );


        setSize(
                1100,
                900
        );


        setMinimumSize(
                new Dimension(
                        1000,
                        800
                )
        );


        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );


        setLocationRelativeTo(
                null
        );


        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );


        // =====================================================
        // ENTRY PANEL
        // =====================================================

        JPanel entryPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        entryPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Add / Edit Entry"
                )
        );
        
        // =====================================================
        // ENTRY PANEL SIZE
        // =====================================================

        entryPanel.setPreferredSize(
                new Dimension(
                        1000,
                        260
                )
        );



        // =====================================================
        // ENTRY TYPE SELECTOR
        // =====================================================

        String[] entryTypes = {

                "Gym Session",
                "Cardio Workout",
                "Strength Training",
                "Hold Training"
        };


        JComboBox<String> entryTypeBox =
                new JComboBox<>(
                        entryTypes
                );


        JPanel selectorPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );


        selectorPanel.add(
                new JLabel(
                        "Entry Type:"
                )
        );


        selectorPanel.add(
                entryTypeBox
        );


        // =====================================================
        // INPUT CARD LAYOUT
        // =====================================================

        CardLayout cardLayout =
                new CardLayout();


        JPanel inputCardPanel =
                new JPanel(
                        cardLayout
                );


        inputCardPanel.add(
                createCardioInputPanel(),
                "CARDIO"
        );


        inputCardPanel.add(
                createGymInputPanel(),
                "GYM"
        );


        inputCardPanel.add(
                createWeightTrainingInputPanel(),
                "WEIGHT"
        );


        inputCardPanel.add(
                createHoldTrainingInputPanel(),
                "HOLD"
        );


        entryPanel.add(
                selectorPanel,
                BorderLayout.NORTH
        );


        entryPanel.add(
                inputCardPanel,
                BorderLayout.CENTER
        );


        // =====================================================
        // SWITCH INPUT TYPE
        // =====================================================

        entryTypeBox.addActionListener(

                e -> {

                    String selected =
                            (String)
                                    entryTypeBox
                                            .getSelectedItem();


                    if (
                            "Gym Session".equals(
                                    selected
                            )
                    ) {

                        cardLayout.show(
                                inputCardPanel,
                                "GYM"
                        );

                    } else if (
                            "Strength Training".equals(
                                    selected
                            )
                    ) {

                        cardLayout.show(
                                inputCardPanel,
                                "WEIGHT"
                        );

                    } else if (
                            "Hold Training".equals(
                                    selected
                            )
                    ) {

                        cardLayout.show(
                                inputCardPanel,
                                "HOLD"
                        );

                    } else {

                        cardLayout.show(
                                inputCardPanel,
                                "CARDIO"
                        );
                    }
                }
        );


        // =====================================================
        // DEFAULT ENTRY TYPE
        // =====================================================

        entryTypeBox.setSelectedItem(
                "Gym Session"
        );


        cardLayout.show(
                inputCardPanel,
                "GYM"
        );


        // =====================================================
        // HISTORY CONTROLS
        // =====================================================

        JPanel historyControls =
                createUnifiedHistoryControls();


        // =====================================================
        // HISTORY PANELS
        // =====================================================

        JPanel gymHistoryPanel =
                createGymHistoryPanel();


        JPanel workoutDetailsPanel =
                createWorkoutDetailsPanel();


        JPanel weightTrainingHistoryPanel =
                createWeightTrainingHistoryPanel();


        JPanel holdTrainingHistoryPanel =
                createHoldTrainingHistoryPanel();


        // =====================================================
        // NORMAL BAR GRAPH
        // =====================================================

        barChartPanel =
                new ProgressChartPanel(
                        ProgressChartPanel.ChartType.BAR
                );


        // =====================================================
        // MACHINE COMPARISON GRAPH
        // =====================================================

        machineComparisonPanel =
                new MachineComparisonPanel(
                        workoutDAO
                );

        // =====================================================
        // WEIGHT PROGRESSION CHART
        // =====================================================
        weightProgressPanel =
                new WeightProgressPanel(
                        weightTrainingDAO
                );


        // =====================================================
        // HOLD PROGRESSION CHART
        // =====================================================

        holdProgressPanel =
                new HoldProgressPanel(
                        holdTrainingDAO
                );


        // =====================================================
        // LINE GRAPH
        // =====================================================

        lineChartPanel =
                new ProgressChartPanel(
                        ProgressChartPanel.ChartType.LINE
                );


        // =====================================================
        // TABS
        // =====================================================

        JTabbedPane tabbedPane =
                new JTabbedPane();


        tabbedPane.addTab(
                "Gym Sessions",
                gymHistoryPanel
        );


        tabbedPane.addTab(
                "Cardio Detail",
                workoutDetailsPanel
        );


        tabbedPane.addTab(
                "Strength Training",
                weightTrainingHistoryPanel
        );


        tabbedPane.addTab(
                "Hold Training",
                holdTrainingHistoryPanel
        );


        tabbedPane.addTab(
                "Machine Comparison",
                machineComparisonPanel
        );

        tabbedPane.addTab(
                "Weight Progress",
                weightProgressPanel
        );


        tabbedPane.addTab(
                "Hold Progress",
                holdProgressPanel
        );


        tabbedPane.addTab(
                "Bar Graph",
                barChartPanel
        );


        tabbedPane.addTab(
                "Line Graph",
                lineChartPanel
        );


        // =====================================================
        // WORKOUT HISTORY PANEL
        // =====================================================

        JPanel historyPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        historyPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Workout History"
                )
        );


        historyPanel.add(
                historyControls,
                BorderLayout.NORTH
        );


        tabbedPane.setPreferredSize(
                new Dimension(
                        1000,
                        330
                )
        );


        historyPanel.add(
                tabbedPane,
                BorderLayout.CENTER
        );


        // =====================================================
        // DAILY WORKOUT REPORT PANEL
        // =====================================================

        JPanel reportPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                12,
                                8
                        )
                );


        reportPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Daily Workout Report"
                )
        );


        JLabel reportDateLabel =
                new JLabel(
                        "Selected Date:"
                );


        JLabel reportDateValueLabel =
                new JLabel(
                        searchDateField.getText()
                );


        JButton exportDailyReportButton =
                new JButton(
                        "Export Selected Date to PDF"
                );


        reportPanel.add(
                reportDateLabel
        );


        reportPanel.add(
                reportDateValueLabel
        );


        reportPanel.add(
                exportDailyReportButton
        );


        searchDateField
                .getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {

                            private void updateReportDate() {

                                reportDateValueLabel.setText(
                                        searchDateField.getText()
                                );
                            }


                            @Override
                            public void insertUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updateReportDate();
                            }


                            @Override
                            public void removeUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updateReportDate();
                            }


                            @Override
                            public void changedUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updateReportDate();
                            }
                        }
                );


        exportDailyReportButton.addActionListener(
                e -> exportDailyWorkoutReport()
        );


        // =====================================================
        // WORKOUT TRACKER CARD
        // =====================================================

        JPanel workoutTrackerPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        workoutTrackerPanel.add(
                entryPanel,
                BorderLayout.NORTH
        );


        workoutTrackerPanel.add(
                historyPanel,
                BorderLayout.CENTER
        );


        workoutTrackerPanel.add(
                reportPanel,
                BorderLayout.SOUTH
        );


        // =====================================================
        // BODY METRICS CARD
        // =====================================================

        BodyMetricsPanel bodyMetricsPanel =
                new BodyMetricsPanel(
                        bodyMetricsDAO
                );


        // =====================================================
        // TOP-LEVEL APP MODE SELECTOR
        // =====================================================

        CardLayout mainModeLayout =
                new CardLayout();


        JPanel mainModePanel =
                new JPanel(
                        mainModeLayout
                );


        mainModePanel.add(
                workoutTrackerPanel,
                "WORKOUT"
        );


        mainModePanel.add(
                bodyMetricsPanel,
                "BODY_METRICS"
        );


        String[] mainModes = {

                "Workout Tracker",
                "Body Metrics"
        };


        JComboBox<String> mainModeBox =
                new JComboBox<>(
                        mainModes
                );


        JPanel mainModeSelectorPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                8
                        )
                );


        mainModeSelectorPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Fitness Tracker"
                )
        );


        mainModeSelectorPanel.add(
                new JLabel(
                        "Section:"
                )
        );


        mainModeSelectorPanel.add(
                mainModeBox
        );


        // =====================================================
        // SWITCH BETWEEN WORKOUT / BODY METRICS
        // =====================================================

        mainModeBox.addActionListener(

                e -> {

                    String selected =
                            (String)
                                    mainModeBox
                                            .getSelectedItem();


                    if (
                            "Body Metrics".equals(
                                    selected
                            )
                    ) {

                        bodyMetricsPanel
                                .refreshAllBodyMetrics();


                        mainModeLayout.show(
                                mainModePanel,
                                "BODY_METRICS"
                        );

                    } else {

                        mainModeLayout.show(
                                mainModePanel,
                                "WORKOUT"
                        );
                    }
                }
        );


        // =====================================================
        // DEFAULT APP MODE
        // =====================================================

        mainModeBox.setSelectedItem(
                "Workout Tracker"
        );


        mainModeLayout.show(
                mainModePanel,
                "WORKOUT"
        );


        // =====================================================
        // MAIN WINDOW
        // =====================================================

        add(
                mainModeSelectorPanel,
                BorderLayout.NORTH
        );


        add(
                mainModePanel,
                BorderLayout.CENTER
        );


        // =====================================================
        // INITIAL LOAD
        // =====================================================

        refreshGraphs();


        refreshWorkoutTable(
                LocalDate.now()
        );


        refreshGymSessions();


        refreshWeightTrainingTable();


        refreshHoldTrainingTable();


        updateGymStatus();


        if (
                tableModel.getRowCount()
                        > 0
        ) {

            updateDailySummary(
                    LocalDate.now()
            );


            totalLabel.setText(
                    "Total Calories: "
                            + workoutDAO
                            .getTotalCaloriesForDate(
                                    LocalDate.now()
                            )
            );
        }
    }


    // =========================================================
    // CARDIO INPUT PANEL
    // =========================================================

    private JPanel createCardioInputPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                5
                        )
                );


        JPanel form =
                new JPanel(
                        new GridBagLayout()
                );


        GridBagConstraints gbc =
                new GridBagConstraints();


        gbc.insets =
                new Insets(
                        4,
                        8,
                        4,
                        8
                );


        gbc.fill =
                GridBagConstraints.HORIZONTAL;


        // =====================================================
        // WORKOUT DATE
        // =====================================================

        JLabel dateLabel =
                new JLabel(
                        "Workout Date:"
                );


        dateLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        dateField =
                new JTextField(
                        formatDate(
                                LocalDate.now()
                        ),
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 0;


        form.add(
                dateLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                dateField,
                gbc
        );


        // =====================================================
        // MACHINE
        // =====================================================

        JLabel machineLabel =
                new JLabel(
                        "Cardio Machine:"
                );


        machineLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        machineField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 1;


        form.add(
                machineLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                machineField,
                gbc
        );


        // =====================================================
        // MINUTES
        // =====================================================

        JLabel minutesLabel =
                new JLabel(
                        "Minutes:"
                );


        minutesLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        minutesField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 2;


        form.add(
                minutesLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                minutesField,
                gbc
        );


        // =====================================================
        // CALORIES
        // =====================================================

        JLabel caloriesLabel =
                new JLabel(
                        "Calories Burned:"
                );


        caloriesLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        caloriesField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 3;


        form.add(
                caloriesLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                caloriesField,
                gbc
        );


        // =====================================================
        // CARDIO BUTTONS
        // =====================================================

        JButton saveButton =
                new JButton(
                        "Save Workout"
                );


        JButton updateButton =
                new JButton(
                        "Update Selected Workout"
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Workout"
                );


        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                15,
                                5
                        )
                );


        buttons.add(
                saveButton
        );


        buttons.add(
                updateButton
        );


        buttons.add(
                deleteButton
        );


        // =====================================================
        // TOTAL CALORIES
        // =====================================================

        totalLabel =
                new JLabel(
                        "Total Calories: 0",
                        SwingConstants.CENTER
                );


        totalLabel.setFont(
                totalLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD
                        )
        );


        JPanel bottom =
                new JPanel();


        bottom.setLayout(
                new BoxLayout(
                        bottom,
                        BoxLayout.Y_AXIS
                )
        );


        buttons.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        totalLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        bottom.add(
                buttons
        );


        bottom.add(
                Box.createVerticalStrut(
                        5
                )
        );


        bottom.add(
                totalLabel
        );


        // =====================================================
        // BUTTON ACTIONS
        // =====================================================

        saveButton.addActionListener(
                e -> saveWorkout()
        );


        updateButton.addActionListener(
                e -> updateSelectedWorkout()
        );


        deleteButton.addActionListener(
                e -> deleteSelectedWorkout()
        );


        panel.add(
                form,
                BorderLayout.CENTER
        );


        panel.add(
                bottom,
                BorderLayout.SOUTH
        );


        return panel;
    }


    // =========================================================
    // GYM INPUT PANEL
    // =========================================================

    private JPanel createGymInputPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                5
                        )
                );


        JPanel form =
                new JPanel(
                        new GridBagLayout()
                );


        GridBagConstraints gbc =
                new GridBagConstraints();


        gbc.insets =
                new Insets(
                        4,
                        8,
                        4,
                        8
                );


        gbc.fill =
                GridBagConstraints.HORIZONTAL;


        // =====================================================
        // SESSION DATE
        // =====================================================

        JLabel dateLabel =
                new JLabel(
                        "Session Date:"
                );


        dateLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        gymDateField =
                new JTextField(
                        formatDate(
                                LocalDate.now()
                        ),
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 0;


        form.add(
                dateLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                gymDateField,
                gbc
        );


        // =====================================================
        // CHECK IN
        // =====================================================

        JLabel checkInLabel =
                new JLabel(
                        "Check In:"
                );


        checkInLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        gymCheckInField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 1;


        form.add(
                checkInLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                gymCheckInField,
                gbc
        );


        // =====================================================
        // CHECK OUT
        // =====================================================

        JLabel checkOutLabel =
                new JLabel(
                        "Check Out:"
                );


        checkOutLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        gymCheckOutField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 2;


        form.add(
                checkOutLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                gymCheckOutField,
                gbc
        );


        // =====================================================
        // TIME HELP
        // =====================================================

        JLabel helpLabel =
                new JLabel(
                        "Time format: 3:23 PM"
                );


        helpLabel.setForeground(
                Color.GRAY
        );


        gbc.gridx = 0;
        gbc.gridy = 3;

        gbc.gridwidth = 2;


        form.add(
                helpLabel,
                gbc
        );


        // =====================================================
        // GYM BUTTONS
        // =====================================================

        JButton saveButton =
                new JButton(
                        "Save Session"
                );


        JButton checkInButton =
                new JButton(
                        "Check In Now"
                );


        JButton checkOutButton =
                new JButton(
                        "Check Out Now"
                );


        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                15,
                                5
                        )
                );


        buttons.add(
                saveButton
        );


        buttons.add(
                checkInButton
        );


        buttons.add(
                checkOutButton
        );


        saveButton.addActionListener(
                e -> saveManualGymSession()
        );


        checkInButton.addActionListener(
                e -> checkIntoGym()
        );


        checkOutButton.addActionListener(
                e -> checkOutOfGym()
        );


        panel.add(
                form,
                BorderLayout.CENTER
        );


        panel.add(
                buttons,
                BorderLayout.SOUTH
        );


        return panel;
    }


    // =========================================================
    // STRENGTH TRAINING INPUT PANEL
    // =========================================================

    private JPanel createWeightTrainingInputPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                5
                        )
                );


        JPanel form =
                new JPanel(
                        new GridBagLayout()
                );


        GridBagConstraints gbc =
                new GridBagConstraints();


        gbc.insets =
                new Insets(
                        4,
                        8,
                        4,
                        8
                );


        gbc.fill =
                GridBagConstraints.HORIZONTAL;


        // =====================================================
        // DATE
        // =====================================================

        JLabel dateLabel =
                new JLabel(
                        "Workout Date:"
                );


        dateLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        weightDateField =
                new JTextField(
                        formatDate(
                                LocalDate.now()
                        ),
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;


        form.add(
                dateLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                weightDateField,
                gbc
        );


        // =====================================================
        // EXERCISE
        // =====================================================

        JLabel exerciseLabel =
                new JLabel(
                        "Exercise:"
                );


        exerciseLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        exerciseField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 1;


        form.add(
                exerciseLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                exerciseField,
                gbc
        );


        // =====================================================
        // EQUIPMENT
        // =====================================================

        JLabel equipmentLabel =
                new JLabel(
                        "Equipment:"
                );


        equipmentLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        weightEquipmentBox =
                new JComboBox<>(
                        new String[] {
                                "Weights",
                                "Resistance Band",
                                "Body Weight",
                                "Cable Machine",
                                "Assisted Machine"
                        }
                );


        gbc.gridx = 0;
        gbc.gridy = 2;


        form.add(
                equipmentLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                weightEquipmentBox,
                gbc
        );


        // =====================================================
        // BAND RESISTANCE
        // =====================================================

        bandResistanceLabel =
                new JLabel(
                        "Band Resistance:"
                );


        bandResistanceLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        bandResistanceBox =
                new JComboBox<>(
                        new String[] {
                                "Light",
                                "Medium",
                                "Heavy",
                                "Extra Heavy"
                        }
                );


        gbc.gridx = 0;
        gbc.gridy = 3;


        form.add(
                bandResistanceLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                bandResistanceBox,
                gbc
        );


        // =====================================================
        // LEFT SIDE
        // =====================================================

        leftWeightLabel =
                new JLabel(
                        "Left Side:"
                );


        leftWeightLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        leftWeightField =
                new JTextField(
                        "0",
                        20
                );


        leftWeightUnitLabel =
                new JLabel(
                        "lbs"
                );


        gbc.gridx = 0;
        gbc.gridy = 4;


        form.add(
                leftWeightLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                leftWeightField,
                gbc
        );


        gbc.gridx = 2;


        form.add(
                leftWeightUnitLabel,
                gbc
        );


        // =====================================================
        // RIGHT SIDE
        // =====================================================

        rightWeightLabel =
                new JLabel(
                        "Right Side:"
                );


        rightWeightLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        rightWeightField =
                new JTextField(
                        "0",
                        20
                );


        rightWeightUnitLabel =
                new JLabel(
                        "lbs"
                );


        gbc.gridx = 0;
        gbc.gridy = 5;


        form.add(
                rightWeightLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                rightWeightField,
                gbc
        );


        gbc.gridx = 2;


        form.add(
                rightWeightUnitLabel,
                gbc
        );


        // =====================================================
        // BAR WEIGHT
        // =====================================================

        barWeightLabel =
                new JLabel(
                        "Bar Weight:"
                );


        barWeightLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        barWeightField =
                new JTextField(
                        "45",
                        20
                );


        barWeightUnitLabel =
                new JLabel(
                        "lbs"
                );


        gbc.gridx = 0;
        gbc.gridy = 6;


        form.add(
                barWeightLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                barWeightField,
                gbc
        );


        gbc.gridx = 2;


        form.add(
                barWeightUnitLabel,
                gbc
        );


        // =====================================================
        // PLATE WEIGHT
        // =====================================================

        plateWeightTextLabel =
                new JLabel(
                        "Plate Weight:"
                );


        plateWeightTextLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        plateWeightLabel =
                new JLabel(
                        "0 lbs"
                );


        plateWeightLabel.setFont(
                plateWeightLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD
                        )
        );


        gbc.gridx = 0;
        gbc.gridy = 7;


        form.add(
                plateWeightTextLabel,
                gbc
        );


        gbc.gridx = 1;
        gbc.gridwidth = 2;


        form.add(
                plateWeightLabel,
                gbc
        );


        // =====================================================
        // TOTAL WEIGHT
        // =====================================================

        totalWeightTextLabel =
                new JLabel(
                        "Total Weight:"
                );


        totalWeightTextLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        weightTotalLabel =
                new JLabel(
                        "45 lbs"
                );


        weightTotalLabel.setFont(
                weightTotalLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD
                        )
        );


        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 1;


        form.add(
                totalWeightTextLabel,
                gbc
        );


        gbc.gridx = 1;
        gbc.gridwidth = 2;


        form.add(
                weightTotalLabel,
                gbc
        );


        // =====================================================
        // SETS
        // =====================================================

        JLabel setsLabel =
                new JLabel(
                        "Sets:"
                );


        setsLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        setsField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 1;


        form.add(
                setsLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                setsField,
                gbc
        );


        // =====================================================
        // REPS
        // =====================================================

        JLabel repsLabel =
                new JLabel(
                        "Reps:"
                );


        repsLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        repsField =
                new JTextField(
                        20
                );


        gbc.gridx = 0;
        gbc.gridy = 10;


        form.add(
                repsLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                repsField,
                gbc
        );


        // =====================================================
        // ASSISTANCE WEIGHT
        // =====================================================

        assistanceWeightLabel =
                new JLabel(
                        "Assistance Weight:"
                );


        assistanceWeightLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        assistanceWeightField =
                new JTextField(
                        "0",
                        20
                );


        assistanceWeightUnitLabel =
                new JLabel(
                        "lbs"
                );


        gbc.gridx = 0;
        gbc.gridy = 11;


        form.add(
                assistanceWeightLabel,
                gbc
        );


        gbc.gridx = 1;


        form.add(
                assistanceWeightField,
                gbc
        );


        gbc.gridx = 2;


        form.add(
                assistanceWeightUnitLabel,
                gbc
        );


        // =====================================================
        // SAVE BUTTON
        // =====================================================

        JButton saveButton =
                new JButton(
                        "Save Training"
                );


        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                15,
                                5
                        )
                );


        buttons.add(
                saveButton
        );


        saveButton.addActionListener(
                e -> saveWeightTraining()
        );


        // =====================================================
        // EQUIPMENT SWITCHING
        // =====================================================

        weightEquipmentBox.addActionListener(
                e -> updateWeightEquipmentMode()
        );


        // =====================================================
        // LIVE TOTAL CALCULATION
        // =====================================================

        javax.swing.event.DocumentListener weightListener =
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateWeightTotals();
                    }


                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateWeightTotals();
                    }


                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateWeightTotals();
                    }
                };


        leftWeightField
                .getDocument()
                .addDocumentListener(
                        weightListener
                );


        rightWeightField
                .getDocument()
                .addDocumentListener(
                        weightListener
                );


        barWeightField
                .getDocument()
                .addDocumentListener(
                        weightListener
                );


        panel.add(
                form,
                BorderLayout.CENTER
        );


        panel.add(
                buttons,
                BorderLayout.SOUTH
        );


        updateWeightEquipmentMode();

        updateWeightTotals();


        return panel;
    }


    // =========================================================
    // UPDATE WEIGHT EQUIPMENT MODE
    // =========================================================

    private void updateWeightEquipmentMode() {

        String equipment =
                weightEquipmentBox == null
                        ? "Weights"
                        : (String)
                        weightEquipmentBox
                                .getSelectedItem();


        boolean weightMode =
                "Weights".equals(
                        equipment
                );


        boolean bandMode =
                "Resistance Band".equals(
                        equipment
                );


        boolean bodyWeightMode =
                "Body Weight".equals(
                        equipment
                );


        boolean cableMode =
                "Cable Machine".equals(
                        equipment
                );


        boolean assistedMode =
                "Assisted Machine".equals(
                        equipment
                );


        boolean sideWeightMode =
                weightMode
                        ||
                cableMode;


        bandResistanceLabel.setVisible(
                bandMode
        );


        bandResistanceBox.setVisible(
                bandMode
        );


        assistanceWeightLabel.setVisible(
                assistedMode
        );


        assistanceWeightField.setVisible(
                assistedMode
        );


        assistanceWeightUnitLabel.setVisible(
                assistedMode
        );


        leftWeightLabel.setVisible(
                sideWeightMode
        );


        leftWeightField.setVisible(
                sideWeightMode
        );


        leftWeightUnitLabel.setVisible(
                sideWeightMode
        );


        rightWeightLabel.setVisible(
                sideWeightMode
        );


        rightWeightField.setVisible(
                sideWeightMode
        );


        rightWeightUnitLabel.setVisible(
                sideWeightMode
        );


        barWeightLabel.setVisible(
                weightMode
        );


        barWeightField.setVisible(
                weightMode
        );


        barWeightUnitLabel.setVisible(
                weightMode
        );


        plateWeightTextLabel.setVisible(
                sideWeightMode
        );


        plateWeightLabel.setVisible(
                sideWeightMode
        );


        totalWeightTextLabel.setVisible(
                sideWeightMode
        );


        weightTotalLabel.setVisible(
                sideWeightMode
        );


        if (
                bandMode
                        ||
                bodyWeightMode
                        ||
                assistedMode
        ) {

            leftWeightField.setText(
                    "0"
            );


            rightWeightField.setText(
                    "0"
            );


            barWeightField.setText(
                    ""
            );
        }


        if (
                !assistedMode
        ) {

            assistanceWeightField.setText(
                    "0"
            );
        }


        if (
                cableMode
        ) {

            if (
                    leftWeightField
                            .getText()
                            .trim()
                            .isEmpty()
            ) {

                leftWeightField.setText(
                        "0"
                );
            }


            if (
                    rightWeightField
                            .getText()
                            .trim()
                            .isEmpty()
            ) {

                rightWeightField.setText(
                        "0"
                );
            }


            barWeightField.setText(
                    ""
            );
        }


        revalidate();

        repaint();
    }


    // =========================================================
    // HOLD TRAINING INPUT PANEL
    // =========================================================

    private JPanel createHoldTrainingInputPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 5));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        JLabel dateLabel = new JLabel("Workout Date:");
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdDateField = new JTextField(
                formatDate(LocalDate.now()),
                20
        );

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(dateLabel, gbc);

        gbc.gridx = 1;
        form.add(holdDateField, gbc);


        JLabel exerciseLabel = new JLabel("Exercise:");
        exerciseLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdExerciseField = new JTextField(20);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(exerciseLabel, gbc);

        gbc.gridx = 1;
        form.add(holdExerciseField, gbc);


        JLabel minutesLabel = new JLabel("Minutes Per Set:");
        minutesLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdMinutesField = new JTextField("0", 20);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(minutesLabel, gbc);

        gbc.gridx = 1;
        form.add(holdMinutesField, gbc);


        JLabel secondsLabel = new JLabel("Seconds Per Set:");
        secondsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdSecondsField = new JTextField("0", 20);

        gbc.gridx = 0;
        gbc.gridy = 3;
        form.add(secondsLabel, gbc);

        gbc.gridx = 1;
        form.add(holdSecondsField, gbc);


        JLabel setsLabel = new JLabel("Sets:");
        setsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdSetsField = new JTextField(20);

        gbc.gridx = 0;
        gbc.gridy = 4;
        form.add(setsLabel, gbc);

        gbc.gridx = 1;
        form.add(holdSetsField, gbc);


        JLabel totalTextLabel = new JLabel("Total Hold Time:");
        totalTextLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        holdTotalLabel = new JLabel("0 min 0 sec");
        holdTotalLabel.setFont(
                holdTotalLabel.getFont().deriveFont(Font.BOLD)
        );

        gbc.gridx = 0;
        gbc.gridy = 5;
        form.add(totalTextLabel, gbc);

        gbc.gridx = 1;
        form.add(holdTotalLabel, gbc);


        JButton saveButton = new JButton("Save Hold Training");

        JPanel buttons = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        15,
                        5
                )
        );

        buttons.add(saveButton);

        saveButton.addActionListener(
                e -> saveHoldTraining()
        );


        javax.swing.event.DocumentListener holdListener =
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateHoldTotal();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateHoldTotal();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {

                        updateHoldTotal();
                    }
                };


        holdMinutesField.getDocument()
                .addDocumentListener(holdListener);

        holdSecondsField.getDocument()
                .addDocumentListener(holdListener);

        holdSetsField.getDocument()
                .addDocumentListener(holdListener);


        panel.add(form, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        updateHoldTotal();

        return panel;
    }


    // =========================================================
    // HISTORY CONTROLS
    // =========================================================

    private JPanel createUnifiedHistoryControls() {

        JPanel panel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        10,
                        8
                )
        );

        

        String today = formatDate(LocalDate.now());

        JComboBox<String> historyTypeBox =
                new JComboBox<>(
                        new String[] {
                                "Cardio Workout",
                                "Strength Training",
                                "Hold Training"
                        }
                );


        searchDateField = new JTextField(today, 10);
        weightHistoryDateField = new JTextField(today, 10);

        JButton viewButton = new JButton("View Workout");
        JButton viewAllButton = new JButton("View All");
        JButton clearButton = new JButton("Clear Cardio Data");


        panel.add(new JLabel("History Type:"));
        panel.add(historyTypeBox);

        panel.add(new JLabel("Workout Date:"));
        panel.add(searchDateField);

        panel.add(viewButton);
        panel.add(viewAllButton);
        panel.add(clearButton);


        historyTypeBox.addActionListener(
                e -> {

                    String selected =
                            (String)
                                    historyTypeBox
                                            .getSelectedItem();

                    clearButton.setVisible(
                            "Cardio Workout".equals(
                                    selected
                            )
                    );
                }
        );


        viewButton.addActionListener(
                e -> {

                    String selected =
                            (String)
                                    historyTypeBox
                                            .getSelectedItem();


                    if (
                            "Strength Training".equals(
                                    selected
                            )
                    ) {

                        weightHistoryDateField.setText(
                                searchDateField.getText()
                        );

                        viewWeightWorkoutByDate();

                    } else if (
                            "Hold Training".equals(
                                    selected
                            )
                    ) {

                        viewHoldWorkoutByDate();

                    } else {

                        viewWorkout();
                    }
                }
        );


        viewAllButton.addActionListener(
                e -> {

                    String selected =
                            (String)
                                    historyTypeBox
                                            .getSelectedItem();


                    if (
                            "Strength Training".equals(
                                    selected
                            )
                    ) {

                        refreshWeightTrainingTable();

                    } else if (
                            "Hold Training".equals(
                                    selected
                            )
                    ) {

                        refreshHoldTrainingTable();

                    } else {

                        refreshGraphs();
                    }
                }
        );


        clearButton.addActionListener(
                e -> clearAllWorkouts()
        );


        return panel;
    }

    // =========================================================
    // EXPORT DAILY WORKOUT REPORT
    // =========================================================

    private void exportDailyWorkoutReport() {

        try {

            LocalDate selectedDate =
                    parseDate(
                            searchDateField
                                    .getText()
                                    .trim()
                    );


            WorkoutPDFExporter exporter =
                    new WorkoutPDFExporter(
                            workoutDAO,
                            gymSessionDAO,
                            weightTrainingDAO,
                            holdTrainingDAO
                    );


            File reportFile =
                    exporter.exportDailyWorkout(
                            selectedDate
                    );


            JOptionPane.showMessageDialog(
                    this,
                    "Daily workout report created successfully!\n\n"
                            +
                    "File: "
                            +
                    reportFile.getAbsolutePath(),
                    "PDF Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not export the daily workout report.\n\n"
                            +
                    "Make sure the date is entered as MM-DD-YYYY.\n"
                            +
                    "Error: "
                            +
                    e.getMessage(),
                    "PDF Export Error",
                    JOptionPane.ERROR_MESSAGE
            );


            e.printStackTrace();
        }
    }


    // =========================================================
    // LEGACY HISTORY CONTROL BUILDER
    // =========================================================

    private JPanel createHistoryControls() {

        JPanel outer =
                new JPanel();


        outer.setLayout(
                new BoxLayout(
                        outer,
                        BoxLayout.Y_AXIS
                )
        );


        JPanel search =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );


        JLabel label =
                new JLabel(
                        "Workout Date:"
                );


        String today =
                formatDate(
                        LocalDate.now()
                );


        searchDateField =
                new JTextField(
                        today,
                        10
                );


        searchDateField.setForeground(
                Color.GRAY
        );


        searchDateField.addFocusListener(

                new java.awt.event.FocusAdapter() {

                    @Override
                    public void focusGained(
                            java.awt.event.FocusEvent e) {

                        if (
                                searchDateField
                                        .getText()
                                        .equals(
                                                today
                                        )
                        ) {

                            searchDateField.setText(
                                    ""
                            );


                            searchDateField.setForeground(
                                    Color.BLACK
                            );
                        }
                    }


                    @Override
                    public void focusLost(
                            java.awt.event.FocusEvent e) {

                        if (
                                searchDateField
                                        .getText()
                                        .trim()
                                        .isEmpty()
                        ) {

                            searchDateField.setText(
                                    today
                            );


                            searchDateField.setForeground(
                                    Color.GRAY
                            );
                        }
                    }
                }
        );


        JButton viewButton =
                new JButton(
                        "View Workout"
                );


        JButton clearButton =
                new JButton(
                        "Clear Data"
                );


        search.add(
                label
        );


        search.add(
                searchDateField
        );


        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                0
                        )
                );


        buttons.add(
                viewButton
        );


        buttons.add(
                clearButton
        );


        viewButton.addActionListener(
                e -> viewWorkout()
        );


        clearButton.addActionListener(
                e -> clearAllWorkouts()
        );


        outer.add(
                search
        );


        outer.add(
                buttons
        );


        return outer;
    }


    // =========================================================
    // WORKOUT DETAILS PANEL
    // =========================================================

    private JPanel createWorkoutDetailsPanel() {

        String[] columns = {

                "Cardio ID",
                "Workout ID",
                "Date",
                "Machine",
                "Minutes",
                "Calories"
        };


        tableModel =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column) {

                        return false;
                    }
                };


        detailTable =
                new JTable(
                        tableModel
                );


        detailTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );


        // =====================================================
        // HIDE IDs
        // =====================================================

        hideColumn(
                detailTable,
                0
        );


        hideColumn(
                detailTable,
                1
        );


        centerTable(
                detailTable
        );


        // =====================================================
        // ROW SELECTION
        // =====================================================

        detailTable
                .getSelectionModel()
                .addListSelectionListener(

                        e -> {

                            if (
                                    !e.getValueIsAdjusting()
                            ) {

                                int row =
                                        detailTable
                                                .getSelectedRow();


                                if (
                                        row != -1
                                ) {

                                    dateField.setText(
                                            tableModel
                                                    .getValueAt(
                                                            row,
                                                            2
                                                    )
                                                    .toString()
                                    );


                                    machineField.setText(
                                            tableModel
                                                    .getValueAt(
                                                            row,
                                                            3
                                                    )
                                                    .toString()
                                    );


                                    minutesField.setText(
                                            tableModel
                                                    .getValueAt(
                                                            row,
                                                            4
                                                    )
                                                    .toString()
                                    );


                                    caloriesField.setText(
                                            tableModel
                                                    .getValueAt(
                                                            row,
                                                            5
                                                    )
                                                    .toString()
                                    );
                                }
                            }
                        }
                );


        JScrollPane scroll =
                new JScrollPane(
                        detailTable
                );


        // =====================================================
        // DAILY SUMMARY
        // =====================================================

        JPanel summary =
                new JPanel(
                        new GridLayout(
                                1,
                                4,
                                20,
                                5
                        )
                );


        summary.setBorder(
                BorderFactory.createTitledBorder(
                        "Daily Summary"
                )
        );


        summaryDateLabel =
                new JLabel(
                        "Date: --",
                        SwingConstants.CENTER
                );


        summaryCaloriesLabel =
                new JLabel(
                        "Calories Burned: 0",
                        SwingConstants.CENTER
                );


        summaryMinutesLabel =
                new JLabel(
                        "Cardio Time: 0 minutes",
                        SwingConstants.CENTER
                );


        summaryExercisesLabel =
                new JLabel(
                        "Exercises: 0",
                        SwingConstants.CENTER
                );


        summary.add(
                summaryDateLabel
        );


        summary.add(
                summaryCaloriesLabel
        );


        summary.add(
                summaryMinutesLabel
        );


        summary.add(
                summaryExercisesLabel
        );


        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );


        panel.add(
                scroll,
                BorderLayout.CENTER
        );


        panel.add(
                summary,
                BorderLayout.SOUTH
        );


        return panel;
    }


    // =========================================================
    // STRENGTH TRAINING HISTORY PANEL
    // =========================================================

    private JPanel createWeightTrainingHistoryPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );


        JButton editButton =
                new JButton(
                        "Edit Selected Exercise"
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Exercise"
                );


        buttonPanel.add(
                editButton
        );


        buttonPanel.add(
                deleteButton
        );


        String[] columns = {

                "Weight ID",
                "Date",
                "Exercise",
                "Equipment",
                "Resistance",
                "Left",
                "Right",
                "Bar",
                "Total",
                "Assistance",
                "Sets",
                "Reps"
        };


        weightTrainingTableModel =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column) {

                        return false;
                    }
                };


        weightTrainingTable =
                new JTable(
                        weightTrainingTableModel
                );


        weightTrainingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );


        weightTrainingTable.setRowHeight(
                24
        );


        hideColumn(
                weightTrainingTable,
                0
        );


        centerTable(
                weightTrainingTable
        );


        JScrollPane scroll =
                new JScrollPane(
                        weightTrainingTable
                );


        editButton.addActionListener(
                e -> editSelectedWeightTraining()
        );


        deleteButton.addActionListener(
                e -> deleteSelectedWeightTraining()
        );


        panel.add(
                buttonPanel,
                BorderLayout.NORTH
        );


        panel.add(
                scroll,
                BorderLayout.CENTER
        );


        return panel;
    }


    // =========================================================
    // HOLD TRAINING HISTORY PANEL
    // =========================================================

    private JPanel createHoldTrainingHistoryPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );


        JButton editButton =
                new JButton(
                        "Edit Selected Hold"
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Hold"
                );


        buttonPanel.add(
                editButton
        );


        buttonPanel.add(
                deleteButton
        );


        String[] columns = {

                "Hold ID",
                "Date",
                "Exercise",
                "Min/Set",
                "Sec/Set",
                "Sets",
                "Total"
        };


        holdTrainingTableModel =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column) {

                        return false;
                    }
                };


        holdTrainingTable =
                new JTable(
                        holdTrainingTableModel
                );


        holdTrainingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );


        holdTrainingTable.setRowHeight(
                24
        );


        hideColumn(
                holdTrainingTable,
                0
        );


        centerTable(
                holdTrainingTable
        );


        JScrollPane scroll =
                new JScrollPane(
                        holdTrainingTable
                );


        editButton.addActionListener(
                e -> editSelectedHoldTraining()
        );


        deleteButton.addActionListener(
                e -> deleteSelectedHoldTraining()
        );


        panel.add(
                buttonPanel,
                BorderLayout.NORTH
        );


        panel.add(
                scroll,
                BorderLayout.CENTER
        );


        return panel;
    }


    // =========================================================
    // GYM HISTORY PANEL
    // =========================================================

    private JPanel createGymHistoryPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        // =====================================================
        // STATUS
        // =====================================================

        gymStatusLabel =
                new JLabel(
                        "Current Status: Not Checked In",
                        SwingConstants.CENTER
                );


        gymStatusLabel.setFont(
                gymStatusLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD,
                                16f
                        )
        );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Session"
                );


        JPanel top =
                new JPanel();


        top.setLayout(
                new BoxLayout(
                        top,
                        BoxLayout.Y_AXIS
                )
        );


        gymStatusLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        deleteButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        top.add(
                Box.createVerticalStrut(
                        8
                )
        );


        top.add(
                gymStatusLabel
        );


        top.add(
                Box.createVerticalStrut(
                        8
                )
        );


        top.add(
                deleteButton
        );


        top.add(
                Box.createVerticalStrut(
                        8
                )
        );


        // =====================================================
        // GYM TABLE
        // =====================================================

        String[] columns = {

                "Session ID",
                "Date",
                "Day",
                "Check In",
                "Check Out",
                "Hr",
                "Min"
        };


        gymSessionTableModel =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column) {

                        return false;
                    }
                };


        gymSessionTable =
                new JTable(
                        gymSessionTableModel
                );


        gymSessionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );


        gymSessionTable.setRowHeight(
                24
        );


        hideColumn(
                gymSessionTable,
                0
        );


        centerTable(
                gymSessionTable
        );


        // =====================================================
        // COLUMN WIDTHS
        // =====================================================

        gymSessionTable
                .getColumnModel()
                .getColumn(1)
                .setPreferredWidth(
                        200
                );


        gymSessionTable
                .getColumnModel()
                .getColumn(2)
                .setPreferredWidth(
                        200
                );


        gymSessionTable
                .getColumnModel()
                .getColumn(3)
                .setPreferredWidth(
                        200
                );


        gymSessionTable
                .getColumnModel()
                .getColumn(4)
                .setPreferredWidth(
                        100
                );


        gymSessionTable
                .getColumnModel()
                .getColumn(5)
                .setPreferredWidth(
                        100
                );


        JScrollPane scroll =
                new JScrollPane(
                        gymSessionTable
                );


        deleteButton.addActionListener(
                e -> deleteSelectedGymSession()
        );


        panel.add(
                top,
                BorderLayout.NORTH
        );


        panel.add(
                scroll,
                BorderLayout.CENTER
        );


        return panel;
    }


    // =========================================================
    // HIDE TABLE COLUMN
    // =========================================================

    private void hideColumn(
            JTable table,
            int columnIndex) {

        table
                .getColumnModel()
                .getColumn(
                        columnIndex
                )
                .setMinWidth(
                        0
                );


        table
                .getColumnModel()
                .getColumn(
                        columnIndex
                )
                .setMaxWidth(
                        0
                );


        table
                .getColumnModel()
                .getColumn(
                        columnIndex
                )
                .setPreferredWidth(
                        0
                );
    }


    // =========================================================
    // CENTER TABLE CONTENT
    // =========================================================

    private void centerTable(
            JTable table) {

        DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer();


        renderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );


        for (
                int i = 0;
                i < table.getColumnCount();
                i++
        ) {

            table
                    .getColumnModel()
                    .getColumn(
                            i
                    )
                    .setCellRenderer(
                            renderer
                    );
        }
    }


    // =========================================================
    // DATE / TIME
    // =========================================================

    private String formatDate(
            LocalDate date) {

        return date.format(
                DATE_FORMAT
        );
    }


    private LocalDate parseDate(
            String text) {

        return LocalDate.parse(
                text.trim(),
                DATE_FORMAT
        );
    }


    private LocalTime parseTime(
            String text) {

        if (
                text == null
                        ||
                text.trim()
                        .isEmpty()
        ) {

            throw new IllegalArgumentException(
                    "Time cannot be empty."
            );
        }


        return LocalTime.parse(
                text.trim()
                        .toUpperCase(),
                TIME_FORMAT
        );
    }


    // =========================================================
    // SAVE CARDIO
    // =========================================================

    private void saveWorkout() {

        try {

            LocalDate date =
                    parseDate(
                            dateField
                                    .getText()
                    );


            String machine =
                    machineField
                            .getText()
                            .trim();


            int minutes =
                    Integer.parseInt(
                            minutesField
                                    .getText()
                                    .trim()
                    );


            int calories =
                    Integer.parseInt(
                            caloriesField
                                    .getText()
                                    .trim()
                    );


            if (
                    machine.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a cardio machine."
                );


                return;
            }


            Workout workout =
                    new Workout(
                            date,
                            machine,
                            minutes,
                            calories
                    );


            workoutDAO.saveWorkout(
                    workout
            );


            refreshWorkoutTable(
                    date
            );


            updateDailySummary(
                    date
            );


            totalLabel.setText(
                    "Total Calories: "
                            + workoutDAO
                            .getTotalCaloriesForDate(
                                    date
                            )
            );


            searchDateField.setText(
                    formatDate(
                            date
                    )
            );


            searchDateField.setForeground(
                    Color.BLACK
            );


            machineField.setText(
                    ""
            );


            minutesField.setText(
                    ""
            );


            caloriesField.setText(
                    ""
            );


            // Update all graphs including Machine Comparison
            refreshGraphs();


            JOptionPane.showMessageDialog(
                    this,
                    "Workout saved successfully!"
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid workout data.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // VIEW WORKOUT
    // =========================================================

    private void viewWorkout() {

        try {

            LocalDate date =
                    parseDate(
                            searchDateField
                                    .getText()
                    );


            // Cardio history is independent from weight history.

            refreshWorkoutTable(
                    date
            );


            if (
                    tableModel.getRowCount()
                            == 0
            ) {

                clearDailySummary();

                totalLabel.setText(
                        "Total Calories: 0"
                );

            } else {

                updateDailySummary(
                        date
                );

                totalLabel.setText(
                        "Total Calories: "
                                + workoutDAO
                                .getTotalCaloriesForDate(
                                        date
                                )
                );
            }


            if (
                    tableModel.getRowCount() == 0
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "No cardio workout found for "
                                + formatDate(date)
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter date as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // REFRESH WEIGHT TRAINING TABLE FOR SELECTED DATE
    // =========================================================

    private void refreshWeightTrainingTableForDate(
            LocalDate date) {

        List<WeightTraining> workouts =
                weightTrainingDAO
                        .getWeightTrainingByDate(
                                date
                        );


        weightTrainingTableModel.setRowCount(
                0
        );


        for (
                WeightTraining workout : workouts
        ) {

            addWeightTrainingRow(
                    workout
            );
        }
    }


    // =========================================================
    // ADD WEIGHT TRAINING ROW
    // =========================================================

    private void addWeightTrainingRow(
            WeightTraining workout) {

        String equipment =
                workout.getEquipment();


        boolean weightMode =
                "Weights".equalsIgnoreCase(
                        equipment
                );


        boolean bandMode =
                "Resistance Band".equalsIgnoreCase(
                        equipment
                );


        boolean cableMode =
                "Cable Machine".equalsIgnoreCase(
                        equipment
                );


        boolean assistedMode =
                "Assisted Machine".equalsIgnoreCase(
                        equipment
                );


        Object[] row = {

                workout.getWeightId(),

                formatDate(
                        workout.getWorkoutDate()
                ),

                workout.getExercise(),

                equipment,

                bandMode
                        ? workout.getBandResistance()
                        : "",

                (
                        weightMode
                                ||
                        cableMode
                )
                        ? formatWeight(
                                workout.getLeftWeight()
                        )
                        : "",

                (
                        weightMode
                                ||
                        cableMode
                )
                        ? formatWeight(
                                workout.getRightWeight()
                        )
                        : "",

                weightMode
                        ? formatWeight(
                                workout.getBarWeight()
                        )
                        : "",

                (
                        weightMode
                                ||
                        cableMode
                )
                        ? formatWeight(
                                workout.getTotalWeight()
                        )
                        : "",

                assistedMode
                        ? formatWeight(
                                workout.getAssistanceWeight()
                        )
                        : "",

                workout.getSets(),

                workout.getReps()
        };


        weightTrainingTableModel.addRow(
                row
        );
    }


    // =========================================================
    // UPDATE CARDIO
    // =========================================================

    private void updateSelectedWorkout() {

        int row =
                detailTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a workout first."
            );


            return;
        }


        try {

            int cardioId =
                    Integer.parseInt(
                            tableModel
                                    .getValueAt(
                                            row,
                                            0
                                    )
                                    .toString()
                    );


            String machine =
                    machineField
                            .getText()
                            .trim();


            int minutes =
                    Integer.parseInt(
                            minutesField
                                    .getText()
                                    .trim()
                    );


            int calories =
                    Integer.parseInt(
                            caloriesField
                                    .getText()
                                    .trim()
                    );


            LocalDate date =
                    parseDate(
                            dateField
                                    .getText()
                    );


            boolean success =
                    workoutDAO
                            .updateCardioDetail(
                                    cardioId,
                                    machine,
                                    minutes,
                                    calories
                            );


            if (
                    success
            ) {

                refreshWorkoutTable(
                        date
                );


                updateDailySummary(
                        date
                );


                totalLabel.setText(
                        "Total Calories: "
                                + workoutDAO
                                .getTotalCaloriesForDate(
                                        date
                                )
                );


                refreshGraphs();


                JOptionPane.showMessageDialog(
                        this,
                        "Workout updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Workout could not be updated."
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not update workout.",
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // DELETE CARDIO
    // =========================================================

    private void deleteSelectedWorkout() {

        int row =
                detailTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a workout first."
            );


            return;
        }


        int cardioId =
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        String dateText =
                tableModel
                        .getValueAt(
                                row,
                                2
                        )
                        .toString();


        String machine =
                tableModel
                        .getValueAt(
                                row,
                                3
                        )
                        .toString();


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this workout?\n\n"
                                + "Date: "
                                + dateText
                                + "\n"
                                + "Machine: "
                                + machine,
                        "Delete Workout",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                workoutDAO
                        .deleteCardioDetail(
                                cardioId
                        )
        ) {

            LocalDate date =
                    parseDate(
                            dateText
                    );


            refreshWorkoutTable(
                    date
            );


            if (
                    tableModel.getRowCount()
                            == 0
            ) {

                clearDailySummary();


                totalLabel.setText(
                        "Total Calories: 0"
                );

            } else {

                updateDailySummary(
                        date
                );


                totalLabel.setText(
                        "Total Calories: "
                                + workoutDAO
                                .getTotalCaloriesForDate(
                                        date
                                )
                );
            }


            refreshGraphs();


            JOptionPane.showMessageDialog(
                    this,
                    "Workout deleted successfully!"
            );
        }
    }


    // =========================================================
    // UPDATE WEIGHT TOTALS
    // =========================================================

    private void updateWeightTotals() {

        double left =
                parseWeightField(
                        leftWeightField
                );

        double right =
                parseWeightField(
                        rightWeightField
                );

        double bar =
                parseWeightField(
                        barWeightField
                );


        double plateWeight =
                left + right;


        double totalWeight =
                plateWeight + bar;


        plateWeightLabel.setText(
                formatWeight(
                        plateWeight
                )
                        + " lbs"
        );


        weightTotalLabel.setText(
                formatWeight(
                        totalWeight
                )
                        + " lbs"
        );
    }


    // =========================================================
    // PARSE OPTIONAL WEIGHT FIELD
    // =========================================================

    private double parseWeightField(
            JTextField field) {

        if (
                field == null
                        ||
                field.getText()
                        .trim()
                        .isEmpty()
        ) {

            return 0.0;
        }


        try {

            return Double.parseDouble(
                    field.getText()
                            .trim()
            );

        } catch (NumberFormatException e) {

            return 0.0;
        }
    }


    // =========================================================
    // FORMAT WEIGHT
    // =========================================================

    private String formatWeight(
            double value) {

        if (
                Math.abs(
                        value - Math.rint(value)
                ) < 0.000001
        ) {

            return String.format(
                    Locale.US,
                    "%.0f",
                    value
            );
        }


        return String.format(
                Locale.US,
                "%.2f",
                value
        )
                .replaceAll(
                        "0+$",
                        ""
                )
                .replaceAll(
                        "\\.$",
                        ""
                );
    }


    // =========================================================
    // SAVE WEIGHT TRAINING
    // =========================================================

    private void saveWeightTraining() {

        try {

            LocalDate date =
                    parseDate(
                            weightDateField
                                    .getText()
                    );


            String exercise =
                    exerciseField
                            .getText()
                            .trim();


            int sets =
                    Integer.parseInt(
                            setsField
                                    .getText()
                                    .trim()
                    );


            int reps =
                    Integer.parseInt(
                            repsField
                                    .getText()
                                    .trim()
                    );


            if (
                    exercise.isEmpty()
                            ||
                    sets <= 0
                            ||
                    reps <= 0
            ) {

                throw new IllegalArgumentException();
            }


            String equipment =
                    (String)
                            weightEquipmentBox
                                    .getSelectedItem();


            WeightTraining workout;


            if (
                    "Resistance Band".equals(
                            equipment
                    )
            ) {

                String bandResistance =
                        (String)
                                bandResistanceBox
                                        .getSelectedItem();


                workout =
                        new WeightTraining(
                                date,
                                exercise,
                                bandResistance,
                                sets,
                                reps
                        );

            } else if (
                    "Body Weight".equals(
                            equipment
                    )
            ) {

                workout =
                        new WeightTraining(
                                date,
                                exercise,
                                sets,
                                reps
                        );

            } else if (
                    "Cable Machine".equals(
                            equipment
                    )
            ) {

                double left =
                        Double.parseDouble(
                                leftWeightField
                                        .getText()
                                        .trim()
                        );


                double right =
                        Double.parseDouble(
                                rightWeightField
                                        .getText()
                                        .trim()
                        );


                if (
                        left < 0
                                ||
                        right < 0
                ) {

                    throw new IllegalArgumentException();
                }


                workout =
                        new WeightTraining(
                                date,
                                exercise,
                                left,
                                right,
                                sets,
                                reps,
                                true
                        );

            } else if (
                    "Assisted Machine".equals(
                            equipment
                    )
            ) {

                double assistanceWeight =
                        Double.parseDouble(
                                assistanceWeightField
                                        .getText()
                                        .trim()
                        );


                if (
                        assistanceWeight < 0
                ) {

                    throw new IllegalArgumentException();
                }


                workout =
                        new WeightTraining(
                                date,
                                exercise,
                                assistanceWeight,
                                sets,
                                reps,
                                true,
                                true
                        );

            } else {

                double left =
                        Double.parseDouble(
                                leftWeightField
                                        .getText()
                                        .trim()
                        );


                double right =
                        Double.parseDouble(
                                rightWeightField
                                        .getText()
                                        .trim()
                        );


                double bar =
                        parseWeightField(
                                barWeightField
                        );


                if (
                        left < 0
                                ||
                        right < 0
                                ||
                        bar < 0
                ) {

                    throw new IllegalArgumentException();
                }


                workout =
                        new WeightTraining(
                                date,
                                exercise,
                                left,
                                right,
                                bar,
                                sets,
                                reps
                        );
            }


            if (
                    weightTrainingDAO
                            .saveWeightTraining(
                                    workout
                            )
            ) {

                weightHistoryDateField.setText(
                        formatDate(
                                date
                        )
                );


                searchDateField.setText(
                        formatDate(
                                date
                        )
                );


                refreshWeightTrainingTableForDate(
                        date
                );


                exerciseField.setText(
                        ""
                );


                leftWeightField.setText(
                        "0"
                );


                rightWeightField.setText(
                        "0"
                );


                barWeightField.setText(
                        ""
                );


                assistanceWeightField.setText(
                        "0"
                );


                setsField.setText(
                        ""
                );


                repsField.setText(
                        ""
                );


                updateWeightTotals();


                weightProgressPanel.loadExercises();


                JOptionPane.showMessageDialog(
                        this,
                        "Strength training saved successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not save strength training.",
                        "Strength Training Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid strength-training data.\n"
                            + "Date: MM-DD-YYYY\n"
                            + "Weights/Cable Machine: use numeric weights\n"
                            + "Resistance Band: choose a resistance level\n"
                            + "Body Weight: sets and reps only\n"
                            + "Assisted Machine: enter the assistance weight\n"
                            + "Sets/Reps: whole numbers greater than 0",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // REFRESH WEIGHT TRAINING TABLE
    // =========================================================

    private void refreshWeightTrainingTable() {

        List<WeightTraining> workouts =
                weightTrainingDAO
                        .getAllWeightTraining();


        weightTrainingTableModel.setRowCount(
                0
        );


        for (
                WeightTraining workout : workouts
        ) {

            addWeightTrainingRow(
                    workout
            );
        }
    }


    // =========================================================
    // VIEW WEIGHT WORKOUT BY DATE
    // =========================================================

    private void viewWeightWorkoutByDate() {

        try {

            LocalDate selectedDate =
                    parseDate(
                            weightHistoryDateField
                                    .getText()
                                    .trim()
                    );


            List<WeightTraining> workouts =
                    weightTrainingDAO
                            .getWeightTrainingByDate(
                                    selectedDate
                            );


            weightTrainingTableModel.setRowCount(
                    0
            );


            for (
                    WeightTraining workout : workouts
            ) {

                addWeightTrainingRow(
                        workout
                );
            }


            if (
                    workouts.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "No weight workout found for "
                                + formatDate(
                                        selectedDate
                                )
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the weight date as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // DELETE WEIGHT TRAINING
    // =========================================================
    // EDIT WEIGHT TRAINING
    // =========================================================

    private void editSelectedWeightTraining() {

        int row =
                weightTrainingTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a weight-training entry first."
            );

            return;
        }


        int detailId =
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        JTextField dateEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        1
                                )
                                .toString()
                );


        JTextField exerciseEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        2
                                )
                                .toString()
                );


        JComboBox<String> equipmentEdit =
                new JComboBox<>(
                        new String[] {
                                "Weights",
                                "Resistance Band",
                                "Body Weight",
                                "Cable Machine",
                                "Assisted Machine"
                        }
                );


        equipmentEdit.setSelectedItem(
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                3
                        )
                        .toString()
        );


        JComboBox<String> resistanceEdit =
                new JComboBox<>(
                        new String[] {
                                "Light",
                                "Medium",
                                "Heavy",
                                "Extra Heavy"
                        }
                );


        String existingResistance =
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                4
                        )
                        .toString();


        if (
                !existingResistance.isEmpty()
        ) {

            resistanceEdit.setSelectedItem(
                    existingResistance
            );
        }


        JTextField leftEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        5
                                )
                                .toString()
                );


        JTextField rightEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        6
                                )
                                .toString()
                );


        JTextField barEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        7
                                )
                                .toString()
                );


        JTextField assistanceEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        9
                                )
                                .toString()
                );


        JTextField setsEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        10
                                )
                                .toString()
                );


        JTextField repsEdit =
                new JTextField(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        11
                                )
                                .toString()
                );


        JPanel form =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                8,
                                8
                        )
                );


        form.add(
                new JLabel(
                        "Date (MM-DD-YYYY):"
                )
        );

        form.add(
                dateEdit
        );


        form.add(
                new JLabel(
                        "Exercise:"
                )
        );

        form.add(
                exerciseEdit
        );


        form.add(
                new JLabel(
                        "Equipment:"
                )
        );

        form.add(
                equipmentEdit
        );


        form.add(
                new JLabel(
                        "Band Resistance:"
                )
        );

        form.add(
                resistanceEdit
        );


        form.add(
                new JLabel(
                        "Left Weight:"
                )
        );

        form.add(
                leftEdit
        );


        form.add(
                new JLabel(
                        "Right Weight:"
                )
        );

        form.add(
                rightEdit
        );


        form.add(
                new JLabel(
                        "Bar Weight:"
                )
        );

        form.add(
                barEdit
        );


        form.add(
                new JLabel(
                        "Assistance Weight:"
                )
        );

        form.add(
                assistanceEdit
        );


        form.add(
                new JLabel(
                        "Sets:"
                )
        );

        form.add(
                setsEdit
        );


        form.add(
                new JLabel(
                        "Reps:"
                )
        );

        form.add(
                repsEdit
        );


        Runnable updateEditMode =
                () -> {

                    String selectedEquipment =
                            (String)
                                    equipmentEdit
                                            .getSelectedItem();


                    boolean weights =
                            "Weights".equals(
                                    selectedEquipment
                            );


                    boolean band =
                            "Resistance Band".equals(
                                    selectedEquipment
                            );


                    boolean cable =
                            "Cable Machine".equals(
                                    selectedEquipment
                            );


                    boolean assisted =
                            "Assisted Machine".equals(
                                    selectedEquipment
                            );


                    boolean leftRightEnabled =
                            weights
                                    ||
                            cable;


                    resistanceEdit.setEnabled(
                            band
                    );


                    leftEdit.setEnabled(
                            leftRightEnabled
                    );


                    rightEdit.setEnabled(
                            leftRightEnabled
                    );


                    barEdit.setEnabled(
                            weights
                    );


                    assistanceEdit.setEnabled(
                            assisted
                    );


                    if (
                            !leftRightEnabled
                    ) {

                        leftEdit.setText(
                                ""
                        );


                        rightEdit.setText(
                                ""
                        );
                    }


                    if (
                            !weights
                    ) {

                        barEdit.setText(
                                ""
                        );
                    }


                    if (
                            !assisted
                    ) {

                        assistanceEdit.setText(
                                ""
                        );
                    }
                };


        equipmentEdit.addActionListener(
                e -> updateEditMode.run()
        );


        updateEditMode.run();


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        form,
                        "Edit Weight Training",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );


        if (
                choice != JOptionPane.OK_OPTION
        ) {

            return;
        }


        try {

            LocalDate date =
                    parseDate(
                            dateEdit
                                    .getText()
                                    .trim()
                    );


            String exercise =
                    exerciseEdit
                            .getText()
                            .trim();


            int sets =
                    Integer.parseInt(
                            setsEdit
                                    .getText()
                                    .trim()
                    );


            int reps =
                    Integer.parseInt(
                            repsEdit
                                    .getText()
                                    .trim()
                    );


            if (
                    exercise.isEmpty()
                            ||
                    sets <= 0
                            ||
                    reps <= 0
            ) {

                throw new IllegalArgumentException();
            }


            String equipment =
                    (String)
                            equipmentEdit
                                    .getSelectedItem();


            boolean band =
                    "Resistance Band".equals(
                            equipment
                    );


            boolean weights =
                    "Weights".equals(
                            equipment
                    );


            boolean cable =
                    "Cable Machine".equals(
                            equipment
                    );


            boolean assisted =
                    "Assisted Machine".equals(
                            equipment
                    );


            double left =
                    0.0;


            double right =
                    0.0;


            double bar =
                    0.0;


            double total =
                    0.0;


            double assistanceWeight =
                    0.0;


            String bandResistance =
                    null;


            if (
                    band
            ) {

                bandResistance =
                        (String)
                                resistanceEdit
                                        .getSelectedItem();

            } else if (
                    assisted
            ) {

                assistanceWeight =
                        Double.parseDouble(
                                assistanceEdit
                                        .getText()
                                        .trim()
                        );


                if (
                        assistanceWeight < 0
                ) {

                    throw new IllegalArgumentException();
                }

            } else if (
                    weights
                            ||
                    cable
            ) {

                left =
                        Double.parseDouble(
                                leftEdit
                                        .getText()
                                        .trim()
                        );


                right =
                        Double.parseDouble(
                                rightEdit
                                        .getText()
                                        .trim()
                        );


                if (
                        weights
                ) {

                    bar =
                            barEdit
                                    .getText()
                                    .trim()
                                    .isEmpty()
                                    ? 0.0
                                    : Double.parseDouble(
                                            barEdit
                                                    .getText()
                                                    .trim()
                                    );
                }


                if (
                        left < 0
                                ||
                        right < 0
                                ||
                        bar < 0
                ) {

                    throw new IllegalArgumentException();
                }


                total =
                        left
                                +
                        right
                                +
                        bar;
            }


            if (
                    weightTrainingDAO
                            .updateWeightTraining(
                                    detailId,
                                    date,
                                    exercise,
                                    left,
                                    right,
                                    bar,
                                    total,
                                    sets,
                                    reps,
                                    bandResistance,
                                    equipment,
                                    assistanceWeight
                            )
            ) {

                weightHistoryDateField.setText(
                        formatDate(
                                date
                        )
                );


                searchDateField.setText(
                        formatDate(
                                date
                        )
                );


                viewWeightWorkoutByDate();


                weightProgressPanel.loadExercises();


                JOptionPane.showMessageDialog(
                        this,
                        "Weight-training entry updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update weight-training entry.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid weight-training data.\n"
                            + "Date: MM-DD-YYYY\n"
                            + "Weights/Cable Machine: numbers such as 45 or 22.5\n"
                            + "Resistance Band: choose Light, Medium, Heavy, or Extra Heavy\n"
                            + "Body Weight: only sets and reps are required\n"
                            + "Sets/Reps: whole numbers greater than 0",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================

    private void deleteSelectedWeightTraining() {

        int row =
                weightTrainingTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a weight-training entry first."
            );

            return;
        }


        int weightId =
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        String date =
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                1
                        )
                        .toString();


        String exercise =
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                2
                        )
                        .toString();


        String total =
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                6
                        )
                        .toString();


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this weight-training entry?\n\n"
                                + "Date: "
                                + date
                                + "\n"
                                + "Exercise: "
                                + exercise
                                + "\n"
                                + "Total Weight: "
                                + total
                                + " lbs",
                        "Delete Weight Training",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice != JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                weightTrainingDAO
                        .deleteWeightTraining(
                                weightId
                        )
        ) {

            refreshWeightTrainingTable();


            weightProgressPanel.loadExercises();


            JOptionPane.showMessageDialog(
                    this,
                    "Weight-training entry deleted successfully!"
            );
        }
    }



    // =========================================================
    // UPDATE HOLD TOTAL
    // =========================================================

    private void updateHoldTotal() {

        int minutes =
                parseOptionalIntField(
                        holdMinutesField
                );

        int seconds =
                parseOptionalIntField(
                        holdSecondsField
                );

        int sets =
                parseOptionalIntField(
                        holdSetsField
                );

        int totalSeconds =
                (
                        minutes * 60
                                + seconds
                )
                        * sets;


        if (
                holdTotalLabel != null
        ) {

            holdTotalLabel.setText(
                    formatHoldTime(
                            totalSeconds
                    )
            );
        }
    }


    // =========================================================
    // PARSE OPTIONAL INTEGER FIELD
    // =========================================================

    private int parseOptionalIntField(
            JTextField field) {

        if (
                field == null
                        ||
                field.getText()
                        .trim()
                        .isEmpty()
        ) {

            return 0;
        }


        try {

            return Integer.parseInt(
                    field.getText()
                            .trim()
            );

        } catch (NumberFormatException e) {

            return 0;
        }
    }


    // =========================================================
    // FORMAT HOLD TIME
    // =========================================================

    private String formatHoldTime(
            int totalSeconds) {

        int minutes =
                totalSeconds
                        / 60;

        int seconds =
                totalSeconds
                        % 60;


        return minutes
                + " min "
                + seconds
                + " sec";
    }


    // =========================================================
    // SAVE HOLD TRAINING
    // =========================================================

    private void saveHoldTraining() {

        try {

            LocalDate date =
                    parseDate(
                            holdDateField
                                    .getText()
                    );


            String exercise =
                    holdExerciseField
                            .getText()
                            .trim();


            int minutes =
                    Integer.parseInt(
                            holdMinutesField
                                    .getText()
                                    .trim()
                    );


            int seconds =
                    Integer.parseInt(
                            holdSecondsField
                                    .getText()
                                    .trim()
                    );


            int sets =
                    Integer.parseInt(
                            holdSetsField
                                    .getText()
                                    .trim()
                    );


            if (
                    exercise.isEmpty()
                            ||
                    minutes < 0
                            ||
                    seconds < 0
                            ||
                    seconds > 59
                            ||
                    (
                            minutes == 0
                                    &&
                            seconds == 0
                    )
                            ||
                    sets <= 0
            ) {

                throw new IllegalArgumentException();
            }


            HoldTraining workout =
                    new HoldTraining(
                            date,
                            exercise,
                            minutes,
                            seconds,
                            sets
                    );


            if (
                    holdTrainingDAO
                            .saveHoldTraining(
                                    workout
                            )
            ) {

                searchDateField.setText(
                        formatDate(
                                date
                        )
                );


                refreshHoldTrainingTableForDate(
                        date
                );


                holdExerciseField.setText(
                        ""
                );

                holdMinutesField.setText(
                        "0"
                );

                holdSecondsField.setText(
                        "0"
                );

                holdSetsField.setText(
                        ""
                );


                updateHoldTotal();


                holdProgressPanel.loadExercises();


                JOptionPane.showMessageDialog(
                        this,
                        "Hold training saved successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not save hold training.",
                        "Hold Training Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid hold-training data.\n"
                            + "Date: MM-DD-YYYY\n"
                            + "Minutes: 0 or greater\n"
                            + "Seconds: 0-59\n"
                            + "Sets: whole number greater than 0",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // REFRESH ALL HOLD TRAINING
    // =========================================================

    private void refreshHoldTrainingTable() {

        List<HoldTraining> workouts =
                holdTrainingDAO
                        .getAllHoldTraining();


        holdTrainingTableModel.setRowCount(
                0
        );


        for (
                HoldTraining workout : workouts
        ) {

            addHoldTrainingRow(
                    workout
            );
        }
    }


    // =========================================================
    // REFRESH HOLD TRAINING FOR DATE
    // =========================================================

    private void refreshHoldTrainingTableForDate(
            LocalDate date) {

        List<HoldTraining> workouts =
                holdTrainingDAO
                        .getHoldTrainingByDate(
                                date
                        );


        holdTrainingTableModel.setRowCount(
                0
        );


        for (
                HoldTraining workout : workouts
        ) {

            addHoldTrainingRow(
                    workout
            );
        }
    }


    // =========================================================
    // VIEW HOLD WORKOUT BY DATE
    // =========================================================

    private void viewHoldWorkoutByDate() {

        try {

            LocalDate selectedDate =
                    parseDate(
                            searchDateField
                                    .getText()
                                    .trim()
                    );


            List<HoldTraining> workouts =
                    holdTrainingDAO
                            .getHoldTrainingByDate(
                                    selectedDate
                            );


            holdTrainingTableModel.setRowCount(
                    0
            );


            for (
                    HoldTraining workout : workouts
            ) {

                addHoldTrainingRow(
                        workout
                );
            }


            if (
                    workouts.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "No hold workout found for "
                                + formatDate(
                                        selectedDate
                                )
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the hold date as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // ADD HOLD ROW
    // =========================================================

    private void addHoldTrainingRow(
            HoldTraining workout) {

        Object[] row = {

                workout.getDetailId(),

                formatDate(
                        workout.getWorkoutDate()
                ),

                workout.getExercise(),

                workout.getMinutes(),

                workout.getSeconds(),

                workout.getSets(),

                workout.getFormattedTotalTime()
        };


        holdTrainingTableModel.addRow(
                row
        );
    }


    // =========================================================
    // EDIT HOLD TRAINING
    // =========================================================

    private void editSelectedHoldTraining() {

        int row =
                holdTrainingTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a hold-training entry first."
            );

            return;
        }


        int detailId =
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        JTextField dateEdit =
                new JTextField(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        1
                                )
                                .toString()
                );


        JTextField exerciseEdit =
                new JTextField(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        2
                                )
                                .toString()
                );


        JTextField minutesEdit =
                new JTextField(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        3
                                )
                                .toString()
                );


        JTextField secondsEdit =
                new JTextField(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        4
                                )
                                .toString()
                );


        JTextField setsEdit =
                new JTextField(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        5
                                )
                                .toString()
                );


        JPanel form =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                8,
                                8
                        )
                );


        form.add(
                new JLabel(
                        "Date (MM-DD-YYYY):"
                )
        );

        form.add(
                dateEdit
        );


        form.add(
                new JLabel(
                        "Exercise:"
                )
        );

        form.add(
                exerciseEdit
        );


        form.add(
                new JLabel(
                        "Minutes Per Set:"
                )
        );

        form.add(
                minutesEdit
        );


        form.add(
                new JLabel(
                        "Seconds Per Set:"
                )
        );

        form.add(
                secondsEdit
        );


        form.add(
                new JLabel(
                        "Sets:"
                )
        );

        form.add(
                setsEdit
        );


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        form,
                        "Edit Hold Training",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );


        if (
                choice != JOptionPane.OK_OPTION
        ) {

            return;
        }


        try {

            LocalDate date =
                    parseDate(
                            dateEdit.getText()
                                    .trim()
                    );


            String exercise =
                    exerciseEdit
                            .getText()
                            .trim();


            int minutes =
                    Integer.parseInt(
                            minutesEdit
                                    .getText()
                                    .trim()
                    );


            int seconds =
                    Integer.parseInt(
                            secondsEdit
                                    .getText()
                                    .trim()
                    );


            int sets =
                    Integer.parseInt(
                            setsEdit
                                    .getText()
                                    .trim()
                    );


            if (
                    exercise.isEmpty()
                            ||
                    minutes < 0
                            ||
                    seconds < 0
                            ||
                    seconds > 59
                            ||
                    (
                            minutes == 0
                                    &&
                            seconds == 0
                    )
                            ||
                    sets <= 0
            ) {

                throw new IllegalArgumentException();
            }


            int totalSeconds =
                    (
                            minutes * 60
                                    + seconds
                    )
                            * sets;


            if (
                    holdTrainingDAO
                            .updateHoldTraining(
                                    detailId,
                                    date,
                                    exercise,
                                    minutes,
                                    seconds,
                                    sets,
                                    totalSeconds
                            )
            ) {

                searchDateField.setText(
                        formatDate(
                                date
                        )
                );


                refreshHoldTrainingTableForDate(
                        date
                );


                holdProgressPanel.loadExercises();


                JOptionPane.showMessageDialog(
                        this,
                        "Hold-training entry updated successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update hold-training entry.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid hold-training data.\n"
                            + "Date: MM-DD-YYYY\n"
                            + "Seconds must be 0-59.\n"
                            + "Sets must be greater than 0.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // DELETE HOLD TRAINING
    // =========================================================

    private void deleteSelectedHoldTraining() {

        int row =
                holdTrainingTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a hold-training entry first."
            );

            return;
        }


        int detailId =
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        String date =
                holdTrainingTableModel
                        .getValueAt(
                                row,
                                1
                        )
                        .toString();


        String exercise =
                holdTrainingTableModel
                        .getValueAt(
                                row,
                                2
                        )
                        .toString();


        String total =
                holdTrainingTableModel
                        .getValueAt(
                                row,
                                6
                        )
                        .toString();


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this hold-training entry?\n\n"
                                + "Date: "
                                + date
                                + "\n"
                                + "Exercise: "
                                + exercise
                                + "\n"
                                + "Total Hold Time: "
                                + total,
                        "Delete Hold Training",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice != JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                holdTrainingDAO
                        .deleteHoldTraining(
                                detailId
                        )
        ) {

            refreshHoldTrainingTable();


            holdProgressPanel.loadExercises();


            JOptionPane.showMessageDialog(
                    this,
                    "Hold-training entry deleted successfully!"
            );
        }
    }


    // =========================================================
    // SAVE MANUAL GYM SESSION
    // =========================================================

    private void saveManualGymSession() {

        try {

            LocalDate date =
                    parseDate(
                            gymDateField
                                    .getText()
                    );


            LocalTime checkIn =
                    parseTime(
                            gymCheckInField
                                    .getText()
                    );


            LocalTime checkOut =
                    parseTime(
                            gymCheckOutField
                                    .getText()
                    );


            if (
                    gymSessionDAO
                            .saveSession(
                                    date,
                                    checkIn,
                                    checkOut
                            )
            ) {

                refreshGymSessions();


                gymCheckInField.setText(
                        ""
                );


                gymCheckOutField.setText(
                        ""
                );


                JOptionPane.showMessageDialog(
                        this,
                        "Gym session saved successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not save gym session.",
                        "Gym Session Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Date example: 08-03-2026\n"
                            + "Time example: 3:23 PM",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save gym session.",
                    "Gym Session Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // CHECK IN
    // =========================================================

    private void checkIntoGym() {

        if (
                gymSessionDAO
                        .getActiveSessionId()
                        != -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "You are already checked in."
            );


            return;
        }


        int id =
                gymSessionDAO
                        .checkIn();


        if (
                id != -1
        ) {

            LocalTime now =
                    LocalTime.now()
                            .withSecond(
                                    0
                            )
                            .withNano(
                                    0
                            );


            gymDateField.setText(
                    formatDate(
                            LocalDate.now()
                    )
            );


            gymCheckInField.setText(
                    now.format(
                            TIME_FORMAT
                    )
            );


            gymCheckOutField.setText(
                    ""
            );


            refreshGymSessions();


            updateGymStatus();


            JOptionPane.showMessageDialog(
                    this,
                    "Checked in successfully!"
            );
        }
    }


    // =========================================================
    // CHECK OUT
    // =========================================================

    private void checkOutOfGym() {

        int id =
                gymSessionDAO
                        .getActiveSessionId();


        if (
                id == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "You are not currently checked in."
            );


            return;
        }


        if (
                gymSessionDAO
                        .checkOut(
                                id
                        )
        ) {

            LocalTime now =
                    LocalTime.now()
                            .withSecond(
                                    0
                            )
                            .withNano(
                                    0
                            );


            gymCheckOutField.setText(
                    now.format(
                            TIME_FORMAT
                    )
            );


            refreshGymSessions();


            updateGymStatus();


            JOptionPane.showMessageDialog(
                    this,
                    "Checked out successfully!"
            );
        }
    }


    // =========================================================
    // DELETE GYM SESSION
    // =========================================================

    private void deleteSelectedGymSession() {

        int row =
                gymSessionTable
                        .getSelectedRow();


        if (
                row == -1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a gym session first."
            );


            return;
        }


        int sessionId =
                Integer.parseInt(
                        gymSessionTableModel
                                .getValueAt(
                                        row,
                                        0
                                )
                                .toString()
                );


        String date =
                gymSessionTableModel
                        .getValueAt(
                                row,
                                1
                        )
                        .toString();


        String checkIn =
                gymSessionTableModel
                        .getValueAt(
                                row,
                                2
                        )
                        .toString();


        String checkOut =
                gymSessionTableModel
                        .getValueAt(
                                row,
                                3
                        )
                        .toString();


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this gym session?\n\n"
                                + "Date: "
                                + date
                                + "\n"
                                + "Check In: "
                                + checkIn
                                + "\n"
                                + "Check Out: "
                                + checkOut,
                        "Delete Gym Session",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                gymSessionDAO
                        .deleteSession(
                                sessionId
                        )
        ) {

            refreshGymSessions();


            updateGymStatus();


            JOptionPane.showMessageDialog(
                    this,
                    "Gym session deleted successfully!"
            );
        }
    }


    // =========================================================
    // REFRESH GYM SESSIONS
    // =========================================================

    private void refreshGymSessions() {

        List<GymSession> sessions =
                gymSessionDAO
                        .getAllSessions();


        gymSessionTableModel.setRowCount(
                0
        );


        for (
                GymSession session : sessions
        ) {

            String hours =
                    "--";


            String minutes =
                    "--";


            if (
                    session.getCheckIn()
                            != null
                            &&
                    session.getCheckOut()
                            != null
            ) {

                long totalMinutes =
                        java.time.Duration
                                .between(
                                        session.getCheckIn(),
                                        session.getCheckOut()
                                )
                                .toMinutes();


                if (
                        totalMinutes < 0
                ) {

                    totalMinutes +=
                            24 * 60;
                }


                hours =
                        String.valueOf(
                                totalMinutes / 60
                        );


                minutes =
                        String.valueOf(
                                totalMinutes % 60
                        );
            }


            Object[] row = {

                    session.getSessionId(),

                    formatDate(
                            session.getSessionDate()
                    ),

                    session.getSessionDate()
                            .getDayOfWeek()
                            .getDisplayName(
                                    java.time.format.TextStyle.FULL,
                                    Locale.US
                            ),

                    session.getFormattedCheckIn(),

                    session.getFormattedCheckOut(),

                    hours,

                    minutes
            };


            gymSessionTableModel.addRow(
                    row
            );
        }
    }


    // =========================================================
    // UPDATE GYM STATUS
    // =========================================================

    private void updateGymStatus() {

        if (
                gymSessionDAO
                        .getActiveSessionId()
                        == -1
        ) {

            gymStatusLabel.setText(
                    "Current Status: Not Checked In"
            );

        } else {

            gymStatusLabel.setText(
                    "Current Status: Checked In"
            );
        }
    }


    // =========================================================
    // REFRESH WORKOUT TABLE
    // =========================================================

    private void refreshWorkoutTable(
            LocalDate date) {

        List<String[]> details =
                workoutDAO
                        .getWorkoutDetailsForDate(
                                date
                        );


        tableModel.setRowCount(
                0
        );


        for (
                String[] row : details
        ) {

            LocalDate databaseDate =
                    LocalDate.parse(
                            row[2]
                    );


            row[2] =
                    formatDate(
                            databaseDate
                    );


            tableModel.addRow(
                    row
            );
        }
    }


    // =========================================================
    // DAILY SUMMARY
    // =========================================================

    private void updateDailySummary(
            LocalDate date) {

        String[] summary =
                workoutDAO
                        .getDailySummary(
                                date
                        );


        summaryDateLabel.setText(
                "Date: "
                        + formatDate(
                                date
                        )
        );


        summaryCaloriesLabel.setText(
                "Calories Burned: "
                        + summary[0]
        );


        summaryMinutesLabel.setText(
                "Cardio Time: "
                        + summary[1]
                        + " minutes"
        );


        summaryExercisesLabel.setText(
                "Exercises: "
                        + summary[2]
        );
    }


    // =========================================================
    // CLEAR DAILY SUMMARY
    // =========================================================

    private void clearDailySummary() {

        summaryDateLabel.setText(
                "Date: --"
        );


        summaryCaloriesLabel.setText(
                "Calories Burned: 0"
        );


        summaryMinutesLabel.setText(
                "Cardio Time: 0 minutes"
        );


        summaryExercisesLabel.setText(
                "Exercises: 0"
        );
    }


    // =========================================================
    // REFRESH ALL GRAPHS
    // =========================================================

    private void refreshGraphs() {

        List<String[]> databaseTotals =
                workoutDAO
                        .getDailyTotals();


        List<String[]> displayTotals =
                new ArrayList<>();


        for (
                String[] row : databaseTotals
        ) {

            LocalDate date =
                    LocalDate.parse(
                            row[0]
                    );


            String[] displayRow = {

                    formatDate(
                            date
                    ),

                    row[1]
            };


            displayTotals.add(
                    displayRow
            );
        }


        // =====================================================
        // NORMAL DAILY BAR GRAPH
        // =====================================================

        if (
                barChartPanel != null
        ) {

            barChartPanel.setData(
                    displayTotals
            );
        }


        // =====================================================
        // LINE GRAPH
        // =====================================================

        if (
                lineChartPanel != null
        ) {

            lineChartPanel.setData(
                    displayTotals
            );
        }


        // =====================================================
        // MACHINE COMPARISON
        // =====================================================

        if (
                machineComparisonPanel != null
        ) {

            machineComparisonPanel.refreshMachines();
        }
    }


    // =========================================================
    // CLEAR CARDIO DATA
    // =========================================================

    private void clearAllWorkouts() {

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete ALL cardio workout data?\n\n"
                                + "Gym sessions will not be deleted.",
                        "Clear Cardio Data",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                workoutDAO
                        .clearAllWorkouts()
        ) {

            tableModel.setRowCount(
                    0
            );


            totalLabel.setText(
                    "Total Calories: 0"
            );


            clearDailySummary();


            machineField.setText(
                    ""
            );


            minutesField.setText(
                    ""
            );


            caloriesField.setText(
                    ""
            );


            refreshGraphs();


            JOptionPane.showMessageDialog(
                    this,
                    "All cardio workout data has been cleared."
            );
        }
    }


    // =========================================================
    // MAIN
    // =========================================================

    public static void main(
            String[] args) {

        SwingUtilities.invokeLater(

                () -> {

                    FitnessTrackerGUI gui =
                            new FitnessTrackerGUI();


                    gui.setVisible(
                            true
                    );
                }
        );
    }
}
