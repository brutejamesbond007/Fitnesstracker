import javax.swing.*;

import java.awt.*;

import java.time.LocalDate;
import java.time.YearMonth;

import java.time.temporal.WeekFields;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class BodyMetricsProgressPanel
        extends JPanel {

    // =========================================================
    // DATABASE
    // =========================================================

    private final BodyMetricsDAO bodyMetricsDAO;


    // =========================================================
    // CONTROLS
    // =========================================================

    private JComboBox<String> metricBox;

    private JComboBox<String> scaleBox;

    private JComboBox<String> viewBox;


    // =========================================================
    // GRAPH
    // =========================================================

    private MetricsChartPanel chartPanel;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public BodyMetricsProgressPanel(
            BodyMetricsDAO bodyMetricsDAO) {

        this.bodyMetricsDAO =
                bodyMetricsDAO;


        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );


        // =====================================================
        // CONTROL PANEL
        // =====================================================

        JPanel controlPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                8
                        )
                );


        String[] metrics = {

                "Weight",
                "BMI",
                "Body Fat %",
                "Muscle Rate %",
                "Lean Body Mass",
                "Subcutaneous Fat %",
                "Visceral Fat",
                "Body Water %",
                "Skeletal Muscle Rate %",
                "Muscle Mass",
                "Bone Mass",
                "Protein %",
                "Basal Metabolism",
                "Body Age",
                "Body Fat Mass",
                "Water Content",
                "Protein Mass",
                "Standard Weight"
        };


        metricBox =
                new JComboBox<>(
                        metrics
                );


        String[] scales = {

                "All Scales",
                "Starfit",
                "FITINDEX"
        };


        scaleBox =
                new JComboBox<>(
                        scales
                );


        // =====================================================
        // WEEKLY / MONTHLY / YEARLY ONLY
        // =====================================================

        String[] views = {

                "Weekly",
                "Monthly",
                "Yearly"
        };


        viewBox =
                new JComboBox<>(
                        views
                );


        JButton refreshButton =
                new JButton(
                        "Refresh"
                );


        controlPanel.add(
                new JLabel(
                        "Metric:"
                )
        );


        controlPanel.add(
                metricBox
        );


        controlPanel.add(
                new JLabel(
                        "Scale:"
                )
        );


        controlPanel.add(
                scaleBox
        );


        controlPanel.add(
                new JLabel(
                        "View:"
                )
        );


        controlPanel.add(
                viewBox
        );


        controlPanel.add(
                refreshButton
        );


        add(
                controlPanel,
                BorderLayout.NORTH
        );


        // =====================================================
        // CHART
        // =====================================================

        chartPanel =
                new MetricsChartPanel();


        add(
                chartPanel,
                BorderLayout.CENTER
        );


        // =====================================================
        // EVENTS
        // =====================================================

        metricBox.addActionListener(

                e -> {

                    updateScaleAvailability();

                    refreshChart();
                }
        );


        scaleBox.addActionListener(
                e -> refreshChart()
        );


        viewBox.addActionListener(
                e -> refreshChart()
        );


        refreshButton.addActionListener(
                e -> refreshChart()
        );


        updateScaleAvailability();


        refreshChart();
    }


    // =========================================================
    // STARFIT-ONLY METRICS
    // =========================================================

    private boolean isStarfitOnlyMetric(
            String metric) {

        return
                "Muscle Rate %".equals(
                        metric
                )
                        ||
                "Body Fat Mass".equals(
                        metric
                )
                        ||
                "Water Content".equals(
                        metric
                )
                        ||
                "Protein Mass".equals(
                        metric
                )
                        ||
                "Standard Weight".equals(
                        metric
                );
    }


    // =========================================================
    // UPDATE SCALE AVAILABILITY
    // =========================================================

    private void updateScaleAvailability() {

        String metric =
                (String)
                        metricBox
                                .getSelectedItem();


        if (
                isStarfitOnlyMetric(
                        metric
                )
        ) {

            scaleBox.setSelectedItem(
                    "Starfit"
            );


            scaleBox.setEnabled(
                    false
            );

        } else {

            scaleBox.setEnabled(
                    true
            );
        }
    }


    // =========================================================
    // REFRESH CHART
    // =========================================================

    public void refreshChart() {

        String metric =
                (String)
                        metricBox
                                .getSelectedItem();


        String selectedScale =
                (String)
                        scaleBox
                                .getSelectedItem();


        String view =
                (String)
                        viewBox
                                .getSelectedItem();


        if (
                metric == null
                        ||
                selectedScale == null
                        ||
                view == null
        ) {

            return;
        }


        // =====================================================
        // STARFIT-ONLY METRIC
        // =====================================================

        if (
                isStarfitOnlyMetric(
                        metric
                )
        ) {

            selectedScale =
                    "Starfit";
        }


        List<MetricSeries> series =
                new ArrayList<>();


        // =====================================================
        // ALL SCALES
        // =====================================================

        if (
                "All Scales".equals(
                        selectedScale
                )
        ) {

            List<BodyMetrics> starfitRecords =
                    bodyMetricsDAO
                            .getBodyMetricsByScale(
                                    "Starfit"
                            );


            List<BodyMetrics> fitindexRecords =
                    bodyMetricsDAO
                            .getBodyMetricsByScale(
                                    "FITINDEX"
                            );


            List<MetricPoint> starfitPoints =
                    createPoints(
                            starfitRecords,
                            metric,
                            view
                    );


            List<MetricPoint> fitindexPoints =
                    createPoints(
                            fitindexRecords,
                            metric,
                            view
                    );


            if (
                    !starfitPoints.isEmpty()
            ) {

                series.add(
                        new MetricSeries(
                                "Starfit",
                                starfitPoints
                        )
                );
            }


            if (
                    !fitindexPoints.isEmpty()
            ) {

                series.add(
                        new MetricSeries(
                                "FITINDEX",
                                fitindexPoints
                        )
                );
            }


        } else {

            // =================================================
            // ONE SCALE
            // =================================================

            List<BodyMetrics> records =
                    bodyMetricsDAO
                            .getBodyMetricsByScale(
                                    selectedScale
                            );


            List<MetricPoint> points =
                    createPoints(
                            records,
                            metric,
                            view
                    );


            if (
                    !points.isEmpty()
            ) {

                series.add(
                        new MetricSeries(
                                selectedScale,
                                points
                        )
                );
            }
        }


        chartPanel.setData(
                metric,
                selectedScale,
                view,
                series
        );
    }


    // =========================================================
    // CREATE POINTS
    // =========================================================

    private List<MetricPoint> createPoints(
            List<BodyMetrics> records,
            String metric,
            String view) {

        if (
                "Weekly".equals(
                        view
                )
        ) {

            return createWeeklyPoints(
                    records,
                    metric
            );
        }


        if (
                "Monthly".equals(
                        view
                )
        ) {

            return createMonthlyPoints(
                    records,
                    metric
            );
        }


        if (
                "Yearly".equals(
                        view
                )
        ) {

            return createYearlyPoints(
                    records,
                    metric
            );
        }


        return createWeeklyPoints(
                records,
                metric
        );
    }


    // =========================================================
    // WEEKLY POINTS
    // =========================================================

    private List<MetricPoint> createWeeklyPoints(
            List<BodyMetrics> records,
            String metric) {

        Map<String, List<Double>> grouped =
                new LinkedHashMap<>();


        WeekFields weekFields =
                WeekFields.of(
                        Locale.US
                );


        for (
                BodyMetrics record :
                        records
        ) {

            LocalDate date =
                    record.getMeasurementDate();


            int week =
                    date.get(
                            weekFields
                                    .weekOfWeekBasedYear()
                    );


            int year =
                    date.get(
                            weekFields
                                    .weekBasedYear()
                    );


            String key =
                    year
                            +
                    "-W"
                            +
                    String.format(
                            Locale.US,
                            "%02d",
                            week
                    );


            grouped
                    .computeIfAbsent(
                            key,
                            k -> new ArrayList<>()
                    )
                    .add(
                            getMetricValue(
                                    record,
                                    metric
                            )
                    );
        }


        return averageGroups(
                grouped
        );
    }


    // =========================================================
    // MONTHLY POINTS
    // =========================================================

    private List<MetricPoint> createMonthlyPoints(
            List<BodyMetrics> records,
            String metric) {

        Map<String, List<Double>> grouped =
                new LinkedHashMap<>();


        for (
                BodyMetrics record :
                        records
        ) {

            YearMonth month =
                    YearMonth.from(
                            record.getMeasurementDate()
                    );


            String key =
                    month.toString();


            grouped
                    .computeIfAbsent(
                            key,
                            k -> new ArrayList<>()
                    )
                    .add(
                            getMetricValue(
                                    record,
                                    metric
                            )
                    );
        }


        return averageGroups(
                grouped
        );
    }


    // =========================================================
    // YEARLY POINTS
    // =========================================================

    private List<MetricPoint> createYearlyPoints(
            List<BodyMetrics> records,
            String metric) {

        Map<String, List<Double>> grouped =
                new LinkedHashMap<>();


        for (
                BodyMetrics record :
                        records
        ) {

            int year =
                    record
                            .getMeasurementDate()
                            .getYear();


            String key =
                    String.valueOf(
                            year
                    );


            grouped
                    .computeIfAbsent(
                            key,
                            k -> new ArrayList<>()
                    )
                    .add(
                            getMetricValue(
                                    record,
                                    metric
                            )
                    );
        }


        return averageGroups(
                grouped
        );
    }


    // =========================================================
    // AVERAGE GROUPS
    // =========================================================

    private List<MetricPoint> averageGroups(
            Map<String, List<Double>> grouped) {

        List<MetricPoint> points =
                new ArrayList<>();


        for (
                Map.Entry<String, List<Double>> entry :
                        grouped.entrySet()
        ) {

            double total =
                    0.0;


            for (
                    double value :
                            entry.getValue()
            ) {

                total +=
                        value;
            }


            double average =
                    total
                            /
                    entry
                            .getValue()
                            .size();


            points.add(
                    new MetricPoint(
                            entry.getKey(),
                            average
                    )
            );
        }


        return points;
    }


    // =========================================================
    // GET METRIC VALUE
    // =========================================================

    private double getMetricValue(
            BodyMetrics record,
            String metric) {

        switch (
                metric
        ) {

            case "Weight":

                return record.getWeight();


            case "BMI":

                return record.getBmi();


            case "Body Fat %":

                return record.getBodyFatPercent();


            case "Muscle Rate %":

                return record.getMuscleRatePercent();


            case "Lean Body Mass":

                return record.getLeanBodyMass();


            case "Subcutaneous Fat %":

                return record.getSubcutaneousFatPercent();


            case "Visceral Fat":

                return record.getVisceralFat();


            case "Body Water %":

                return record.getBodyWaterPercent();


            case "Skeletal Muscle Rate %":

                return record
                        .getSkeletalMuscleRatePercent();


            case "Muscle Mass":

                return record.getMuscleMass();


            case "Bone Mass":

                return record.getBoneMass();


            case "Protein %":

                return record.getProteinPercent();


            case "Basal Metabolism":

                return record.getBasalMetabolism();


            case "Body Age":

                return record.getBodyAge();


            case "Body Fat Mass":

                return record.getBodyFatMass();


            case "Water Content":

                return record.getWaterContent();


            case "Protein Mass":

                return record.getProteinMass();


            case "Standard Weight":

                return record.getStandardWeight();


            default:

                return 0.0;
        }
    }


    // =========================================================
    // METRIC UNIT
    // =========================================================

    private static String getMetricUnit(
            String metric) {

        if (
                metric == null
        ) {

            return "";
        }


        switch (
                metric
        ) {

            case "Weight":
            case "Lean Body Mass":
            case "Muscle Mass":
            case "Bone Mass":
            case "Body Fat Mass":
            case "Water Content":
            case "Protein Mass":
            case "Standard Weight":

                return "lbs";


            case "Body Fat %":
            case "Muscle Rate %":
            case "Subcutaneous Fat %":
            case "Body Water %":
            case "Skeletal Muscle Rate %":
            case "Protein %":

                return "%";


            case "Basal Metabolism":

                return "kcal";


            case "Body Age":

                return "years";


            default:

                return "";
        }
    }


    // =========================================================
    // METRIC POINT
    // =========================================================

    private static class MetricPoint {

        private final String label;

        private final double value;


        private MetricPoint(
                String label,
                double value) {

            this.label =
                    label;


            this.value =
                    value;
        }
    }


    // =========================================================
    // METRIC SERIES
    // =========================================================

    private static class MetricSeries {

        private final String name;

        private final List<MetricPoint> points;


        private MetricSeries(
                String name,
                List<MetricPoint> points) {

            this.name =
                    name;


            this.points =
                    points;
        }
    }


    // =========================================================
    // CHART PANEL
    // =========================================================

    private static class MetricsChartPanel
            extends JPanel {

        private String metric =
                "Weight";


        private String selectedScale =
                "All Scales";


        private String view =
                "Weekly";


        private List<MetricSeries> series =
                new ArrayList<>();


        private MetricsChartPanel() {

            setPreferredSize(
                    new Dimension(
                            900,
                            400
                    )
            );


            setBackground(
                    Color.WHITE
            );
        }


        // =====================================================
        // SET DATA
        // =====================================================

        private void setData(
                String metric,
                String selectedScale,
                String view,
                List<MetricSeries> series) {

            this.metric =
                    metric;


            this.selectedScale =
                    selectedScale;


            this.view =
                    view;


            this.series =
                    series;


            repaint();
        }


        // =====================================================
        // PAINT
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


            try {

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );


                int width =
                        getWidth();


                int height =
                        getHeight();


                int left =
                        90;


                int right =
                        50;


                int top =
                        90;


                int bottom =
                        85;


                int graphWidth =
                        width
                                -
                        left
                                -
                        right;


                int graphHeight =
                        height
                                -
                        top
                                -
                        bottom;


                // =================================================
                // TITLE
                // =================================================

                g2.setColor(
                        Color.BLACK
                );


                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                18
                        )
                );


                String title =
                        metric
                                +
                        " Progress - "
                                +
                        view;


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

                        30
                );


                // =================================================
                // SCALE
                // =================================================

                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                12
                        )
                );


                String subtitle =
                        "Scale: "
                                +
                        selectedScale;


                FontMetrics subtitleMetrics =
                        g2.getFontMetrics();


                g2.drawString(
                        subtitle,

                        (
                                width
                                        -
                                subtitleMetrics
                                        .stringWidth(
                                                subtitle
                                        )
                        )
                                /
                        2,

                        50
                );


                // =================================================
                // NO DATA
                // =================================================

                if (
                        series == null
                                ||
                        series.isEmpty()
                ) {

                    String noData =
                            "No Body Metrics data available.";


                    FontMetrics fm =
                            g2.getFontMetrics();


                    g2.drawString(
                            noData,

                            (
                                    width
                                            -
                                    fm.stringWidth(
                                            noData
                                    )
                            )
                                    /
                            2,

                            height
                                    /
                            2
                    );


                    return;
                }


                // =================================================
                // MIN / MAX
                // =================================================

                double min =
                        Double.MAX_VALUE;


                double max =
                        -Double.MAX_VALUE;


                for (
                        MetricSeries metricSeries :
                                series
                ) {

                    for (
                            MetricPoint point :
                                    metricSeries.points
                    ) {

                        min =
                                Math.min(
                                        min,
                                        point.value
                                );


                        max =
                                Math.max(
                                        max,
                                        point.value
                                );
                    }
                }


                if (
                        min == max
                ) {

                    min -=
                            1.0;


                    max +=
                            1.0;
                }


                double padding =
                        (
                                max
                                        -
                                min
                        )
                                *
                        0.10;


                min -=
                        padding;


                max +=
                        padding;


                int xAxisY =
                        top
                                +
                        graphHeight;


                // =================================================
                // GRID
                // =================================================

                int ySteps =
                        5;


                g2.setFont(
                        new Font(
                                "SansSerif",
                                Font.PLAIN,
                                11
                        )
                );


                for (
                        int i = 0;
                        i <= ySteps;
                        i++
                ) {

                    double ratio =
                            (
                                    double
                            )
                                    i
                                    /
                                    ySteps;


                    int y =
                            xAxisY
                                    -
                            (
                                    int
                            )
                                    (
                                            ratio
                                                    *
                                            graphHeight
                                    );


                    double value =
                            min
                                    +
                            ratio
                                    *
                            (
                                    max
                                            -
                                    min
                            );


                    g2.setColor(
                            new Color(
                                    220,
                                    220,
                                    220
                            )
                    );


                    g2.drawLine(
                            left,
                            y,
                            left
                                    +
                            graphWidth,
                            y
                    );


                    g2.setColor(
                            Color.BLACK
                    );


                    String valueLabel =
                            String.format(
                                    Locale.US,
                                    "%.1f",
                                    value
                            );


                    g2.drawString(
                            valueLabel,
                            25,
                            y + 4
                    );
                }


                // =================================================
                // AXES
                // =================================================

                g2.setColor(
                        Color.BLACK
                );


                g2.drawLine(
                        left,
                        top,
                        left,
                        xAxisY
                );


                g2.drawLine(
                        left,
                        xAxisY,
                        left + graphWidth,
                        xAxisY
                );


                // =================================================
                // UNIT
                // =================================================

                String unit =
                        getMetricUnit(
                                metric
                        );


                if (
                        !unit.isEmpty()
                ) {

                    g2.drawString(
                            unit,
                            25,
                            top - 10
                    );
                }


                // =================================================
                // SERIES COLORS
                // =================================================

                Color[] colors = {

                        new Color(
                                0,
                                102,
                                204
                        ),

                        new Color(
                                204,
                                51,
                                51
                        )
                };


                // =================================================
                // DRAW SERIES
                // =================================================

                int seriesIndex =
                        0;


                for (
                        MetricSeries metricSeries :
                                series
                ) {

                    g2.setColor(
                            colors[
                                    seriesIndex
                                            %
                                    colors.length
                                    ]
                    );


                    drawSeries(
                            g2,
                            metricSeries,
                            min,
                            max,
                            left,
                            xAxisY,
                            graphWidth,
                            graphHeight
                    );


                    seriesIndex++;
                }


                // =================================================
                // LEGEND
                // =================================================

                if (
                        series.size() > 1
                ) {

                    int legendX =
                            left;


                    int legendY =
                            70;


                    seriesIndex =
                            0;


                    for (
                            MetricSeries metricSeries :
                                    series
                    ) {

                        g2.setColor(
                                colors[
                                        seriesIndex
                                                %
                                        colors.length
                                        ]
                        );


                        g2.fillRect(
                                legendX,
                                legendY - 8,
                                15,
                                4
                        );


                        g2.setColor(
                                Color.BLACK
                        );


                        g2.drawString(
                                metricSeries.name,
                                legendX + 20,
                                legendY
                        );


                        legendX +=
                                110;


                        seriesIndex++;
                    }
                }


            } finally {

                g2.dispose();
            }
        }


        // =====================================================
        // DRAW SERIES
        // =====================================================

        private void drawSeries(
                Graphics2D g2,
                MetricSeries metricSeries,
                double min,
                double max,
                int left,
                int xAxisY,
                int graphWidth,
                int graphHeight) {

            List<MetricPoint> points =
                    metricSeries.points;


            int count =
                    points.size();


            if (
                    count == 0
            ) {

                return;
            }


            int previousX =
                    -1;


            int previousY =
                    -1;


            for (
                    int i = 0;
                    i < count;
                    i++
            ) {

                MetricPoint point =
                        points.get(
                                i
                        );


                double xRatio =
                        count == 1
                                ?
                        0.5
                                :
                        (
                                double
                        )
                        i
                                /
                        (
                                count
                                        -
                                1
                        );


                int x =
                        left
                                +
                        (
                                int
                        )
                                (
                                        xRatio
                                                *
                                        graphWidth
                                );


                double yRatio =
                        (
                                point.value
                                        -
                                min
                        )
                                /
                        (
                                max
                                        -
                                min
                        );


                int y =
                        xAxisY
                                -
                        (
                                int
                        )
                                (
                                        yRatio
                                                *
                                        graphHeight
                                );


                if (
                        previousX != -1
                ) {

                    g2.drawLine(
                            previousX,
                            previousY,
                            x,
                            y
                    );
                }


                g2.fillOval(
                        x - 4,
                        y - 4,
                        8,
                        8
                );


                String valueLabel =
                        String.format(
                                Locale.US,
                                "%.1f",
                                point.value
                        );


                g2.drawString(
                        valueLabel,
                        x - 12,
                        y - 9
                );


                if (
                        shouldDrawLabel(
                                i,
                                count
                        )
                ) {

                    FontMetrics fm =
                            g2.getFontMetrics();


                    int labelWidth =
                            fm.stringWidth(
                                    point.label
                            );


                    g2.drawString(
                            point.label,
                            x
                                    -
                            labelWidth
                                    /
                            2,
                            xAxisY + 25
                    );
                }


                previousX =
                        x;


                previousY =
                        y;
            }
        }


        // =====================================================
        // LABEL THINNING
        // =====================================================

        private boolean shouldDrawLabel(
                int index,
                int count) {

            if (
                    count <= 8
            ) {

                return true;
            }


            int interval =
                    (
                            int
                    )
                            Math.ceil(
                                    count
                                            /
                                    8.0
                            );


            return
                    index
                            %
                    interval
                            ==
                    0
                            ||
                    index
                            ==
                    count - 1;
        }
    }
}
