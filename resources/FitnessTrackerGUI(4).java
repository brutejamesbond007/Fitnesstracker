import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;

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
    private JTextField leftWeightField;
    private JTextField rightWeightField;
    private JTextField barWeightField;
    private JTextField setsField;
    private JTextField repsField;

    private JLabel plateWeightLabel;
    private JLabel weightTotalLabel;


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


    // =========================================================
    // GRAPHS
    // =========================================================

    private ProgressChartPanel barChartPanel;

    private MachineComparisonPanel machineComparisonPanel;

    private ProgressChartPanel lineChartPanel;


    // =========================================================
    // DATABASE
    // =========================================================

    private WorkoutDAO workoutDAO;
    private GymSessionDAO gymSessionDAO;
    private WeightTrainingDAO weightTrainingDAO;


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
                1000,
                750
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
        // ENTRY TYPE SELECTOR
        // =====================================================

        String[] entryTypes = {

                "Cardio Workout",
                "Gym Session",
                "Weight Training"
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
                            "Weight Training".equals(
                                    selected
                            )
                    ) {

                        cardLayout.show(
                                inputCardPanel,
                                "WEIGHT"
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
        // HISTORY CONTROLS
        // =====================================================

        JPanel historyControls =
                createHistoryControls();


        // =====================================================
        // HISTORY PANELS
        // =====================================================

        JPanel gymHistoryPanel =
                createGymHistoryPanel();


        JPanel workoutDetailsPanel =
                createWorkoutDetailsPanel();


        JPanel weightTrainingHistoryPanel =
                createWeightTrainingHistoryPanel();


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
                "Workout Details",
                workoutDetailsPanel
        );


        tabbedPane.addTab(
                "Weight Training",
                weightTrainingHistoryPanel
        );


        tabbedPane.addTab(
                "Bar Graph",
                barChartPanel
        );


        tabbedPane.addTab(
                "Machine Comparison",
                machineComparisonPanel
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


        historyPanel.add(
                tabbedPane,
                BorderLayout.CENTER
        );


        // =====================================================
        // MAIN WINDOW
        // =====================================================

        add(
                entryPanel,
                BorderLayout.NORTH
        );


        add(
                historyPanel,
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
    // WEIGHT TRAINING INPUT PANEL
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
        // LEFT SIDE
        // =====================================================

        JLabel leftLabel =
                new JLabel(
                        "Left Side:"
                );

        leftLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        leftWeightField =
                new JTextField(
                        "0",
                        20
                );

        gbc.gridx = 0;
        gbc.gridy = 2;

        form.add(
                leftLabel,
                gbc
        );

        gbc.gridx = 1;

        form.add(
                leftWeightField,
                gbc
        );

        gbc.gridx = 2;

        form.add(
                new JLabel("lbs"),
                gbc
        );


        // =====================================================
        // RIGHT SIDE
        // =====================================================

        JLabel rightLabel =
                new JLabel(
                        "Right Side:"
                );

        rightLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        rightWeightField =
                new JTextField(
                        "0",
                        20
                );

        gbc.gridx = 0;
        gbc.gridy = 3;

        form.add(
                rightLabel,
                gbc
        );

        gbc.gridx = 1;

        form.add(
                rightWeightField,
                gbc
        );

        gbc.gridx = 2;

        form.add(
                new JLabel("lbs"),
                gbc
        );


        // =====================================================
        // BAR WEIGHT
        // =====================================================

        JLabel barLabel =
                new JLabel(
                        "Bar Weight:"
                );

        barLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        barWeightField =
                new JTextField(
                        "45",
                        20
                );

        gbc.gridx = 0;
        gbc.gridy = 4;

        form.add(
                barLabel,
                gbc
        );

        gbc.gridx = 1;

        form.add(
                barWeightField,
                gbc
        );

        gbc.gridx = 2;

        form.add(
                new JLabel("lbs"),
                gbc
        );


        // =====================================================
        // PLATE WEIGHT
        // =====================================================

        JLabel plateLabel =
                new JLabel(
                        "Plate Weight:"
                );

        plateLabel.setHorizontalAlignment(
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
        gbc.gridy = 5;

        form.add(
                plateLabel,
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

        JLabel totalWeightTextLabel =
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
        gbc.gridy = 6;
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
        gbc.gridy = 7;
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
        gbc.gridy = 8;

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
        // SAVE BUTTON
        // =====================================================

        JButton saveButton =
                new JButton(
                        "Save Weight Training"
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


        updateWeightTotals();


        return panel;
    }


    // =========================================================
    // HISTORY CONTROLS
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
    // WEIGHT TRAINING HISTORY PANEL
    // =========================================================

    private JPanel createWeightTrainingHistoryPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Exercise"
                );


        JPanel top =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                8
                        )
                );

        top.add(
                deleteButton
        );


        String[] columns = {

                "Weight ID",
                "Date",
                "Exercise",
                "Left",
                "Right",
                "Bar",
                "Total",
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


        deleteButton.addActionListener(
                e -> deleteSelectedWeightTraining()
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


                JOptionPane.showMessageDialog(
                        this,
                        "No workout found for "
                                + formatDate(
                                        date
                                )
                );


                return;
            }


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


            if (
                    exercise.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter an exercise.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }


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
                    Double.parseDouble(
                            barWeightField
                                    .getText()
                                    .trim()
                    );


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
                    left < 0
                            ||
                    right < 0
                            ||
                    bar < 0
                            ||
                    sets <= 0
                            ||
                    reps <= 0
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Weights cannot be negative, and sets/reps must be greater than 0.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }


            WeightTraining workout =
                    new WeightTraining(
                            date,
                            exercise,
                            left,
                            right,
                            bar,
                            sets,
                            reps
                    );


            if (
                    weightTrainingDAO
                            .saveWeightTraining(
                                    workout
                            )
            ) {

                refreshWeightTrainingTable();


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
                        "45"
                );

                setsField.setText(
                        ""
                );

                repsField.setText(
                        ""
                );


                updateWeightTotals();


                JOptionPane.showMessageDialog(
                        this,
                        "Weight training saved successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not save weight training.",
                        "Weight Training Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid weight-training data.\n"
                            + "Date: MM-DD-YYYY\n"
                            + "Weights: numbers such as 45 or 22.5\n"
                            + "Sets/Reps: whole numbers",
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

            Object[] row = {

                    workout.getWeightId(),

                    formatDate(
                            workout.getWorkoutDate()
                    ),

                    workout.getExercise(),

                    formatWeight(
                            workout.getLeftWeight()
                    ),

                    formatWeight(
                            workout.getRightWeight()
                    ),

                    formatWeight(
                            workout.getBarWeight()
                    ),

                    formatWeight(
                            workout.getTotalWeight()
                    ),

                    workout.getSets(),

                    workout.getReps()
            };


            weightTrainingTableModel.addRow(
                    row
            );
        }
    }


    // =========================================================
    // DELETE WEIGHT TRAINING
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


            JOptionPane.showMessageDialog(
                    this,
                    "Weight-training entry deleted successfully!"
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
