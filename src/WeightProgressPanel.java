import javax.swing.*;

import java.awt.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.List;


public class WeightProgressPanel
        extends JPanel {

    private final WeightTrainingDAO weightDAO;

    private JComboBox<String> exerciseBox;

    private JComboBox<String> trackBox;

    private JButton refreshButton;

    private GraphPanel graphPanel;

    private boolean updatingTrackBox =
            false;


    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public WeightProgressPanel(
            WeightTrainingDAO weightDAO) {

        this.weightDAO =
                weightDAO;


        setLayout(
                new BorderLayout()
        );


        // =====================================================
        // TOP CONTROLS
        // =====================================================

        JPanel controls =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                15,
                                10
                        )
                );


        JLabel exerciseLabel =
                new JLabel(
                        "Exercise:"
                );


        exerciseBox =
                new JComboBox<>();


        exerciseBox.setPreferredSize(
                new Dimension(
                        220,
                        28
                )
        );


        JLabel trackLabel =
                new JLabel(
                        "Track:"
                );


        trackBox =
                new JComboBox<>();


        trackBox.setPreferredSize(
                new Dimension(
                        170,
                        28
                )
        );


        refreshButton =
                new JButton(
                        "Refresh"
                );


        controls.add(
                exerciseLabel
        );


        controls.add(
                exerciseBox
        );


        controls.add(
                trackLabel
        );


        controls.add(
                trackBox
        );


        controls.add(
                refreshButton
        );


        add(
                controls,
                BorderLayout.NORTH
        );


        // =====================================================
        // GRAPH
        // =====================================================

        graphPanel =
                new GraphPanel();


        add(
                graphPanel,
                BorderLayout.CENTER
        );


        // =====================================================
        // EVENTS
        // =====================================================

        exerciseBox.addActionListener(
                e -> {

                    if (
                            !updatingTrackBox
                    ) {

                        updateTrackingOptions();

                        refreshGraph();
                    }
                }
        );


        trackBox.addActionListener(
                e -> {

                    if (
                            !updatingTrackBox
                    ) {

                        refreshGraph();
                    }
                }
        );


        refreshButton.addActionListener(
                e -> {

                    loadExercises();

                    refreshGraph();
                }
        );


        // =====================================================
        // INITIAL LOAD
        // =====================================================

        loadExercises();
    }


    // =========================================================
    // LOAD EXERCISES
    // =========================================================

    public void loadExercises() {

        String previous =
                (String)
                        exerciseBox
                                .getSelectedItem();


        exerciseBox.removeAllItems();


        List<String> exercises =
                weightDAO
                        .getExerciseNames();


        for (
                String exercise : exercises
        ) {

            exerciseBox.addItem(
                    exercise
            );
        }


        if (
                previous != null
        ) {

            exerciseBox.setSelectedItem(
                    previous
            );
        }


        updateTrackingOptions();


        refreshGraph();
    }


    // =========================================================
    // UPDATE TRACKING OPTIONS
    //
    // Weights:
    //     Total Weight
    //     Left Weight
    //     Right Weight
    //     Bar Weight
    //     Sets
    //     Reps
    //
    // Resistance Band:
    //     Band Resistance
    //     Sets
    //     Reps
    //
    // Body Weight:
    //     Sets
    //     Reps
    // =========================================================

    private void updateTrackingOptions() {

        String exercise =
                (String)
                        exerciseBox
                                .getSelectedItem();


        updatingTrackBox =
                true;


        trackBox.removeAllItems();


        if (
                exercise == null
        ) {

            updatingTrackBox =
                    false;

            return;
        }


        List<WeightTraining> workouts =
                weightDAO
                        .getWeightProgress(
                                exercise
                        );


        if (
                workouts.isEmpty()
        ) {

            updatingTrackBox =
                    false;

            return;
        }


        // Use the most recent record to determine equipment type.

        WeightTraining latest =
                workouts.get(
                        workouts.size() - 1
                );


        String equipment =
                latest.getEquipment();


        if (
                "Resistance Band".equalsIgnoreCase(
                        equipment
                )
        ) {

            trackBox.addItem(
                    "Band Resistance"
            );


            trackBox.addItem(
                    "Sets"
            );


            trackBox.addItem(
                    "Reps"
            );


        } else if (
                "Body Weight".equalsIgnoreCase(
                        equipment
                )
        ) {

            trackBox.addItem(
                    "Sets"
            );


            trackBox.addItem(
                    "Reps"
            );


        } else {

            trackBox.addItem(
                    "Total Weight"
            );


            trackBox.addItem(
                    "Left Weight"
            );


            trackBox.addItem(
                    "Right Weight"
            );


            trackBox.addItem(
                    "Bar Weight"
            );


            trackBox.addItem(
                    "Sets"
            );


            trackBox.addItem(
                    "Reps"
            );
        }


        if (
                trackBox.getItemCount()
                        > 0
        ) {

            trackBox.setSelectedIndex(
                    0
            );
        }


        updatingTrackBox =
                false;
    }


    // =========================================================
    // REFRESH GRAPH
    // =========================================================

    public void refreshGraph() {

        String exercise =
                (String)
                        exerciseBox
                                .getSelectedItem();


        String track =
                (String)
                        trackBox
                                .getSelectedItem();


        if (
                exercise == null
                        ||
                track == null
        ) {

            graphPanel.setData(
                    null,
                    null,
                    null
            );


            return;
        }


        List<WeightTraining> workouts =
                weightDAO
                        .getWeightProgress(
                                exercise
                        );


        graphPanel.setData(
                exercise,
                track,
                workouts
        );
    }


    // =========================================================
    // GRAPH PANEL
    // =========================================================

    private class GraphPanel
            extends JPanel {

        private String exercise;

        private String track;

        private List<WeightTraining> workouts;


        public GraphPanel() {

            setBackground(
                    Color.WHITE
            );
        }


        // =====================================================
        // SET DATA
        // =====================================================

        public void setData(
                String exercise,
                String track,
                List<WeightTraining> workouts) {

            this.exercise =
                    exercise;

            this.track =
                    track;

            this.workouts =
                    workouts;


            repaint();
        }


        // =====================================================
        // TRACKED NUMERIC VALUE
        // =====================================================

        private double getTrackedValue(
                WeightTraining workout) {

            if (
                    track == null
            ) {

                return 0;
            }


            switch (
                    track
            ) {

                case "Left Weight":

                    return workout
                            .getLeftWeight();


                case "Right Weight":

                    return workout
                            .getRightWeight();


                case "Bar Weight":

                    return workout
                            .getBarWeight();


                case "Sets":

                    return workout
                            .getSets();


                case "Reps":

                    return workout
                            .getReps();


                case "Band Resistance":

                    return getBandResistanceValue(
                            workout
                                    .getBandResistance()
                    );


                case "Total Weight":
                default:

                    return workout
                            .getTotalWeight();
            }
        }


        // =====================================================
        // BAND RESISTANCE SCALE
        //
        // These numbers are ONLY for graph height.
        //
        // They are NOT pounds.
        // =====================================================

        private double getBandResistanceValue(
                String resistance) {

            if (
                    resistance == null
            ) {

                return 0;
            }


            switch (
                    resistance
                            .trim()
                            .toLowerCase()
            ) {

                case "light":

                    return 1;


                case "medium":

                    return 2;


                case "heavy":

                    return 3;


                case "extra heavy":

                    return 4;


                default:

                    return 0;
            }
        }


        // =====================================================
        // DISPLAY VALUE
        // =====================================================

        private String getDisplayValue(
                WeightTraining workout) {

            if (
                    track == null
            ) {

                return "";
            }


            switch (
                    track
            ) {

                case "Band Resistance":

                    String resistance =
                            workout
                                    .getBandResistance();


                    if (
                            resistance == null
                    ) {

                        return "";
                    }


                    return resistance;


                case "Sets":

                    return workout
                            .getSets()
                            +
                            " sets";


                case "Reps":

                    return workout
                            .getReps()
                            +
                            " reps";


                case "Left Weight":

                    return formatNumber(
                            workout
                                    .getLeftWeight()
                    )
                            +
                            " lbs";


                case "Right Weight":

                    return formatNumber(
                            workout
                                    .getRightWeight()
                    )
                            +
                            " lbs";


                case "Bar Weight":

                    return formatNumber(
                            workout
                                    .getBarWeight()
                    )
                            +
                            " lbs";


                case "Total Weight":
                default:

                    return formatNumber(
                            workout
                                    .getTotalWeight()
                    )
                            +
                            " lbs";
            }
        }


        // =====================================================
        // GRAPH TITLE
        // =====================================================

        private String getGraphTitle() {

            if (
                    "Band Resistance".equals(
                            track
                    )
            ) {

                return exercise
                        +
                        " - Resistance Progress";
            }


            return exercise
                    +
                    " - "
                    +
                    track
                    +
                    " Progress";
        }


        // =====================================================
        // Y AXIS TITLE
        // =====================================================

        private String getYAxisTitle() {

            if (
                    track == null
            ) {

                return "";
            }


            switch (
                    track
            ) {

                case "Band Resistance":

                    return "Resistance";


                case "Sets":

                    return "Sets";


                case "Reps":

                    return "Reps";


                default:

                    return "Weight (lbs)";
            }
        }


        // =====================================================
        // DRAW GRAPH
        // =====================================================

        @Override
        protected void paintComponent(
                Graphics g) {

            super.paintComponent(
                    g
            );


            Graphics2D g2 =
                    (Graphics2D)
                            g.create();


            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );


            int width =
                    getWidth();


            int height =
                    getHeight();


            // =================================================
            // NO DATA
            // =================================================

            if (
                    workouts == null
                            ||
                    workouts.isEmpty()
                            ||
                    track == null
            ) {

                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                18
                        )
                );


                g2.setColor(
                        Color.DARK_GRAY
                );


                String message =
                        "No progression data";


                FontMetrics fm =
                        g2.getFontMetrics();


                g2.drawString(
                        message,
                        (
                                width
                                        -
                                fm.stringWidth(
                                        message
                                )
                        )
                                /
                        2,
                        height
                                /
                        2
                );


                g2.dispose();


                return;
            }


            // =================================================
            // TITLE
            // =================================================

            String title =
                    getGraphTitle();


            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            20
                    )
            );


            g2.setColor(
                    Color.DARK_GRAY
            );


            FontMetrics titleMetrics =
                    g2.getFontMetrics();


            g2.drawString(
                    title,
                    (
                            width
                                    -
                            titleMetrics
                                    .stringWidth(
                                            title
                                    )
                    )
                            /
                    2,
                    35
            );


            // =================================================
            // SUMMARY
            // =================================================

            double highest =
                    0;


            double total =
                    0;


            for (
                    WeightTraining workout : workouts
            ) {

                double value =
                        getTrackedValue(
                                workout
                        );


                highest =
                        Math.max(
                                highest,
                                value
                        );


                total +=
                        value;
            }


            double average =
                    total
                            /
                    workouts.size();


            String summary;


            if (
                    "Band Resistance".equals(
                            track
                    )
            ) {

                summary =
                        "Entries: "
                                +
                        workouts.size()
                                +
                        "    Current: "
                                +
                        getDisplayValue(
                                workouts.get(
                                        workouts.size() - 1
                                )
                        );


            } else if (
                    "Sets".equals(
                            track
                    )
                            ||
                    "Reps".equals(
                            track
                    )
            ) {

                summary =
                        "Entries: "
                                +
                        workouts.size()
                                +
                        "    Average: "
                                +
                        formatNumber(
                                average
                        )
                                +
                        "    Highest: "
                                +
                        formatNumber(
                                highest
                        );


            } else {

                summary =
                        "Entries: "
                                +
                        workouts.size()
                                +
                        "    Average: "
                                +
                        formatNumber(
                                average
                        )
                                +
                        " lbs"
                                +
                        "    Highest: "
                                +
                        formatNumber(
                                highest
                        )
                                +
                        " lbs";
            }


            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            13
                    )
            );


            FontMetrics summaryMetrics =
                    g2.getFontMetrics();


            g2.drawString(
                    summary,
                    (
                            width
                                    -
                            summaryMetrics
                                    .stringWidth(
                                            summary
                                    )
                    )
                            /
                    2,
                    58
            );


            // =================================================
            // GRAPH DIMENSIONS
            // =================================================

            int leftMargin =
                    85;


            int rightMargin =
                    35;


            int topMargin =
                    100;


            int bottomMargin =
                    90;


            int graphWidth =
                    width
                            -
                    leftMargin
                            -
                    rightMargin;


            int graphHeight =
                    height
                            -
                    topMargin
                            -
                    bottomMargin;


            if (
                    graphWidth <= 0
                            ||
                    graphHeight <= 0
            ) {

                g2.dispose();


                return;
            }


            int graphBottom =
                    topMargin
                            +
                    graphHeight;


            // =================================================
            // MAX SCALE
            // =================================================

            double maxValue;


            if (
                    "Band Resistance".equals(
                            track
                    )
            ) {

                maxValue =
                        4.5;

            } else {

                maxValue =
                        highest;


                if (
                        maxValue <= 0
                ) {

                    maxValue =
                            10;
                }


                maxValue *=
                        1.20;
            }


            // =================================================
            // AXES
            // =================================================

            g2.setColor(
                    Color.DARK_GRAY
            );


            g2.drawLine(
                    leftMargin,
                    topMargin,
                    leftMargin,
                    graphBottom
            );


            g2.drawLine(
                    leftMargin,
                    graphBottom,
                    leftMargin
                            +
                    graphWidth,
                    graphBottom
            );


            // =================================================
            // Y AXIS LABEL
            // =================================================

            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            12
                    )
            );


            g2.drawString(
                    getYAxisTitle(),
                    8,
                    topMargin
                            -
                    15
            );


            // =================================================
            // GRID
            // =================================================

            if (
                    "Band Resistance".equals(
                            track
                    )
            ) {

                drawBandGrid(
                        g2,
                        leftMargin,
                        graphWidth,
                        graphBottom,
                        graphHeight,
                        maxValue
                );

            } else {

                drawNumericGrid(
                        g2,
                        leftMargin,
                        graphWidth,
                        graphBottom,
                        graphHeight,
                        maxValue
                );
            }


            // =================================================
            // BARS
            // =================================================

            int count =
                    workouts.size();


            double slotWidth =
                    graphWidth
                            /
                    (
                            double
                    )
                    count;


            int barWidth =
                    (
                            int
                    )
                    (
                            slotWidth
                                    *
                            0.50
                    );


            barWidth =
                    Math.max(
                            20,
                            Math.min(
                                    barWidth,
                                    90
                            )
                    );


            for (
                    int i = 0;
                    i < count;
                    i++
            ) {

                WeightTraining workout =
                        workouts.get(
                                i
                        );


                double value =
                        getTrackedValue(
                                workout
                        );


                int barHeight =
                        (
                                int
                        )
                        (
                                value
                                        /
                                maxValue
                                        *
                                graphHeight
                        );


                int centerX =
                        leftMargin
                                +
                        (
                                int
                        )
                        (
                                slotWidth
                                        *
                                i
                                        +
                                slotWidth
                                        /
                                2
                        );


                int x =
                        centerX
                                -
                        barWidth
                                /
                        2;


                int y =
                        graphBottom
                                -
                        barHeight;


                // =============================================
                // BAR
                // =============================================

                g2.setColor(
                        new Color(
                                70,
                                130,
                                180
                        )
                );


                g2.fillRoundRect(
                        x,
                        y,
                        barWidth,
                        barHeight,
                        6,
                        6
                );


                // =============================================
                // VALUE ABOVE BAR
                // =============================================

                String valueText =
                        getDisplayValue(
                                workout
                        );


                g2.setColor(
                        Color.DARK_GRAY
                );


                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                12
                        )
                );


                FontMetrics valueMetrics =
                        g2.getFontMetrics();


                int valueX =
                        centerX
                                -
                        valueMetrics
                                .stringWidth(
                                        valueText
                                )
                                /
                        2;


                int valueY =
                        y
                                -
                        7;


                g2.drawString(
                        valueText,
                        valueX,
                        valueY
                );


                // =============================================
                // DATE
                // =============================================

                LocalDate date =
                        workout
                                .getWorkoutDate();


                String dateText =
                        date.format(
                                dateFormatter
                        );


                FontMetrics dateMetrics =
                        g2.getFontMetrics();


                int dateX =
                        centerX
                                -
                        dateMetrics
                                .stringWidth(
                                        dateText
                                )
                                /
                        2;


                g2.drawString(
                        dateText,
                        dateX,
                        graphBottom
                                +
                        22
                );
            }


            // =================================================
            // X AXIS LABEL
            // =================================================

            String xLabel =
                    "Workout Date";


            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            12
                    )
            );


            FontMetrics xMetrics =
                    g2.getFontMetrics();


            g2.drawString(
                    xLabel,
                    leftMargin
                            +
                    (
                            graphWidth
                                    -
                            xMetrics
                                    .stringWidth(
                                            xLabel
                                    )
                    )
                            /
                    2,
                    height
                            -
                    20
            );


            g2.dispose();
        }


        // =====================================================
        // NUMERIC GRID
        // =====================================================

        private void drawNumericGrid(
                Graphics2D g2,
                int leftMargin,
                int graphWidth,
                int graphBottom,
                int graphHeight,
                double maxValue) {

            int gridLines =
                    5;


            for (
                    int i = 0;
                    i <= gridLines;
                    i++
            ) {

                double value =
                        maxValue
                                *
                        i
                                /
                        gridLines;


                int y =
                        graphBottom
                                -
                        (
                                int
                        )
                        (
                                graphHeight
                                        *
                                i
                                        /
                                (
                                        double
                                )
                                gridLines
                        );


                g2.setColor(
                        new Color(
                                215,
                                215,
                                215
                        )
                );


                g2.drawLine(
                        leftMargin,
                        y,
                        leftMargin
                                +
                        graphWidth,
                        y
                );


                g2.setColor(
                        Color.DARK_GRAY
                );


                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                11
                        )
                );


                String label =
                        formatNumber(
                                value
                        );


                FontMetrics fm =
                        g2.getFontMetrics();


                g2.drawString(
                        label,
                        leftMargin
                                -
                        fm.stringWidth(
                                label
                        )
                                -
                        8,
                        y
                                +
                        4
                );
            }
        }


        // =====================================================
        // BAND RESISTANCE GRID
        // =====================================================

        private void drawBandGrid(
                Graphics2D g2,
                int leftMargin,
                int graphWidth,
                int graphBottom,
                int graphHeight,
                double maxValue) {

            String[] labels = {

                    "",
                    "Light",
                    "Medium",
                    "Heavy",
                    "Extra Heavy"
            };


            for (
                    int level = 1;
                    level <= 4;
                    level++
            ) {

                int y =
                        graphBottom
                                -
                        (
                                int
                        )
                        (
                                level
                                        /
                                maxValue
                                        *
                                graphHeight
                        );


                g2.setColor(
                        new Color(
                                215,
                                215,
                                215
                        )
                );


                g2.drawLine(
                        leftMargin,
                        y,
                        leftMargin
                                +
                        graphWidth,
                        y
                );


                g2.setColor(
                        Color.DARK_GRAY
                );


                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                11
                        )
                );


                String label =
                        labels[
                                level
                        ];


                FontMetrics fm =
                        g2.getFontMetrics();


                g2.drawString(
                        label,
                        leftMargin
                                -
                        fm.stringWidth(
                                label
                        )
                                -
                        8,
                        y
                                +
                        4
                );
            }
        }
    }


    // =========================================================
    // FORMAT NUMBER
    // =========================================================

    private String formatNumber(
            double value) {

        if (
                Math.abs(
                        value
                                -
                        Math.rint(
                                value
                        )
                )
                        <
                0.000001
        ) {

            return String.format(
                    "%.0f",
                    value
            );
        }


        return String.format(
                "%.1f",
                value
        );
    }
}
