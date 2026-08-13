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
    private JComboBox<String> armPatternBox;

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
    // TRASH / RECOVERY
    // =========================================================

    private JTable recoveryTable;
    private DefaultTableModel recoveryTableModel;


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
    private RecoveryDAO recoveryDAO;


    // =========================================================
    // UNDO / REDO HISTORY
    // =========================================================

    private interface HistoryAction {

        boolean undo();

        boolean redo();
    }


    private final java.util.Deque<HistoryAction> undoStack =
            new java.util.ArrayDeque<>();


    private final java.util.Deque<HistoryAction> redoStack =
            new java.util.ArrayDeque<>();


    private boolean historyActionRunning =
            false;


    private void recordHistoryAction(
            HistoryAction action) {

        if (
                action == null
                        ||
                historyActionRunning
        ) {

            return;
        }


        undoStack.push(
                action
        );


        redoStack.clear();
    }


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


        recoveryDAO =
                new RecoveryDAO();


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


        // =====================================================
        // SCROLLABLE INPUT AREA
        // =====================================================

        JScrollPane inputScrollPane =
                new JScrollPane(
                        inputCardPanel,
                        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
                );


        inputScrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );


        inputScrollPane
                .getVerticalScrollBar()
                .setUnitIncrement(
                        16
                );


        inputScrollPane.setPreferredSize(
                new Dimension(
                        1000,
                        250
                )
        );


        // Keep the form the width of the viewport

        inputScrollPane
                .getViewport()
                .setBackground(
                        inputCardPanel.getBackground()
                );


        entryPanel.add(
                selectorPanel,
                BorderLayout.NORTH
        );


        entryPanel.add(
                inputScrollPane,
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


                    // Always return to the top when switching forms

                    SwingUtilities.invokeLater(

                            () ->

                                    inputScrollPane
                                            .getVerticalScrollBar()
                                            .setValue(
                                                    0
                                            )
                    );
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


        JPanel recoveryHistoryPanel =
                createRecoveryHistoryPanel();


        JPanel recoverySectionPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        recoverySectionPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Recovery History"
                )
        );


        recoverySectionPanel.add(
                recoveryHistoryPanel,
                BorderLayout.CENTER
        );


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


        mainModePanel.add(
                recoverySectionPanel,
                "RECOVERY"
        );


        String[] mainModes = {

                "Workout Tracker",
                "Body Metrics",
                "Recovery History"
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

                    } else if (
                            "Recovery History".equals(
                                    selected
                            )
                    ) {

                        refreshRecoveryTable();


                        mainModeLayout.show(
                                mainModePanel,
                                "RECOVERY"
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


        refreshRecoveryTable();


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


        installUndoRedoKeyBindings();
    }


    // =========================================================
    // CTRL+Z / CTRL+Y
    // =========================================================

    private void installUndoRedoKeyBindings() {

        JRootPane rootPane =
                getRootPane();


        InputMap inputMap =
                rootPane.getInputMap(
                        JComponent.WHEN_IN_FOCUSED_WINDOW
                );


        ActionMap actionMap =
                rootPane.getActionMap();


        inputMap.put(
                KeyStroke.getKeyStroke(
                        java.awt.event.KeyEvent.VK_Z,
                        java.awt.event.InputEvent.CTRL_DOWN_MASK
                ),
                "undoHistory"
        );


        inputMap.put(
                KeyStroke.getKeyStroke(
                        java.awt.event.KeyEvent.VK_Y,
                        java.awt.event.InputEvent.CTRL_DOWN_MASK
                ),
                "redoHistory"
        );


        actionMap.put(
                "undoHistory",
                new AbstractAction() {

                    @Override
                    public void actionPerformed(
                            java.awt.event.ActionEvent e) {

                        undoLastAction();
                    }
                }
        );


        actionMap.put(
                "redoHistory",
                new AbstractAction() {

                    @Override
                    public void actionPerformed(
                            java.awt.event.ActionEvent e) {

                        redoLastAction();
                    }
                }
        );
    }


    private void undoLastAction() {

        if (
                undoStack.isEmpty()
        ) {

            return;
        }


        HistoryAction action =
                undoStack.pop();


        historyActionRunning =
                true;


        try {

            if (
                    action.undo()
            ) {

                redoStack.push(
                        action
                );

            } else {

                undoStack.push(
                        action
                );
            }

        } finally {

            historyActionRunning =
                    false;
        }
    }


    private void redoLastAction() {

        if (
                redoStack.isEmpty()
        ) {

            return;
        }


        HistoryAction action =
                redoStack.pop();


        historyActionRunning =
                true;


        try {

            if (
                    action.redo()
            ) {

                undoStack.push(
                        action
                );

            } else {

                redoStack.push(
                        action
                );
            }

        } finally {

            historyActionRunning =
                    false;
        }
    }


    // =========================================================
    // DELETE HISTORY ACTIONS
    // =========================================================

    private void recordCardioDelete(
            int cardioId,
            int recoveryId,
            LocalDate date) {

        final int[] currentRecoveryId = {
                recoveryId
        };


        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        boolean restored =
                                recoveryDAO.restoreCardio(
                                        currentRecoveryId[0]
                                );


                        if (
                                restored
                        ) {

                            refreshRecoveryTable();

                            refreshWorkoutTable(
                                    date
                            );

                            updateDailySummary(
                                    date
                            );

                            totalLabel.setText(
                                    "Total Calories: "
                                            +
                                    workoutDAO
                                            .getTotalCaloriesForDate(
                                                    date
                                            )
                            );

                            refreshGraphs();

                            selectTableRowById(
                                    detailTable,
                                    tableModel,
                                    cardioId
                            );
                        }


                        return restored;
                    }


                    @Override
                    public boolean redo() {

                        boolean deleted =
                                workoutDAO.deleteCardioDetail(
                                        cardioId
                                );


                        if (
                                deleted
                        ) {

                            currentRecoveryId[0] =
                                    recoveryDAO
                                            .findLatestCardioRecoveryId(
                                                    cardioId
                                            );

                            refreshRecoveryTable();

                            refreshWorkoutTable(
                                    date
                            );

                            refreshGraphs();
                        }


                        return deleted;
                    }
                }
        );
    }


    private void recordStrengthDelete(
            List<Integer> detailIds,
            List<Integer> recoveryIds,
            LocalDate date) {

        List<Integer> currentRecoveryIds =
                new ArrayList<>(
                        recoveryIds
                );


        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        boolean allRestored =
                                true;


                        for (
                                int recoveryId : currentRecoveryIds
                        ) {

                            if (
                                    !recoveryDAO
                                            .restoreWeightTraining(
                                                    recoveryId
                                            )
                            ) {

                                allRestored =
                                        false;
                            }
                        }


                        if (
                                allRestored
                        ) {

                            refreshRecoveryTable();

                            if (
                                    date != null
                            ) {

                                refreshWeightTrainingTableForDate(
                                        date
                                );

                            } else {

                                refreshWeightTrainingTable();
                            }


                            if (
                                    weightProgressPanel != null
                            ) {

                                weightProgressPanel
                                        .loadExercises();
                            }
                        }


                        return allRestored;
                    }


                    @Override
                    public boolean redo() {

                        List<Integer> newRecoveryIds =
                                new ArrayList<>();


                        for (
                                int detailId : detailIds
                        ) {

                            if (
                                    !weightTrainingDAO
                                            .deleteWeightTraining(
                                                    detailId
                                            )
                            ) {

                                return false;
                            }


                            int recoveryId =
                                    recoveryDAO
                                            .findLatestWeightRecoveryId(
                                                    detailId
                                            );


                            if (
                                    recoveryId < 0
                            ) {

                                return false;
                            }


                            newRecoveryIds.add(
                                    recoveryId
                            );
                        }


                        currentRecoveryIds.clear();

                        currentRecoveryIds.addAll(
                                newRecoveryIds
                        );


                        refreshRecoveryTable();

                        if (
                                date != null
                        ) {

                            refreshWeightTrainingTableForDate(
                                    date
                            );

                        } else {

                            refreshWeightTrainingTable();
                        }


                        if (
                                weightProgressPanel != null
                        ) {

                            weightProgressPanel
                                    .loadExercises();
                        }


                        return true;
                    }
                }
        );
    }


    private void recordHoldDelete(
            int detailId,
            int recoveryId,
            LocalDate date) {

        final int[] currentRecoveryId = {
                recoveryId
        };


        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        boolean restored =
                                recoveryDAO.restoreHoldTraining(
                                        currentRecoveryId[0]
                                );


                        if (
                                restored
                        ) {

                            refreshRecoveryTable();

                            refreshHoldTrainingTableForDate(
                                    date
                            );


                            if (
                                    holdProgressPanel != null
                            ) {

                                holdProgressPanel
                                        .loadExercises();
                            }


                            selectTableRowById(
                                    holdTrainingTable,
                                    holdTrainingTableModel,
                                    detailId
                            );
                        }


                        return restored;
                    }


                    @Override
                    public boolean redo() {

                        boolean deleted =
                                holdTrainingDAO.deleteHoldTraining(
                                        detailId
                                );


                        if (
                                deleted
                        ) {

                            currentRecoveryId[0] =
                                    recoveryDAO
                                            .findLatestHoldRecoveryId(
                                                    detailId
                                            );

                            refreshRecoveryTable();

                            refreshHoldTrainingTableForDate(
                                    date
                            );


                            if (
                                    holdProgressPanel != null
                            ) {

                                holdProgressPanel
                                        .loadExercises();
                            }
                        }


                        return deleted;
                    }
                }
        );
    }


    // =========================================================
    // REORDER HISTORY ACTION
    // =========================================================

    private void recordReorderAction(
            String type,
            int id,
            int steps,
            boolean movedUp,
            LocalDate date) {

        if (
                steps <= 0
        ) {

            return;
        }


        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        return applyReorderHistory(
                                type,
                                id,
                                steps,
                                !movedUp,
                                date
                        );
                    }


                    @Override
                    public boolean redo() {

                        return applyReorderHistory(
                                type,
                                id,
                                steps,
                                movedUp,
                                date
                        );
                    }
                }
        );
    }


    private boolean applyReorderHistory(
            String type,
            int id,
            int steps,
            boolean moveUp,
            LocalDate date) {

        for (
                int i = 0;
                i < steps;
                i++
        ) {

            boolean moved;


            switch (
                    type
            ) {

                case "CARDIO":

                    moved =
                            moveUp
                                    ? workoutDAO.moveCardioUp(
                                            id
                                    )
                                    : workoutDAO.moveCardioDown(
                                            id
                                    );

                    break;


                case "STRENGTH":

                    moved =
                            moveUp
                                    ? weightTrainingDAO
                                            .moveWeightTrainingUp(
                                                    id
                                            )
                                    : weightTrainingDAO
                                            .moveWeightTrainingDown(
                                                    id
                                            );

                    break;


                case "HOLD":

                    moved =
                            moveUp
                                    ? holdTrainingDAO
                                            .moveHoldTrainingUp(
                                                    id
                                            )
                                    : holdTrainingDAO
                                            .moveHoldTrainingDown(
                                                    id
                                            );

                    break;


                default:

                    return false;
            }


            if (
                    !moved
            ) {

                return false;
            }
        }


        refreshHistoryType(
                type,
                date,
                id
        );


        return true;
    }


    // =========================================================
    // EDIT HISTORY SNAPSHOTS
    // =========================================================

    private Object[] cardioSnapshot(
            int modelRow) {

        return new Object[] {
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                ),
                parseDate(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        2
                                )
                                .toString()
                ),
                tableModel
                        .getValueAt(
                                modelRow,
                                3
                        )
                        .toString(),
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        4
                                )
                                .toString()
                ),
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        5
                                )
                                .toString()
                )
        };
    }


    private Object[] strengthSnapshot(
            int modelRow) {

        return new Object[] {
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                ),
                parseDate(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        1
                                )
                                .toString()
                ),
                safeText(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        2
                                )
                ),
                safeText(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        3
                                )
                ),
                safeText(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        4
                                )
                ),
                parseDoubleOrZero(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        5
                                )
                ),
                parseDoubleOrZero(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        6
                                )
                ),
                parseDoubleOrZero(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        7
                                )
                ),
                parseDoubleOrZero(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        8
                                )
                ),
                parseDoubleOrZero(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        9
                                )
                ),
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        10
                                )
                                .toString()
                ),
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        11
                                )
                                .toString()
                ),
                safeText(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        12
                                )
                )
        };
    }


    private Object[] holdSnapshot(
            int modelRow) {

        return new Object[] {
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                ),
                parseDate(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        1
                                )
                                .toString()
                ),
                safeText(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        2
                                )
                ),
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        3
                                )
                                .toString()
                ),
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        4
                                )
                                .toString()
                ),
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        5
                                )
                                .toString()
                )
        };
    }


    private String safeText(
            Object value) {

        return value == null
                ? ""
                : value.toString();
    }


    private double parseDoubleOrZero(
            Object value) {

        if (
                value == null
        ) {

            return 0.0;
        }


        String text =
                value.toString()
                        .trim();


        if (
                text.isEmpty()
        ) {

            return 0.0;
        }


        return Double.parseDouble(
                text
        );
    }


    private void recordCardioEdit(
            Object[] before,
            Object[] after) {

        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        return applyCardioSnapshot(
                                before
                        );
                    }


                    @Override
                    public boolean redo() {

                        return applyCardioSnapshot(
                                after
                        );
                    }
                }
        );
    }


    private boolean applyCardioSnapshot(
            Object[] snapshot) {

        int id =
                (Integer)
                        snapshot[0];


        LocalDate date =
                (LocalDate)
                        snapshot[1];


        boolean success =
                workoutDAO
                        .updateCardioDetail(
                                id,
                                (String)
                                        snapshot[2],
                                (Integer)
                                        snapshot[3],
                                (Integer)
                                        snapshot[4]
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
                            +
                    workoutDAO
                            .getTotalCaloriesForDate(
                                    date
                            )
            );


            refreshGraphs();


            selectTableRowById(
                    detailTable,
                    tableModel,
                    id
            );
        }


        return success;
    }


    private void recordStrengthEdit(
            Object[] before,
            Object[] after) {

        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        return applyStrengthSnapshot(
                                before
                        );
                    }


                    @Override
                    public boolean redo() {

                        return applyStrengthSnapshot(
                                after
                        );
                    }
                }
        );
    }


    private boolean applyStrengthSnapshot(
            Object[] snapshot) {

        int id =
                (Integer)
                        snapshot[0];


        LocalDate date =
                (LocalDate)
                        snapshot[1];


        String equipment =
                (String)
                        snapshot[3];


        String resistance =
                (String)
                        snapshot[4];


        if (
                resistance.isBlank()
        ) {

            resistance =
                    null;
        }


        boolean success =
                weightTrainingDAO
                        .updateWeightTraining(
                                id,
                                date,
                                (String)
                                        snapshot[2],
                                (Double)
                                        snapshot[5],
                                (Double)
                                        snapshot[6],
                                (Double)
                                        snapshot[7],
                                (Double)
                                        snapshot[8],
                                (Integer)
                                        snapshot[10],
                                (Integer)
                                        snapshot[11],
                                resistance,
                                equipment,
                                (Double)
                                        snapshot[9],
                                (String)
                                        snapshot[12]
                        );


        if (
                success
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


            if (
                    weightProgressPanel != null
            ) {

                weightProgressPanel
                        .loadExercises();
            }


            selectTableRowById(
                    weightTrainingTable,
                    weightTrainingTableModel,
                    id
            );
        }


        return success;
    }


    private void recordHoldEdit(
            Object[] before,
            Object[] after) {

        recordHistoryAction(
                new HistoryAction() {

                    @Override
                    public boolean undo() {

                        return applyHoldSnapshot(
                                before
                        );
                    }


                    @Override
                    public boolean redo() {

                        return applyHoldSnapshot(
                                after
                        );
                    }
                }
        );
    }


    private boolean applyHoldSnapshot(
            Object[] snapshot) {

        int id =
                (Integer)
                        snapshot[0];


        LocalDate date =
                (LocalDate)
                        snapshot[1];


        int minutes =
                (Integer)
                        snapshot[3];


        int seconds =
                (Integer)
                        snapshot[4];


        int sets =
                (Integer)
                        snapshot[5];


        int totalSeconds =
                (
                        minutes * 60
                                +
                        seconds
                )
                        *
                sets;


        boolean success =
                holdTrainingDAO
                        .updateHoldTraining(
                                id,
                                date,
                                (String)
                                        snapshot[2],
                                minutes,
                                seconds,
                                sets,
                                totalSeconds
                        );


        if (
                success
        ) {

            searchDateField.setText(
                    formatDate(
                            date
                    )
            );


            refreshHoldTrainingTableForDate(
                    date
            );


            if (
                    holdProgressPanel != null
            ) {

                holdProgressPanel
                        .loadExercises();
            }


            selectTableRowById(
                    holdTrainingTable,
                    holdTrainingTableModel,
                    id
            );
        }


        return success;
    }


    private void refreshHistoryType(
            String type,
            LocalDate date,
            int id) {

        switch (
                type
        ) {

            case "CARDIO":

                refreshWorkoutTable(
                        date
                );


                selectTableRowById(
                        detailTable,
                        tableModel,
                        id
                );

                break;


            case "STRENGTH":

                refreshWeightTrainingTableForDate(
                        date
                );


                selectTableRowById(
                        weightTrainingTable,
                        weightTrainingTableModel,
                        id
                );

                break;


            case "HOLD":

                refreshHoldTrainingTableForDate(
                        date
                );


                selectTableRowById(
                        holdTrainingTable,
                        holdTrainingTableModel,
                        id
                );

                break;
        }
    }


    // =========================================================
    // CLICK + DRAG MANUAL REORDERING
    // =========================================================

    private void installCardioDragReorder(
            JComboBox<String> arrangeBox) {

        detailTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    private int draggedCardioId =
                            -1;

                    private int startViewRow =
                            -1;


                    @Override
                    public void mousePressed(
                            java.awt.event.MouseEvent e) {

                        if (
                                !"Original Order".equals(
                                        arrangeBox.getSelectedItem()
                                )
                        ) {

                            draggedCardioId =
                                    -1;

                            return;
                        }


                        startViewRow =
                                detailTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                startViewRow < 0
                        ) {

                            draggedCardioId =
                                    -1;

                            return;
                        }


                        int modelRow =
                                detailTable.convertRowIndexToModel(
                                        startViewRow
                                );


                        draggedCardioId =
                                Integer.parseInt(
                                        tableModel
                                                .getValueAt(
                                                        modelRow,
                                                        0
                                                )
                                                .toString()
                                );
                    }


                    @Override
                    public void mouseReleased(
                            java.awt.event.MouseEvent e) {

                        if (
                                draggedCardioId < 0
                                        ||
                                startViewRow < 0
                        ) {

                            return;
                        }


                        int targetViewRow =
                                detailTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                targetViewRow < 0
                        ) {

                            targetViewRow =
                                    detailTable.getRowCount() - 1;
                        }


                        if (
                                targetViewRow == startViewRow
                        ) {

                            return;
                        }


                        int steps =
                                Math.abs(
                                        targetViewRow
                                                -
                                        startViewRow
                                );


                        boolean moveUp =
                                targetViewRow
                                        <
                                startViewRow;


                        boolean moved =
                                true;


                        int completedSteps =
                                0;


                        for (
                                int i = 0;
                                i < steps;
                                i++
                        ) {

                            moved =
                                    moveUp
                                            ? workoutDAO
                                                    .moveCardioUp(
                                                            draggedCardioId
                                                    )
                                            : workoutDAO
                                                    .moveCardioDown(
                                                            draggedCardioId
                                                    );


                            if (
                                    !moved
                            ) {

                                break;
                            }


                            completedSteps++;
                        }


                        if (
                                completedSteps > 0
                        ) {

                            LocalDate selectedDate =
                                    parseDate(
                                            searchDateField
                                                    .getText()
                                                    .trim()
                                    );


                            recordReorderAction(
                                    "CARDIO",
                                    draggedCardioId,
                                    completedSteps,
                                    moveUp,
                                    selectedDate
                            );


                            refreshWorkoutTable(
                                    selectedDate
                            );


                            selectTableRowById(
                                    detailTable,
                                    tableModel,
                                    draggedCardioId
                            );
                        }


                        draggedCardioId =
                                -1;

                        startViewRow =
                                -1;
                    }
                }
        );
    }


    private void installStrengthDragReorder(
            JComboBox<String> arrangeBox) {

        weightTrainingTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    private int draggedDetailId =
                            -1;

                    private int startViewRow =
                            -1;


                    @Override
                    public void mousePressed(
                            java.awt.event.MouseEvent e) {

                        if (
                                !"Original Order".equals(
                                        arrangeBox.getSelectedItem()
                                )
                        ) {

                            draggedDetailId =
                                    -1;

                            return;
                        }


                        startViewRow =
                                weightTrainingTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                startViewRow < 0
                        ) {

                            draggedDetailId =
                                    -1;

                            return;
                        }


                        int modelRow =
                                weightTrainingTable.convertRowIndexToModel(
                                        startViewRow
                                );


                        draggedDetailId =
                                Integer.parseInt(
                                        weightTrainingTableModel
                                                .getValueAt(
                                                        modelRow,
                                                        0
                                                )
                                                .toString()
                                );
                    }


                    @Override
                    public void mouseReleased(
                            java.awt.event.MouseEvent e) {

                        if (
                                draggedDetailId < 0
                                        ||
                                startViewRow < 0
                        ) {

                            return;
                        }


                        int targetViewRow =
                                weightTrainingTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                targetViewRow < 0
                        ) {

                            targetViewRow =
                                    weightTrainingTable.getRowCount() - 1;
                        }


                        if (
                                targetViewRow == startViewRow
                        ) {

                            return;
                        }


                        int steps =
                                Math.abs(
                                        targetViewRow
                                                -
                                        startViewRow
                                );


                        boolean moveUp =
                                targetViewRow
                                        <
                                startViewRow;


                        boolean moved =
                                true;


                        int completedSteps =
                                0;


                        for (
                                int i = 0;
                                i < steps;
                                i++
                        ) {

                            moved =
                                    moveUp
                                            ? weightTrainingDAO
                                                    .moveWeightTrainingUp(
                                                            draggedDetailId
                                                    )
                                            : weightTrainingDAO
                                                    .moveWeightTrainingDown(
                                                            draggedDetailId
                                                    );


                            if (
                                    !moved
                            ) {

                                break;
                            }


                            completedSteps++;
                        }


                        if (
                                completedSteps > 0
                        ) {

                            LocalDate selectedDate =
                                    parseDate(
                                            searchDateField
                                                    .getText()
                                                    .trim()
                                    );


                            recordReorderAction(
                                    "STRENGTH",
                                    draggedDetailId,
                                    completedSteps,
                                    moveUp,
                                    selectedDate
                            );


                            refreshWeightTrainingTableForDate(
                                    selectedDate
                            );


                            selectTableRowById(
                                    weightTrainingTable,
                                    weightTrainingTableModel,
                                    draggedDetailId
                            );
                        }


                        draggedDetailId =
                                -1;

                        startViewRow =
                                -1;
                    }
                }
        );
    }


    private void installHoldDragReorder(
            JComboBox<String> arrangeBox) {

        holdTrainingTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    private int draggedDetailId =
                            -1;

                    private int startViewRow =
                            -1;


                    @Override
                    public void mousePressed(
                            java.awt.event.MouseEvent e) {

                        if (
                                !"Original Order".equals(
                                        arrangeBox.getSelectedItem()
                                )
                        ) {

                            draggedDetailId =
                                    -1;

                            return;
                        }


                        startViewRow =
                                holdTrainingTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                startViewRow < 0
                        ) {

                            draggedDetailId =
                                    -1;

                            return;
                        }


                        int modelRow =
                                holdTrainingTable.convertRowIndexToModel(
                                        startViewRow
                                );


                        draggedDetailId =
                                Integer.parseInt(
                                        holdTrainingTableModel
                                                .getValueAt(
                                                        modelRow,
                                                        0
                                                )
                                                .toString()
                                );
                    }


                    @Override
                    public void mouseReleased(
                            java.awt.event.MouseEvent e) {

                        if (
                                draggedDetailId < 0
                                        ||
                                startViewRow < 0
                        ) {

                            return;
                        }


                        int targetViewRow =
                                holdTrainingTable.rowAtPoint(
                                        e.getPoint()
                                );


                        if (
                                targetViewRow < 0
                        ) {

                            targetViewRow =
                                    holdTrainingTable.getRowCount() - 1;
                        }


                        if (
                                targetViewRow == startViewRow
                        ) {

                            return;
                        }


                        int steps =
                                Math.abs(
                                        targetViewRow
                                                -
                                        startViewRow
                                );


                        boolean moveUp =
                                targetViewRow
                                        <
                                startViewRow;


                        boolean moved =
                                true;


                        int completedSteps =
                                0;


                        for (
                                int i = 0;
                                i < steps;
                                i++
                        ) {

                            moved =
                                    moveUp
                                            ? holdTrainingDAO
                                                    .moveHoldTrainingUp(
                                                            draggedDetailId
                                                    )
                                            : holdTrainingDAO
                                                    .moveHoldTrainingDown(
                                                            draggedDetailId
                                                    );


                            if (
                                    !moved
                            ) {

                                break;
                            }


                            completedSteps++;
                        }


                        if (
                                completedSteps > 0
                        ) {

                            LocalDate selectedDate =
                                    parseDate(
                                            searchDateField
                                                    .getText()
                                                    .trim()
                                    );


                            recordReorderAction(
                                    "HOLD",
                                    draggedDetailId,
                                    completedSteps,
                                    moveUp,
                                    selectedDate
                            );


                            refreshHoldTrainingTableForDate(
                                    selectedDate
                            );


                            selectTableRowById(
                                    holdTrainingTable,
                                    holdTrainingTableModel,
                                    draggedDetailId
                            );
                        }


                        draggedDetailId =
                                -1;

                        startViewRow =
                                -1;
                    }
                }
        );
    }


    // =========================================================
    // MANUAL WORKOUT ORDERING
    // =========================================================

    private void moveSelectedCardio(
            boolean moveUp,
            JComboBox<String> arrangeBox) {

        int viewRow =
                detailTable.getSelectedRow();


        if (
                viewRow < 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a cardio exercise to move."
            );

            return;
        }


        int modelRow =
                detailTable.convertRowIndexToModel(
                        viewRow
                );


        int cardioId =
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        boolean moved =
                moveUp
                        ? workoutDAO.moveCardioUp(
                                cardioId
                        )
                        : workoutDAO.moveCardioDown(
                                cardioId
                        );


        if (
                !moved
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    moveUp
                            ? "This cardio exercise is already first."
                            : "This cardio exercise is already last."
            );

            return;
        }


        arrangeBox.setSelectedItem(
                "Original Order"
        );


        LocalDate selectedDate =
                parseDate(
                        searchDateField
                                .getText()
                                .trim()
                );


        recordReorderAction(
                "CARDIO",
                cardioId,
                1,
                moveUp,
                selectedDate
        );


        refreshWorkoutTable(
                selectedDate
        );


        selectTableRowById(
                detailTable,
                tableModel,
                cardioId
        );
    }


    private void moveSelectedWeightTraining(
            boolean moveUp,
            JComboBox<String> arrangeBox) {

        int[] selectedRows =
                weightTrainingTable.getSelectedRows();


        if (
                selectedRows.length != 1
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select exactly one strength exercise to move."
            );

            return;
        }


        int modelRow =
                weightTrainingTable.convertRowIndexToModel(
                        selectedRows[0]
                );


        int detailId =
                Integer.parseInt(
                        weightTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        boolean moved =
                moveUp
                        ? weightTrainingDAO
                                .moveWeightTrainingUp(
                                        detailId
                                )
                        : weightTrainingDAO
                                .moveWeightTrainingDown(
                                        detailId
                                );


        if (
                !moved
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    moveUp
                            ? "This strength exercise is already first."
                            : "This strength exercise is already last."
            );

            return;
        }


        arrangeBox.setSelectedItem(
                "Original Order"
        );


        LocalDate selectedDate =
                parseDate(
                        searchDateField
                                .getText()
                                .trim()
                );


        recordReorderAction(
                "STRENGTH",
                detailId,
                1,
                moveUp,
                selectedDate
        );


        refreshWeightTrainingTableForDate(
                selectedDate
        );


        selectTableRowById(
                weightTrainingTable,
                weightTrainingTableModel,
                detailId
        );
    }


    private void moveSelectedHoldTraining(
            boolean moveUp,
            JComboBox<String> arrangeBox) {

        int viewRow =
                holdTrainingTable.getSelectedRow();


        if (
                viewRow < 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a hold exercise to move."
            );

            return;
        }


        int modelRow =
                holdTrainingTable.convertRowIndexToModel(
                        viewRow
                );


        int detailId =
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        boolean moved =
                moveUp
                        ? holdTrainingDAO
                                .moveHoldTrainingUp(
                                        detailId
                                )
                        : holdTrainingDAO
                                .moveHoldTrainingDown(
                                        detailId
                                );


        if (
                !moved
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    moveUp
                            ? "This hold exercise is already first."
                            : "This hold exercise is already last."
            );

            return;
        }


        arrangeBox.setSelectedItem(
                "Original Order"
        );


        LocalDate selectedDate =
                parseDate(
                        searchDateField
                                .getText()
                                .trim()
                );


        recordReorderAction(
                "HOLD",
                detailId,
                1,
                moveUp,
                selectedDate
        );


        refreshHoldTrainingTableForDate(
                selectedDate
        );


        selectTableRowById(
                holdTrainingTable,
                holdTrainingTableModel,
                detailId
        );
    }


    private void selectTableRowById(
            JTable table,
            DefaultTableModel model,
            int id) {

        for (
                int modelRow = 0;
                modelRow < model.getRowCount();
                modelRow++
        ) {

            Object value =
                    model.getValueAt(
                            modelRow,
                            0
                    );


            if (
                    value != null
                            &&
                    Integer.parseInt(
                            value.toString()
                    ) == id
            ) {

                int viewRow =
                        table.convertRowIndexToView(
                                modelRow
                        );


                if (
                        viewRow >= 0
                ) {

                    table.setRowSelectionInterval(
                            viewRow,
                            viewRow
                    );


                    table.scrollRectToVisible(
                            table.getCellRect(
                                    viewRow,
                                    0,
                                    true
                            )
                    );
                }


                return;
            }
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
        // ARM PATTERN
        // =====================================================

        JLabel armPatternLabel =
                new JLabel(
                        "Arm Pattern:"
                );


        armPatternLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        armPatternBox =
                new JComboBox<>(
                        new String[] {
                                "Not Applicable",
                                "Both Arms",
                                "Both / Single / Both",
                                "One Arm at a Time"
                        }
                );


        gbc.gridx = 0;
        gbc.gridy = 12;
        gbc.gridwidth = 1;


        form.add(
                armPatternLabel,
                gbc
        );


        gbc.gridx = 1;
        gbc.gridwidth = 2;


        form.add(
                armPatternBox,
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
    // TRASH / RECOVERY PANEL
    // =========================================================

    private JPanel createRecoveryHistoryPanel() {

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


        JButton restoreButton =
                new JButton(
                        "Restore Selected"
                );


        JButton refreshButton =
                new JButton(
                        "Refresh Trash"
                );


        buttonPanel.add(
                restoreButton
        );


        buttonPanel.add(
                refreshButton
        );


        String[] columns = {
                "Type",
                "Recovery ID",
                "Date",
                "Deleted At",
                "Details"
        };


        recoveryTableModel =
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


        recoveryTable =
                new JTable(
                        recoveryTableModel
                );


        recoveryTable.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );


        recoveryTable.setRowHeight(
                24
        );


        hideColumn(
                recoveryTable,
                1
        );


        centerTable(
                recoveryTable
        );


        recoveryTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        if (
                                e.getClickCount() == 2
                                        &&
                                SwingUtilities.isLeftMouseButton(
                                        e
                                )
                        ) {

                            restoreSelectedRecovery();
                        }
                    }
                }
        );


        restoreButton.addActionListener(
                e -> restoreSelectedRecovery()
        );


        refreshButton.addActionListener(
                e -> refreshRecoveryTable()
        );


        JScrollPane scroll =
                new JScrollPane(
                        recoveryTable
                );


        JLabel helpLabel =
                new JLabel(
                        "Deleted workout and body-metrics records are kept here until restored.",
                        SwingConstants.CENTER
                );


        JPanel top =
                new JPanel();


        top.setLayout(
                new BoxLayout(
                        top,
                        BoxLayout.Y_AXIS
                )
        );


        buttonPanel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        helpLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        top.add(
                buttonPanel
        );


        top.add(
                helpLabel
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
    // REFRESH TRASH / RECOVERY TABLE
    // =========================================================

    private void refreshRecoveryTable() {

        if (
                recoveryTableModel == null
        ) {

            return;
        }


        recoveryTableModel.setRowCount(
                0
        );


        addRecoveryRows(
                "Strength Training",
                recoveryDAO.getDeletedWeightWorkouts(),
                "exercise"
        );


        addRecoveryRows(
                "Cardio",
                recoveryDAO.getDeletedCardioWorkouts(),
                "entry"
        );


        addRecoveryRows(
                "Hold Training",
                recoveryDAO.getDeletedHoldTraining(),
                "exercise"
        );


        addRecoveryRows(
                "Gym Session",
                recoveryDAO.getDeletedGymSessions(),
                ""
        );


        addRecoveryRows(
                "Body Metrics",
                recoveryDAO.getDeletedBodyMetrics(),
                ""
        );
    }


    private void addRecoveryRows(
            String type,
            List<Object[]> rows,
            String countLabel) {

        for (
                Object[] deleted : rows
        ) {

            Object deletedAt =
                    deleted[2];


            String deletedAtText =
                    deletedAt == null
                            ? ""
                            : deletedAt.toString();


            String details =
                    "";


            if (
                    deleted.length > 3
                            &&
                    deleted[3] != null
            ) {

                if (
                        deleted[3] instanceof Number
                                &&
                        !countLabel.isEmpty()
                ) {

                    int count =
                            ((Number)
                                    deleted[3])
                                    .intValue();


                    details =
                            count
                                    +
                            " "
                                    +
                            countLabel
                                    +
                            (
                                    count == 1
                                            ? ""
                                            : "s"
                            );

                } else {

                    details =
                            deleted[3].toString();
                }
            }


            recoveryTableModel.addRow(
                    new Object[] {

                            type,

                            deleted[0],

                            formatDate(
                                    (LocalDate)
                                            deleted[1]
                            ),

                            deletedAtText,

                            details
                    }
            );
        }
    }


    // =========================================================
    // RESTORE SELECTED TRASH ENTRY / ENTRIES
    // =========================================================

    private void restoreSelectedRecovery() {

        int[] selectedRows =
                recoveryTable
                        .getSelectedRows();


        if (
                selectedRows.length == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select one or more deleted entries to restore."
            );

            return;
        }


        List<Object[]> selectedEntries =
                new ArrayList<>();


        StringBuilder details =
                new StringBuilder();


        for (
                int row : selectedRows
        ) {

            String type =
                    recoveryTableModel
                            .getValueAt(
                                    row,
                                    0
                            )
                            .toString();


            int recoveryId =
                    Integer.parseInt(
                            recoveryTableModel
                                    .getValueAt(
                                            row,
                                            1
                                    )
                                    .toString()
                    );


            String date =
                    recoveryTableModel
                            .getValueAt(
                                    row,
                                    2
                            )
                            .toString();


            Object detailObject =
                    recoveryTableModel
                            .getValueAt(
                                    row,
                                    4
                            );


            String detailText =
                    detailObject == null
                            ? ""
                            : detailObject.toString();


            selectedEntries.add(
                    new Object[] {
                            type,
                            recoveryId
                    }
            );


            details
                    .append("• ")
                    .append(type)
                    .append(" — ")
                    .append(date);


            if (
                    !detailText.isEmpty()
            ) {

                details
                        .append(" (")
                        .append(detailText)
                        .append(")");
            }


            details.append("\n");
        }


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Restore the selected deleted entries?\n\n"
                                +
                        details,
                        "Restore From Trash",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );


        if (
                choice != JOptionPane.YES_OPTION
        ) {

            return;
        }


        int restoredCount =
                0;


        int failedCount =
                0;


        for (
                Object[] entry : selectedEntries
        ) {

            String type =
                    (String)
                            entry[0];


            int recoveryId =
                    (Integer)
                            entry[1];


            boolean restored;


            switch (
                    type
            ) {

                case "Strength Training":

                    restored =
                            recoveryDAO
                                    .restoreWeightTraining(
                                            recoveryId
                                    );

                    break;


                case "Cardio":

                    restored =
                            recoveryDAO
                                    .restoreCardio(
                                            recoveryId
                                    );

                    break;


                case "Hold Training":

                    restored =
                            recoveryDAO
                                    .restoreHoldTraining(
                                            recoveryId
                                    );

                    break;


                case "Gym Session":

                    restored =
                            recoveryDAO
                                    .restoreGymSession(
                                            recoveryId
                                    );

                    break;


                case "Body Metrics":

                    restored =
                            recoveryDAO
                                    .restoreBodyMetrics(
                                            recoveryId
                                    );

                    break;


                default:

                    restored =
                            false;
            }


            if (
                    restored
            ) {

                restoredCount++;

            } else {

                failedCount++;
            }
        }


        refreshRecoveryTable();

        refreshWeightTrainingTable();

        refreshHoldTrainingTable();

        refreshGymSessions();

        refreshGraphs();


        if (
                weightProgressPanel != null
        ) {

            weightProgressPanel
                    .loadExercises();
        }


        if (
                holdProgressPanel != null
        ) {

            holdProgressPanel
                    .loadExercises();
        }


        if (
                failedCount == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    restoredCount
                            +
                    (
                            restoredCount == 1
                                    ? " deleted entry restored successfully!"
                                    : " deleted entries restored successfully!"
                    ),
                    "Restore Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    restoredCount
                            +
                    " restored.\n"
                            +
                    failedCount
                            +
                    " could not be restored.",
                    "Restore Completed With Warnings",
                    JOptionPane.WARNING_MESSAGE
            );
        }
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


        // Click any column header to sort ascending / descending.
        detailTable.setAutoCreateRowSorter(
                true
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


        JButton moveUpButton =
                new JButton(
                        "Move Up"
                );


        JButton moveDownButton =
                new JButton(
                        "Move Down"
                );


        JButton refreshButton =
                new JButton(
                        "Refresh Cardio"
                );


        refreshButton.addActionListener(
                e -> {

                    try {

                        LocalDate selectedDate =
                                parseDate(
                                        searchDateField
                                                .getText()
                                                .trim()
                                );


                        refreshWorkoutTable(
                                selectedDate
                        );


                        updateDailySummary(
                                selectedDate
                        );


                        totalLabel.setText(
                                "Total Calories: "
                                        +
                                workoutDAO
                                        .getTotalCaloriesForDate(
                                                selectedDate
                                        )
                        );


                        refreshGraphs();

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Enter the date as MM-DD-YYYY.",
                                "Refresh Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
        );


        JComboBox<String> cardioArrangeBox =
                new JComboBox<>(
                        new String[] {
                                "Original Order",
                                "A to Z",
                                "Z to A"
                        }
                );


        moveUpButton.addActionListener(
                e -> moveSelectedCardio(
                        true,
                        cardioArrangeBox
                )
        );


        moveDownButton.addActionListener(
                e -> moveSelectedCardio(
                        false,
                        cardioArrangeBox
                )
        );


        cardioArrangeBox.addActionListener(
                e -> {

                    if (
                            detailTable.getRowSorter() == null
                    ) {

                        return;
                    }


                    @SuppressWarnings("unchecked")
                    javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                            (javax.swing.table.TableRowSorter<DefaultTableModel>)
                                    detailTable.getRowSorter();


                    String selected =
                            (String)
                                    cardioArrangeBox
                                            .getSelectedItem();


                    if (
                            "A to Z".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                3,
                                                SortOrder.ASCENDING
                                        )
                                )
                        );

                    } else if (
                            "Z to A".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                3,
                                                SortOrder.DESCENDING
                                        )
                                )
                        );

                    } else {

                        sorter.setSortKeys(
                                null
                        );
                    }
                }
        );


        installCardioDragReorder(
                cardioArrangeBox
        );


        JPanel refreshPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );


        refreshPanel.add(
                moveUpButton
        );


        refreshPanel.add(
                moveDownButton
        );


        refreshPanel.add(
                refreshButton
        );


        refreshPanel.add(
                new JLabel(
                        "Arrange:"
                )
        );


        refreshPanel.add(
                cardioArrangeBox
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
                refreshPanel,
                BorderLayout.NORTH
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
                        "Edit Selected Exercise(s)"
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected Exercise(s)"
                );


        JButton copyButton =
                new JButton(
                        "Copy Workout From Date"
                );


        JButton moveUpButton =
                new JButton(
                        "Move Up"
                );


        JButton moveDownButton =
                new JButton(
                        "Move Down"
                );


        JButton refreshButton =
                new JButton(
                        "Refresh Strength"
                );


        JComboBox<String> strengthArrangeBox =
                new JComboBox<>(
                        new String[] {
                                "Original Order",
                                "A to Z",
                                "Z to A",
                                "Group by Equipment"
                        }
                );


        buttonPanel.add(
                editButton
        );


        buttonPanel.add(
                deleteButton
        );


        buttonPanel.add(
                copyButton
        );


        buttonPanel.add(
                moveUpButton
        );


        buttonPanel.add(
                moveDownButton
        );


        buttonPanel.add(
                refreshButton
        );


        buttonPanel.add(
                new JLabel(
                        "Arrange:"
                )
        );


        buttonPanel.add(
                strengthArrangeBox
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
                "Reps",
                "Arm Pattern"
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


        // Click any column header to sort ascending / descending.
        weightTrainingTable.setAutoCreateRowSorter(
                true
        );


        weightTrainingTable.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );


        weightTrainingTable.setRowHeight(
                24
        );


        // =====================================================
        // DOUBLE-CLICK A ROW TO EDIT
        // =====================================================

        weightTrainingTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        if (
                                e.getClickCount() == 2
                                        &&
                                SwingUtilities.isLeftMouseButton(
                                        e
                                )
                        ) {

                            int row =
                                    weightTrainingTable
                                            .rowAtPoint(
                                                    e.getPoint()
                                            );


                            if (
                                    row >= 0
                            ) {

                                weightTrainingTable
                                        .setRowSelectionInterval(
                                                row,
                                                row
                                        );


                                editWeightTrainingRow(
                                        row
                                );
                            }
                        }
                    }
                }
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


        copyButton.addActionListener(
                e -> copyStrengthWorkout()
        );


        moveUpButton.addActionListener(
                e -> moveSelectedWeightTraining(
                        true,
                        strengthArrangeBox
                )
        );


        moveDownButton.addActionListener(
                e -> moveSelectedWeightTraining(
                        false,
                        strengthArrangeBox
                )
        );


        refreshButton.addActionListener(
                e -> {

                    try {

                        LocalDate selectedDate =
                                parseDate(
                                        searchDateField
                                                .getText()
                                                .trim()
                                );


                        refreshWeightTrainingTableForDate(
                                selectedDate
                        );


                        if (
                                weightProgressPanel != null
                        ) {

                            weightProgressPanel
                                    .loadExercises();
                        }

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Enter the date as MM-DD-YYYY.",
                                "Refresh Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
        );


        strengthArrangeBox.addActionListener(
                e -> {

                    if (
                            weightTrainingTable.getRowSorter() == null
                    ) {

                        return;
                    }


                    @SuppressWarnings("unchecked")
                    javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                            (javax.swing.table.TableRowSorter<DefaultTableModel>)
                                    weightTrainingTable.getRowSorter();


                    String selected =
                            (String)
                                    strengthArrangeBox
                                            .getSelectedItem();


                    if (
                            "A to Z".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                2,
                                                SortOrder.ASCENDING
                                        )
                                )
                        );

                    } else if (
                            "Z to A".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                2,
                                                SortOrder.DESCENDING
                                        )
                                )
                        );

                    } else if (
                            "Group by Equipment".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                3,
                                                SortOrder.ASCENDING
                                        ),
                                        new RowSorter.SortKey(
                                                2,
                                                SortOrder.ASCENDING
                                        )
                                )
                        );

                    } else {

                        sorter.setSortKeys(
                                null
                        );
                    }
                }
        );


        installStrengthDragReorder(
                strengthArrangeBox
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


        JButton copyButton =
                new JButton(
                        "Copy Hold Workout From Date"
                );


        JButton moveUpButton =
                new JButton(
                        "Move Up"
                );


        JButton moveDownButton =
                new JButton(
                        "Move Down"
                );


        JButton refreshButton =
                new JButton(
                        "Refresh Hold"
                );


        JComboBox<String> holdArrangeBox =
                new JComboBox<>(
                        new String[] {
                                "Original Order",
                                "A to Z",
                                "Z to A"
                        }
                );


        buttonPanel.add(
                editButton
        );


        buttonPanel.add(
                deleteButton
        );


        buttonPanel.add(
                copyButton
        );


        buttonPanel.add(
                moveUpButton
        );


        buttonPanel.add(
                moveDownButton
        );


        buttonPanel.add(
                refreshButton
        );


        buttonPanel.add(
                new JLabel(
                        "Arrange:"
                )
        );


        buttonPanel.add(
                holdArrangeBox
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


        // Click any column header to sort ascending / descending.
        holdTrainingTable.setAutoCreateRowSorter(
                true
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


        copyButton.addActionListener(
                e -> copyHoldWorkout()
        );


        moveUpButton.addActionListener(
                e -> moveSelectedHoldTraining(
                        true,
                        holdArrangeBox
                )
        );


        moveDownButton.addActionListener(
                e -> moveSelectedHoldTraining(
                        false,
                        holdArrangeBox
                )
        );


        refreshButton.addActionListener(
                e -> {

                    try {

                        LocalDate selectedDate =
                                parseDate(
                                        searchDateField
                                                .getText()
                                                .trim()
                                );


                        refreshHoldTrainingTableForDate(
                                selectedDate
                        );


                        if (
                                holdProgressPanel != null
                        ) {

                            holdProgressPanel
                                    .loadExercises();
                        }

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                                this,
                                "Enter the date as MM-DD-YYYY.",
                                "Refresh Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
        );


        holdArrangeBox.addActionListener(
                e -> {

                    if (
                            holdTrainingTable.getRowSorter() == null
                    ) {

                        return;
                    }


                    @SuppressWarnings("unchecked")
                    javax.swing.table.TableRowSorter<DefaultTableModel> sorter =
                            (javax.swing.table.TableRowSorter<DefaultTableModel>)
                                    holdTrainingTable.getRowSorter();


                    String selected =
                            (String)
                                    holdArrangeBox
                                            .getSelectedItem();


                    if (
                            "A to Z".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                2,
                                                SortOrder.ASCENDING
                                        )
                                )
                        );

                    } else if (
                            "Z to A".equals(
                                    selected
                            )
                    ) {

                        sorter.setSortKeys(
                                java.util.List.of(
                                        new RowSorter.SortKey(
                                                2,
                                                SortOrder.DESCENDING
                                        )
                                )
                        );

                    } else {

                        sorter.setSortKeys(
                                null
                        );
                    }
                }
        );


        installHoldDragReorder(
                holdArrangeBox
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

                workout.getReps(),

                workout.getArmPattern()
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


        int modelRow =
                detailTable.convertRowIndexToModel(
                        row
                );


        Object[] beforeSnapshot =
                cardioSnapshot(
                        modelRow
                );


        try {

            int cardioId =
                    Integer.parseInt(
                            tableModel
                                    .getValueAt(
                                            modelRow,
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

                Object[] afterSnapshot =
                        new Object[] {
                                cardioId,
                                date,
                                machine,
                                minutes,
                                calories
                        };


                recordCardioEdit(
                        beforeSnapshot,
                        afterSnapshot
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


        int modelRow =
                detailTable.convertRowIndexToModel(
                        row
                );


        int cardioId =
                Integer.parseInt(
                        tableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        String dateText =
                tableModel
                        .getValueAt(
                                modelRow,
                                2
                        )
                        .toString();


        String machine =
                tableModel
                        .getValueAt(
                                modelRow,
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


            int recoveryId =
                    recoveryDAO
                            .findLatestCardioRecoveryId(
                                    cardioId
                            );


            if (
                    recoveryId >= 0
            ) {

                recordCardioDelete(
                        cardioId,
                        recoveryId,
                        date
                );
            }


            refreshRecoveryTable();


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


            String armPattern =
                    armPatternBox == null
                            ? "Not Applicable"
                            : (String)
                            armPatternBox
                                    .getSelectedItem();


            workout.setArmPattern(
                    armPattern
            );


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


                armPatternBox.setSelectedItem(
                        "Not Applicable"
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

    // =========================================================
    // EDIT ONE OR MULTIPLE SELECTED WEIGHT-TRAINING ENTRIES
    // =========================================================

    private void editSelectedWeightTraining() {

        int[] selectedRows =
                weightTrainingTable
                        .getSelectedRows();


        if (
                selectedRows.length == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select one or more weight-training entries first."
            );

            return;
        }


        // Save database IDs first because the table can refresh
        // after each edited entry.

        List<Integer> detailIds =
                new ArrayList<>();


        for (
                int row : selectedRows
        ) {

            detailIds.add(
                    Integer.parseInt(
                            weightTrainingTableModel
                                    .getValueAt(
                                            row,
                                            0
                                    )
                                    .toString()
                    )
            );
        }


        for (
                int detailId : detailIds
        ) {

            int currentRow =
                    findWeightTrainingRowById(
                            detailId
                    );


            if (
                    currentRow >= 0
            ) {

                weightTrainingTable
                        .setRowSelectionInterval(
                                currentRow,
                                currentRow
                        );


                editWeightTrainingRow(
                        currentRow
                );
            }
        }
    }


    // =========================================================
    // FIND CURRENT TABLE ROW BY DATABASE ID
    // =========================================================

    private int findWeightTrainingRowById(
            int detailId) {

        for (
                int row = 0;
                row < weightTrainingTableModel.getRowCount();
                row++
        ) {

            Object value =
                    weightTrainingTableModel
                            .getValueAt(
                                    row,
                                    0
                            );


            if (
                    value != null
                            &&
                    Integer.parseInt(
                            value.toString()
                    ) == detailId
            ) {

                return row;
            }
        }


        return -1;
    }


    private void editWeightTrainingRow(
            int row) {

        if (
                row < 0
                        ||
                row >= weightTrainingTableModel.getRowCount()
        ) {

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


        Object[] beforeSnapshot =
                strengthSnapshot(
                        row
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


        JComboBox<String> armPatternEdit =
                new JComboBox<>(
                        new String[] {
                                "Not Applicable",
                                "Both Arms",
                                "Both / Single / Both",
                                "One Arm at a Time"
                        }
                );


        Object existingArmPattern =
                weightTrainingTableModel
                        .getValueAt(
                                row,
                                12
                        );


        if (
                existingArmPattern != null
                        &&
                !existingArmPattern
                        .toString()
                        .trim()
                        .isEmpty()
        ) {

            armPatternEdit.setSelectedItem(
                    existingArmPattern.toString()
            );
        }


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


        form.add(
                new JLabel(
                        "Arm Pattern:"
                )
        );


        form.add(
                armPatternEdit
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


            String armPattern =
                    (String)
                            armPatternEdit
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
                                    assistanceWeight,
                                    armPattern
                            )
            ) {

                Object[] afterSnapshot =
                        new Object[] {
                                detailId,
                                date,
                                exercise,
                                equipment,
                                bandResistance == null
                                        ? ""
                                        : bandResistance,
                                left,
                                right,
                                bar,
                                total,
                                assistanceWeight,
                                sets,
                                reps,
                                armPattern
                        };


                recordStrengthEdit(
                        beforeSnapshot,
                        afterSnapshot
                );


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

    // =========================================================
    // COPY STRENGTH WORKOUT
    // =========================================================

    private void copyStrengthWorkout() {

        String sourceText =
                searchDateField == null
                        ? formatDate(
                                LocalDate.now()
                        )
                        : searchDateField
                                .getText()
                                .trim();


        JTextField sourceDateField =
                new JTextField(
                        sourceText,
                        12
                );


        JTextField targetDateField =
                new JTextField(
                        formatDate(
                                LocalDate.now()
                        ),
                        12
                );


        JComboBox<String> targetPatternBox =
                new JComboBox<>(
                        new String[] {
                                "Both Arms",
                                "Both / Single / Both",
                                "One Arm at a Time",
                                "Not Applicable"
                        }
                );


        try {

            targetPatternBox.setSelectedItem(
                    getDefaultArmPatternForDate(
                            parseDate(
                                    targetDateField
                                            .getText()
                            )
                    )
            );

        } catch (Exception ignored) {

            targetPatternBox.setSelectedItem(
                    "Not Applicable"
            );
        }


        targetDateField
                .getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {

                            private void updatePattern() {

                                try {

                                    LocalDate targetDate =
                                            parseDate(
                                                    targetDateField
                                                            .getText()
                                                            .trim()
                                            );


                                    targetPatternBox.setSelectedItem(
                                            getDefaultArmPatternForDate(
                                                    targetDate
                                            )
                                    );

                                } catch (Exception ignored) {

                                    // Leave the user's current selection
                                    // while the date is incomplete.
                                }
                            }


                            @Override
                            public void insertUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updatePattern();
                            }


                            @Override
                            public void removeUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updatePattern();
                            }


                            @Override
                            public void changedUpdate(
                                    javax.swing.event.DocumentEvent e) {

                                updatePattern();
                            }
                        }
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
                        "Source Date:"
                )
        );

        form.add(
                sourceDateField
        );


        form.add(
                new JLabel(
                        "Target Date:"
                )
        );

        form.add(
                targetDateField
        );


        form.add(
                new JLabel(
                        "Target Arm Pattern:"
                )
        );

        form.add(
                targetPatternBox
        );


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        form,
                        "Copy Strength Workout",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );


        if (
                choice != JOptionPane.OK_OPTION
        ) {

            return;
        }


        try {

            LocalDate sourceDate =
                    parseDate(
                            sourceDateField
                                    .getText()
                                    .trim()
                    );


            LocalDate targetDate =
                    parseDate(
                            targetDateField
                                    .getText()
                                    .trim()
                    );


            if (
                    sourceDate.equals(
                            targetDate
                    )
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Source date and target date must be different.",
                        "Copy Workout",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }


            String targetArmPattern =
                    (String)
                            targetPatternBox
                                    .getSelectedItem();


            List<WeightTraining> sourceWorkout =
                    weightTrainingDAO
                            .getWeightTrainingByDate(
                                    sourceDate
                            );


            if (
                    sourceWorkout.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "No strength-training workout was found for "
                                +
                        formatDate(
                                sourceDate
                        )
                                +
                        ".",
                        "Copy Workout",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }


            List<WeightTraining> targetWorkout =
                    weightTrainingDAO
                            .getWeightTrainingByDate(
                                    targetDate
                            );


            if (
                    !targetWorkout.isEmpty()
            ) {

                int overwriteChoice =
                        JOptionPane.showConfirmDialog(
                                this,
                                "Strength-training entries already exist for "
                                        +
                                formatDate(
                                        targetDate
                                )
                                        +
                                ".\n\n"
                                        +
                                "Copying will ADD another copy of the source workout.\n"
                                        +
                                "Continue?",
                                "Target Date Already Has Training",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );


                if (
                        overwriteChoice != JOptionPane.YES_OPTION
                ) {

                    return;
                }
            }


            boolean copied =
                    weightTrainingDAO
                            .copyWorkout(
                                    sourceDate,
                                    targetDate,
                                    targetArmPattern
                            );


            if (
                    copied
            ) {

                searchDateField.setText(
                        formatDate(
                                targetDate
                        )
                );


                weightHistoryDateField.setText(
                        formatDate(
                                targetDate
                        )
                );


                refreshWeightTrainingTableForDate(
                        targetDate
                );


                weightProgressPanel.loadExercises();


                JOptionPane.showMessageDialog(
                        this,
                        "Strength workout copied successfully!\n\n"
                                +
                        formatDate(
                                sourceDate
                        )
                                +
                        "  →  "
                                +
                        formatDate(
                                targetDate
                        )
                                +
                        "\nTarget arm pattern: "
                                +
                        targetArmPattern,
                        "Workout Copied",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "The strength workout could not be copied.",
                        "Copy Workout Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }


        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter both dates as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not copy the strength workout.\n\n"
                            +
                    "Error: "
                            +
                    e.getMessage(),
                    "Copy Workout Error",
                    JOptionPane.ERROR_MESSAGE
            );


            e.printStackTrace();
        }
    }


    // =========================================================
    // DEFAULT ARM PATTERN FOR TARGET DAY
    // =========================================================

    private String getDefaultArmPatternForDate(
            LocalDate date) {

        if (
                date == null
        ) {

            return "Not Applicable";
        }


        switch (
                date.getDayOfWeek()
        ) {

            case MONDAY:

                return "Both Arms";


            case WEDNESDAY:

                return "Both / Single / Both";


            case FRIDAY:

                return "One Arm at a Time";


            default:

                return "Not Applicable";
        }
    }


    private void deleteSelectedWeightTraining() {

        int[] selectedRows =
                weightTrainingTable
                        .getSelectedRows();


        if (
                selectedRows.length == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select one or more weight-training entries first."
            );

            return;
        }


        List<Integer> weightIds =
                new ArrayList<>();


        LocalDate deletedDate =
                null;


        StringBuilder exercises =
                new StringBuilder();


        for (
                int row : selectedRows
        ) {

            int modelRow =
                    weightTrainingTable.convertRowIndexToModel(
                            row
                    );


            int weightId =
                    Integer.parseInt(
                            weightTrainingTableModel
                                    .getValueAt(
                                            modelRow,
                                            0
                                    )
                                    .toString()
                    );


            if (
                    deletedDate == null
            ) {

                deletedDate =
                        parseDate(
                                weightTrainingTableModel
                                        .getValueAt(
                                                modelRow,
                                                1
                                        )
                                        .toString()
                        );
            }


            String exercise =
                    weightTrainingTableModel
                            .getValueAt(
                                    modelRow,
                                    2
                            )
                            .toString();


            weightIds.add(
                    weightId
            );


            exercises
                    .append("• ")
                    .append(exercise)
                    .append("\n");
        }


        String message;


        if (
                selectedRows.length == 1
        ) {

            message =
                    "Delete this strength-training entry?\n\n"
                            +
                    exercises;

        } else {

            message =
                    "Delete these "
                            +
                    selectedRows.length
                            +
                    " strength-training entries?\n\n"
                            +
                    exercises;
        }


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        message,
                        "Delete Strength Training",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice != JOptionPane.YES_OPTION
        ) {

            return;
        }


        int deletedCount =
                0;


        int failedCount =
                0;


        for (
                int weightId : weightIds
        ) {

            if (
                    weightTrainingDAO
                            .deleteWeightTraining(
                                    weightId
                            )
            ) {

                deletedCount++;

            } else {

                failedCount++;
            }
        }


        List<Integer> recoveryIds =
                new ArrayList<>();


        if (
                deletedCount == weightIds.size()
        ) {

            for (
                    int weightId : weightIds
            ) {

                int recoveryId =
                        recoveryDAO
                                .findLatestWeightRecoveryId(
                                        weightId
                                );


                if (
                        recoveryId >= 0
                ) {

                    recoveryIds.add(
                            recoveryId
                    );
                }
            }


            if (
                    recoveryIds.size()
                            ==
                    weightIds.size()
            ) {

                recordStrengthDelete(
                        new ArrayList<>(
                                weightIds
                        ),
                        recoveryIds,
                        deletedDate
                );
            }
        }


        refreshRecoveryTable();


        LocalDate refreshDate =
                null;


        try {

            if (
                    searchDateField != null
                            &&
                    !searchDateField
                            .getText()
                            .trim()
                            .isEmpty()
            ) {

                refreshDate =
                        parseDate(
                                searchDateField
                                        .getText()
                                        .trim()
                        );
            }

        } catch (Exception ignored) {

        }


        if (
                refreshDate != null
        ) {

            refreshWeightTrainingTableForDate(
                    refreshDate
            );

        } else {

            refreshWeightTrainingTable();
        }


        weightProgressPanel
                .loadExercises();


        if (
                failedCount == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    deletedCount
                            +
                    (
                            deletedCount == 1
                                    ? " strength-training entry deleted successfully!"
                                    : " strength-training entries deleted successfully!"
                    )
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    deletedCount
                            +
                    " entries deleted.\n"
                            +
                    failedCount
                            +
                    " entries could not be deleted.",
                    "Delete Strength Training",
                    JOptionPane.WARNING_MESSAGE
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

    // =========================================================
    // COPY HOLD WORKOUT FROM DATE
    // =========================================================

    private void copyHoldWorkout() {

        String sourceText =
                searchDateField == null
                        ? formatDate(
                                LocalDate.now()
                        )
                        : searchDateField
                                .getText()
                                .trim();


        JTextField sourceDateField =
                new JTextField(
                        sourceText,
                        12
                );


        JTextField targetDateField =
                new JTextField(
                        formatDate(
                                LocalDate.now()
                        ),
                        12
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
                        "Source Date:"
                )
        );


        form.add(
                sourceDateField
        );


        form.add(
                new JLabel(
                        "Target Date:"
                )
        );


        form.add(
                targetDateField
        );


        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        form,
                        "Copy Hold Workout",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );


        if (
                choice != JOptionPane.OK_OPTION
        ) {

            return;
        }


        try {

            LocalDate sourceDate =
                    parseDate(
                            sourceDateField
                                    .getText()
                                    .trim()
                    );


            LocalDate targetDate =
                    parseDate(
                            targetDateField
                                    .getText()
                                    .trim()
                    );


            if (
                    sourceDate.equals(
                            targetDate
                    )
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Source date and target date must be different.",
                        "Copy Hold Workout",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }


            List<HoldTraining> sourceWorkout =
                    holdTrainingDAO
                            .getHoldTrainingByDate(
                                    sourceDate
                            );


            if (
                    sourceWorkout.isEmpty()
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "No hold-training workout was found for "
                                +
                        formatDate(
                                sourceDate
                        )
                                +
                        ".",
                        "Copy Hold Workout",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }


            List<HoldTraining> targetWorkout =
                    holdTrainingDAO
                            .getHoldTrainingByDate(
                                    targetDate
                            );


            if (
                    !targetWorkout.isEmpty()
            ) {

                int continueChoice =
                        JOptionPane.showConfirmDialog(
                                this,
                                "Hold-training entries already exist for "
                                        +
                                formatDate(
                                        targetDate
                                )
                                        +
                                ".\n\n"
                                        +
                                "Copying will ADD another copy of the source hold workout.\n"
                                        +
                                "Continue?",
                                "Target Date Already Has Hold Training",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                        );


                if (
                        continueChoice != JOptionPane.YES_OPTION
                ) {

                    return;
                }
            }


            int copiedCount =
                    0;


            int failedCount =
                    0;


            for (
                    HoldTraining source : sourceWorkout
            ) {

                HoldTraining copy =
                        new HoldTraining(
                                targetDate,
                                source.getExercise(),
                                source.getMinutes(),
                                source.getSeconds(),
                                source.getSets()
                        );


                if (
                        holdTrainingDAO
                                .saveHoldTraining(
                                        copy
                                )
                ) {

                    copiedCount++;

                } else {

                    failedCount++;
                }
            }


            searchDateField.setText(
                    formatDate(
                            targetDate
                    )
            );


            refreshHoldTrainingTableForDate(
                    targetDate
            );


            holdProgressPanel
                    .loadExercises();


            if (
                    failedCount == 0
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        copiedCount
                                +
                        (
                                copiedCount == 1
                                        ? " hold-training entry copied successfully!\n\n"
                                        : " hold-training entries copied successfully!\n\n"
                        )
                                +
                        formatDate(
                                sourceDate
                        )
                                +
                        "  →  "
                                +
                        formatDate(
                                targetDate
                        ),
                        "Hold Workout Copied",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        copiedCount
                                +
                        " hold-training entries copied.\n"
                                +
                        failedCount
                                +
                        " entries could not be copied.",
                        "Copy Hold Workout",
                        JOptionPane.WARNING_MESSAGE
                );
            }


        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter both dates as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not copy the hold workout.\n\n"
                            +
                    "Error: "
                            +
                    e.getMessage(),
                    "Copy Hold Workout Error",
                    JOptionPane.ERROR_MESSAGE
            );


            e.printStackTrace();
        }
    }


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


        int modelRow =
                holdTrainingTable.convertRowIndexToModel(
                        row
                );


        int detailId =
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        Object[] beforeSnapshot =
                holdSnapshot(
                        modelRow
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

                Object[] afterSnapshot =
                        new Object[] {
                                detailId,
                                date,
                                exercise,
                                minutes,
                                seconds,
                                sets
                        };


                recordHoldEdit(
                        beforeSnapshot,
                        afterSnapshot
                );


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


        int modelRow =
                holdTrainingTable.convertRowIndexToModel(
                        row
                );


        int detailId =
                Integer.parseInt(
                        holdTrainingTableModel
                                .getValueAt(
                                        modelRow,
                                        0
                                )
                                .toString()
                );


        String date =
                holdTrainingTableModel
                        .getValueAt(
                                modelRow,
                                1
                        )
                        .toString();


        String exercise =
                holdTrainingTableModel
                        .getValueAt(
                                modelRow,
                                2
                        )
                        .toString();


        String total =
                holdTrainingTableModel
                        .getValueAt(
                                modelRow,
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

            LocalDate deletedDate =
                    parseDate(
                            date
                    );


            int recoveryId =
                    recoveryDAO
                            .findLatestHoldRecoveryId(
                                    detailId
                            );


            if (
                    recoveryId >= 0
            ) {

                recordHoldDelete(
                        detailId,
                        recoveryId,
                        deletedDate
                );
            }


            refreshRecoveryTable();


            refreshHoldTrainingTableForDate(
                    deletedDate
            );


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
