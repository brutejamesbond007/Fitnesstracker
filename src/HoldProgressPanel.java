import javax.swing.*;

import java.awt.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.List;


public class HoldProgressPanel
        extends JPanel {

    private final HoldTrainingDAO holdTrainingDAO;

    private JComboBox<String> exerciseBox;

    private JComboBox<String> trackBox;

    private JButton refreshButton;

    private GraphPanel graphPanel;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public HoldProgressPanel(
            HoldTrainingDAO holdTrainingDAO) {

        this.holdTrainingDAO =
                holdTrainingDAO;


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
                new JComboBox<>(
                        new String[] {
                                "Hold Time Per Set",
                                "Total Hold Time"
                        }
                );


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
        // GRAPH PANEL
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

        refreshButton.addActionListener(
                e -> refreshGraph()
        );


        exerciseBox.addActionListener(
                e -> refreshGraph()
        );


        trackBox.addActionListener(
                e -> refreshGraph()
        );


        // =====================================================
        // INITIAL LOAD
        // =====================================================

        loadExercises();
    }


    // =========================================================
    // LOAD EXERCISE LIST
    // =========================================================

    public void loadExercises() {

        String previousSelection =
                (String)
                        exerciseBox
                                .getSelectedItem();


        exerciseBox.removeAllItems();


        List<String> exercises =
                holdTrainingDAO
                        .getExerciseNames();


        for (
                String exercise : exercises
        ) {

            exerciseBox.addItem(
                    exercise
            );
        }


        if (
                previousSelection != null
        ) {

            exerciseBox.setSelectedItem(
                    previousSelection
            );
        }


        refreshGraph();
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


        List<HoldTraining> workouts =
                holdTrainingDAO
                        .getHoldProgress(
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

        private List<HoldTraining> workouts;


        // =====================================================
        // CONSTRUCTOR
        // =====================================================

        public GraphPanel() {

            setBackground(
                    Color.WHITE
            );
        }


        // =====================================================
        // SET GRAPH DATA
        // =====================================================

        public void setData(
                String exercise,
                String track,
                List<HoldTraining> workouts) {

            this.exercise =
                    exercise;

            this.track =
                    track;

            this.workouts =
                    workouts;


            repaint();
        }


        // =====================================================
        // VALUE TO GRAPH
        // =====================================================

        private int getTrackedValue(
                HoldTraining workout) {

            if (
                    "Total Hold Time".equals(
                            track
                    )
            ) {

                return workout
                        .getTotalSeconds();
            }


            return workout
                    .getSecondsPerSet();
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
                        "No hold progression data";


                FontMetrics fm =
                        g2.getFontMetrics();


                int x =
                        (
                                width
                                        -
                                fm.stringWidth(
                                        message
                                )
                        )
                                /
                        2;


                int y =
                        height
                                /
                        2;


                g2.drawString(
                        message,
                        x,
                        y
                );


                g2.dispose();


                return;
            }


            // =================================================
            // TITLE
            // =================================================

            String title =
                    exercise
                            +
                    " - "
                            +
                    track
                            +
                    " Progress";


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


            int titleX =
                    (
                            width
                                    -
                            titleMetrics
                                    .stringWidth(
                                            title
                                    )
                    )
                            /
                    2;


            g2.drawString(
                    title,
                    titleX,
                    35
            );


            // =================================================
            // HIGHEST / AVERAGE
            // =================================================

            int highest =
                    0;


            int total =
                    0;


            for (
                    HoldTraining workout : workouts
            ) {

                int value =
                        getTrackedValue(
                                workout
                        );


                if (
                        value > highest
                ) {

                    highest =
                            value;
                }


                total +=
                        value;
            }


            double average =
                    total
                            /
                    (
                            double
                    )
                    workouts.size();


            String summary =
                    "Entries: "
                            +
                    workouts.size()
                            +
                    "    Average: "
                            +
                    formatSeconds(
                            (
                                    int
                            )
                            Math.round(
                                    average
                            )
                    )
                            +
                    "    Highest: "
                            +
                    formatSeconds(
                            highest
                    );


            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            13
                    )
            );


            FontMetrics summaryMetrics =
                    g2.getFontMetrics();


            int summaryX =
                    (
                            width
                                    -
                            summaryMetrics
                                    .stringWidth(
                                            summary
                                    )
                    )
                            /
                    2;


            g2.drawString(
                    summary,
                    summaryX,
                    58
            );


            // =================================================
            // GRAPH DIMENSIONS
            // =================================================

            int leftMargin =
                    80;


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

            int maxValue =
                    highest;


            if (
                    maxValue <= 0
            ) {

                maxValue =
                        30;
            }


            maxValue =
                    (
                            int
                    )
                    (
                            Math.ceil(
                                    maxValue
                                            /
                                    30.0
                            )
                                    *
                            30
                    );


            maxValue =
                    (
                            int
                    )
                    (
                            maxValue
                                    *
                            1.20
                    );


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
            // Y AXIS TITLE
            // =================================================

            g2.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            12
                    )
            );


            g2.drawString(
                    "Hold Time",
                    10,
                    topMargin
                            -
                    15
            );


            // =================================================
            // GRID LINES
            // =================================================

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
                        (
                                double
                        )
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
                        formatSeconds(
                                (
                                        int
                                )
                                Math.round(
                                        value
                                )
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

                HoldTraining workout =
                        workouts.get(
                                i
                        );


                int value =
                        getTrackedValue(
                                workout
                        );


                int barHeight =
                        (
                                int
                        )
                        (
                                (
                                        value
                                                /
                                        (
                                                double
                                        )
                                        maxValue
                                )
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
                // DRAW BAR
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
                        formatSeconds(
                                value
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
                // DATE BELOW BAR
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


            int xLabelX =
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
                    2;


            g2.drawString(
                    xLabel,
                    xLabelX,
                    height
                            -
                    20
            );


            g2.dispose();
        }
    }


    // =========================================================
    // FORMAT SECONDS
    // =========================================================

    private String formatSeconds(
            int totalSeconds) {

        int minutes =
                totalSeconds
                        /
                60;


        int seconds =
                totalSeconds
                        %
                60;


        if (
                minutes == 0
        ) {

            return seconds
                    +
                    " sec";
        }


        if (
                seconds == 0
        ) {

            return minutes
                    +
                    " min";
        }


        return minutes
                +
                "m "
                +
                seconds
                +
                "s";
    }
}
