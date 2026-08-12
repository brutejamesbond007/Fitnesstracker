import javax.swing.*;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.List;

public class MachineComparisonPanel extends JPanel {

    // =========================================================
    // FORMAT
    // =========================================================

    private static final DateTimeFormatter DATABASE_DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd"
            );

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );


    // =========================================================
    // DATA
    // =========================================================

    private WorkoutDAO workoutDAO;

    private JComboBox<String> machineComboBox;

    private JComboBox<String> compareComboBox;

    private JLabel titleLabel;

    private JLabel summaryLabel;

    private ChartCanvas chartCanvas;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public MachineComparisonPanel(
            WorkoutDAO workoutDAO) {

        this.workoutDAO =
                workoutDAO;


        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );


        // =====================================================
        // CONTROLS
        // =====================================================

        JPanel controls =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                15,
                                8
                        )
                );


        JLabel machineLabel =
                new JLabel(
                        "Cardio Machine:"
                );


        machineComboBox =
                new JComboBox<>();


        machineComboBox.setPreferredSize(
                new Dimension(
                        180,
                        28
                )
        );


        JLabel compareLabel =
                new JLabel(
                        "Compare:"
                );


        compareComboBox =
                new JComboBox<>(
                        new String[] {
                                "Calories",
                                "Minutes"
                        }
                );


        compareComboBox.setPreferredSize(
                new Dimension(
                        120,
                        28
                )
        );


        JButton refreshButton =
                new JButton(
                        "Refresh"
                );


        controls.add(
                machineLabel
        );


        controls.add(
                machineComboBox
        );


        controls.add(
                compareLabel
        );


        controls.add(
                compareComboBox
        );


        controls.add(
                refreshButton
        );


        // =====================================================
        // TITLE
        // =====================================================

        titleLabel =
                new JLabel(
                        "Machine Comparison",
                        SwingConstants.CENTER
                );


        titleLabel.setFont(
                titleLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD,
                                18f
                        )
        );


        summaryLabel =
                new JLabel(
                        "Select a cardio machine.",
                        SwingConstants.CENTER
                );


        summaryLabel.setFont(
                summaryLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD
                        )
        );


        JPanel top =
                new JPanel();


        top.setLayout(
                new BoxLayout(
                        top,
                        BoxLayout.Y_AXIS
                )
        );


        controls.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        titleLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        summaryLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        top.add(
                controls
        );


        top.add(
                Box.createVerticalStrut(
                        5
                )
        );


        top.add(
                titleLabel
        );


        top.add(
                Box.createVerticalStrut(
                        3
                )
        );


        top.add(
                summaryLabel
        );


        // =====================================================
        // GRAPH
        // =====================================================

        chartCanvas =
                new ChartCanvas();


        add(
                top,
                BorderLayout.NORTH
        );


        add(
                chartCanvas,
                BorderLayout.CENTER
        );


        // =====================================================
        // EVENTS
        // =====================================================

        machineComboBox.addActionListener(

                e -> refreshChart()
        );


        compareComboBox.addActionListener(

                e -> refreshChart()
        );


        refreshButton.addActionListener(

                e -> refreshMachines()
        );


        // =====================================================
        // INITIAL DATA
        // =====================================================

        refreshMachines();
    }


    // =========================================================
    // REFRESH MACHINE LIST
    // =========================================================

    public void refreshMachines() {

        String previousSelection =
                (String)
                        machineComboBox
                                .getSelectedItem();


        List<String> machines =
                workoutDAO
                        .getAllMachines();


        machineComboBox.removeAllItems();


        for (
                String machine : machines
        ) {

            machineComboBox.addItem(
                    machine
            );
        }


        if (
                previousSelection != null
        ) {

            for (
                    int i = 0;
                    i < machineComboBox.getItemCount();
                    i++
            ) {

                if (
                        previousSelection.equalsIgnoreCase(
                                machineComboBox.getItemAt(
                                        i
                                )
                        )
                ) {

                    machineComboBox.setSelectedIndex(
                            i
                    );

                    break;
                }
            }
        }


        if (
                machineComboBox.getItemCount()
                        == 0
        ) {

            titleLabel.setText(
                    "Machine Comparison"
            );


            summaryLabel.setText(
                    "No cardio machine data available."
            );


            chartCanvas.setData(
                    new ArrayList<>(),
                    "Calories"
            );


            return;
        }


        refreshChart();
    }


    // =========================================================
    // REFRESH CHART
    // =========================================================

    public void refreshChart() {

        String machine =
                (String)
                        machineComboBox
                                .getSelectedItem();


        String comparison =
                (String)
                        compareComboBox
                                .getSelectedItem();


        if (
                machine == null
                        ||
                comparison == null
        ) {

            return;
        }


        List<String[]> databaseData =
                workoutDAO
                        .getMachineComparisonData(
                                machine
                        );


        List<MachineDataPoint> points =
                new ArrayList<>();


        int total =
                0;


        int highest =
                0;


        for (
                String[] row : databaseData
        ) {

            try {

                LocalDate date =
                        LocalDate.parse(
                                row[0],
                                DATABASE_DATE_FORMAT
                        );


                int value;


                if (
                        comparison.equals(
                                "Calories"
                        )
                ) {

                    value =
                            Integer.parseInt(
                                    row[1]
                            );

                } else {

                    value =
                            Integer.parseInt(
                                    row[2]
                            );
                }


                points.add(
                        new MachineDataPoint(
                                date.format(
                                        DISPLAY_DATE_FORMAT
                                ),
                                value
                        )
                );


                total +=
                        value;


                if (
                        value > highest
                ) {

                    highest =
                            value;
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        }


        titleLabel.setText(
                machine
                        + " - "
                        + comparison
                        + " by Day"
        );


        if (
                points.isEmpty()
        ) {

            summaryLabel.setText(
                    "No "
                            + comparison.toLowerCase()
                            + " data found for "
                            + machine
                            + "."
            );

        } else {

            double average =
                    (double)
                            total
                            / points.size();


            String unit;


            if (
                    comparison.equals(
                            "Calories"
                    )
            ) {

                unit =
                        "calories";

            } else {

                unit =
                        "minutes";
            }


            summaryLabel.setText(
                    "Entries: "
                            + points.size()
                            + "     Average: "
                            + String.format(
                                    "%.1f",
                                    average
                            )
                            + " "
                            + unit
                            + "     Highest: "
                            + highest
                            + " "
                            + unit
            );
        }


        chartCanvas.setData(
                points,
                comparison
        );
    }


    // =========================================================
    // DATA POINT
    // =========================================================

    private static class MachineDataPoint {

        private String date;

        private int value;


        public MachineDataPoint(
                String date,
                int value) {

            this.date =
                    date;

            this.value =
                    value;
        }


        public String getDate() {

            return date;
        }


        public int getValue() {

            return value;
        }
    }


    // =========================================================
    // CHART CANVAS
    // =========================================================

    private static class ChartCanvas
            extends JPanel {

        private List<MachineDataPoint> data =
                new ArrayList<>();


        private String comparison =
                "Calories";


        public ChartCanvas() {

            setBackground(
                    Color.WHITE
            );


            setBorder(
                    BorderFactory.createEmptyBorder(
                            15,
                            15,
                            15,
                            15
                    )
            );


            addComponentListener(

                    new ComponentAdapter() {

                        @Override
                        public void componentResized(
                                ComponentEvent e) {

                            repaint();
                        }
                    }
            );
        }


        public void setData(
                List<MachineDataPoint> data,
                String comparison) {

            this.data =
                    data;


            this.comparison =
                    comparison;


            repaint();
        }


        // =====================================================
        // PAINT GRAPH
        // =====================================================

        @Override
        protected void paintComponent(
                Graphics graphics) {

            super.paintComponent(
                    graphics
            );


            Graphics2D g2 =
                    (Graphics2D)
                            graphics.create();


            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );


            int width =
                    getWidth();


            int height =
                    getHeight();


            int leftMargin =
                    75;


            int rightMargin =
                    30;


            int topMargin =
                    40;


            int bottomMargin =
                    90;


            int graphWidth =
                    width
                            - leftMargin
                            - rightMargin;


            int graphHeight =
                    height
                            - topMargin
                            - bottomMargin;


            if (
                    graphWidth <= 0
                            ||
                    graphHeight <= 0
            ) {

                g2.dispose();

                return;
            }


            // =================================================
            // NO DATA
            // =================================================

            if (
                    data == null
                            ||
                    data.isEmpty()
            ) {

                g2.setColor(
                        Color.DARK_GRAY
                );


                String message =
                        "No data to display";


                FontMetrics fm =
                        g2.getFontMetrics();


                int x =
                        (
                                width
                                        - fm.stringWidth(
                                        message
                                )
                        ) / 2;


                int y =
                        height / 2;


                g2.drawString(
                        message,
                        x,
                        y
                );


                g2.dispose();

                return;
            }


            // =================================================
            // FIND MAXIMUM
            // =================================================

            int maximum =
                    0;


            for (
                    MachineDataPoint point : data
            ) {

                maximum =
                        Math.max(
                                maximum,
                                point.getValue()
                        );
            }


            if (
                    maximum <= 0
            ) {

                maximum =
                        1;
            }


           int headroomMaximum =
            (int) Math.ceil(
                maximum * 1.15
        );

        int roundedMaximum =
            calculateRoundedMaximum(
                headroomMaximum
        );


            // =================================================
            // AXIS
            // =================================================

            g2.setColor(
                    Color.DARK_GRAY
            );


            g2.drawLine(
                    leftMargin,
                    topMargin,
                    leftMargin,
                    topMargin
                            + graphHeight
            );


            g2.drawLine(
                    leftMargin,
                    topMargin
                            + graphHeight,
                    leftMargin
                            + graphWidth,
                    topMargin
                            + graphHeight
            );


            // =================================================
            // Y AXIS LABEL
            // =================================================

            Font originalFont =
                    g2.getFont();


            Font axisFont =
                    originalFont.deriveFont(
                            Font.BOLD,
                            12f
                    );


            g2.setFont(
                    axisFont
            );


            String yLabel =
                    comparison;


            FontMetrics axisMetrics =
                    g2.getFontMetrics();


            g2.drawString(
                    yLabel,
                    8,
                    topMargin - 12
            );


            // =================================================
            // GRID / Y NUMBERS
            // =================================================

            int divisions =
                    5;


            g2.setFont(
                    originalFont
            );


            for (
                    int i = 0;
                    i <= divisions;
                    i++
            ) {

                int y =
                        topMargin
                                + graphHeight
                                - (
                                i
                                        * graphHeight
                                        / divisions
                        );


                int value =
                        i
                                * roundedMaximum
                                / divisions;


                if (
                        i > 0
                ) {

                    g2.setColor(
                            new Color(
                                    220,
                                    220,
                                    220
                            )
                    );


                    g2.drawLine(
                            leftMargin,
                            y,
                            leftMargin
                                    + graphWidth,
                            y
                    );
                }


                g2.setColor(
                        Color.DARK_GRAY
                );


                String valueText =
                        String.valueOf(
                                value
                        );


                FontMetrics fm =
                        g2.getFontMetrics();


                g2.drawString(
                        valueText,
                        leftMargin
                                - fm.stringWidth(
                                        valueText
                                )
                                - 8,
                        y + 5
                );
            }


            // =================================================
            // BAR SIZE
            // =================================================

            int count =
                    data.size();


            double slotWidth =
                    (double)
                            graphWidth
                            / count;


            int barWidth =
                    (int)
                            (
                                    slotWidth
                                            * 0.60
                            );


            if (
                    barWidth < 10
            ) {

                barWidth =
                        10;
            }


            if (
                    barWidth > 80
            ) {

                barWidth =
                        80;
            }


            // =================================================
            // BARS
            // =================================================

            for (
                    int i = 0;
                    i < count;
                    i++
            ) {

                MachineDataPoint point =
                        data.get(
                                i
                        );


                int barHeight =
                        (int)
                                (
                                        (
                                                (double)
                                                        point.getValue()
                                                        / roundedMaximum
                                        )
                                                * graphHeight
                                );


                int centerX =
                        leftMargin
                                + (int)
                                (
                                        slotWidth
                                                * i
                                        + slotWidth
                                                / 2
                                );


                int barX =
                        centerX
                                - barWidth
                                / 2;


                int barY =
                        topMargin
                                + graphHeight
                                - barHeight;


                // ---------------------------------------------
                // BAR
                // ---------------------------------------------

                g2.setColor(
                        new Color(
                                70,
                                130,
                                180
                        )
                );


                g2.fillRoundRect(
                        barX,
                        barY,
                        barWidth,
                        barHeight,
                        8,
                        8
                );


                // ---------------------------------------------
                // VALUE ABOVE BAR
                // ---------------------------------------------

                g2.setColor(
                        Color.DARK_GRAY
                );


                String valueText =
                        String.valueOf(
                                point.getValue()
                        );


                FontMetrics valueMetrics =
                        g2.getFontMetrics();


                int valueX =
                        centerX
                                - valueMetrics
                                .stringWidth(
                                        valueText
                                )
                                / 2;


               int valueY =
                    barY - 7;

        if (
            valueY < 15
            ) {
    
             valueY = 15;
            }


                g2.drawString(
                        valueText,
                        valueX,
                        valueY
                );


                // ---------------------------------------------
                // DATE
                // ---------------------------------------------

                String dateText =
                        point.getDate();


                FontMetrics dateMetrics =
                        g2.getFontMetrics();


                int dateX =
                        centerX
                                - dateMetrics
                                .stringWidth(
                                        dateText
                                )
                                / 2;


                int dateY =
                        topMargin
                                + graphHeight
                                + 25;


                g2.drawString(
                        dateText,
                        dateX,
                        dateY
                );
            }


            // =================================================
            // X AXIS LABEL
            // =================================================

            g2.setFont(
                    axisFont
            );


            String xLabel =
                    "Workout Date";


            FontMetrics xMetrics =
                    g2.getFontMetrics();


            int xLabelPosition =
                    leftMargin
                            + (
                            graphWidth
                                    - xMetrics.stringWidth(
                                    xLabel
                            )
                    ) / 2;


            g2.drawString(
                    xLabel,
                    xLabelPosition,
                    height - 20
            );


            g2.dispose();
        }


        // =====================================================
        // ROUND Y AXIS
        // =====================================================

        private int calculateRoundedMaximum(
                int maximum) {

            if (
                    maximum <= 10
            ) {

                return 10;
            }


            if (
                    maximum <= 50
            ) {

                return (
                        (
                                maximum + 9
                        )
                                / 10
                ) * 10;
            }


            if (
                    maximum <= 100
            ) {

                return (
                        (
                                maximum + 19
                        )
                                / 20
                ) * 20;
            }


            if (
                    maximum <= 500
            ) {

                return (
                        (
                                maximum + 49
                        )
                                / 50
                ) * 50;
            }


            return (
                    (
                            maximum + 99
                    )
                            / 100
            ) * 100;
        }
    }
}
