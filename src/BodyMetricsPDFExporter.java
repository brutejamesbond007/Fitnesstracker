import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import org.apache.pdfbox.pdmodel.common.PDRectangle;

import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;

import java.time.LocalDate;
import java.time.YearMonth;

import java.time.format.DateTimeFormatter;

import java.time.temporal.WeekFields;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;


public class BodyMetricsPDFExporter {

    // =========================================================
    // PDF SETTINGS
    // =========================================================

    private static final float LEFT_MARGIN =
            55;

    private static final float RIGHT_MARGIN =
            55;

    private static final float TOP_MARGIN =
            55;

    private static final float BOTTOM_MARGIN =
            55;

    private static final float LINE_HEIGHT =
            16;


    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );


    // =========================================================
    // FONTS
    // =========================================================

    private static final PDType1Font TITLE_FONT =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD
            );


    private static final PDType1Font HEADER_FONT =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD
            );


    private static final PDType1Font NORMAL_FONT =
            new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA
            );


    // =========================================================
    // DATABASE
    // =========================================================

    private final BodyMetricsDAO bodyMetricsDAO;


    // =========================================================
    // PDF STATE
    // =========================================================

    private PDDocument document;

    private PDPage page;

    private PDPageContentStream contentStream;

    private float currentY;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public BodyMetricsPDFExporter(
            BodyMetricsDAO bodyMetricsDAO) {

        this.bodyMetricsDAO =
                bodyMetricsDAO;
    }


    // =========================================================
    // EXPORT REPORT
    // =========================================================

    public File exportBodyMetricsReport(
            String viewMode)
            throws IOException {

        List<BodyMetrics> records =
                bodyMetricsDAO
                        .getAllBodyMetrics();


        if (
                records.isEmpty()
        ) {

            throw new IllegalStateException(
                    "No Body Metrics records are available to export."
            );
        }


        // =====================================================
        // VALID REPORT VIEW
        // =====================================================

        if (
                !"Weekly".equalsIgnoreCase(
                        viewMode
                )
                        &&
                !"Monthly".equalsIgnoreCase(
                        viewMode
                )
                        &&
                !"Yearly".equalsIgnoreCase(
                        viewMode
                )
        ) {

            viewMode =
                    "Weekly";
        }


        // =====================================================
        // OUTPUT DIRECTORY
        // =====================================================

        File reportDirectory =
                new File(
                        "BodyMetricsRecords"
                );


        if (
                !reportDirectory.exists()
                        &&
                !reportDirectory.mkdirs()
        ) {

            throw new IOException(
                    "Could not create BodyMetricsRecords directory."
            );
        }


        // =====================================================
        // LATEST DATE
        // =====================================================

        LocalDate latestDate =
                findLatestDate(
                        records
                );


        // =====================================================
        // FILE NAME
        // =====================================================

        String fileName =
                "Body_Metrics_"
                        +
                latestDate.format(
                        DATE_FORMAT
                )
                        +
                "_"
                        +
                viewMode
                        +
                ".pdf";


        File outputFile =
                new File(
                        reportDirectory,
                        fileName
                );


        // =====================================================
        // CREATE DOCUMENT
        // =====================================================

        document =
                new PDDocument();


        try {

            createNewPage();


            writeReportTitle(
                    records,
                    viewMode
            );


            writeLatestMeasurements(
                    records
            );


            writeMeasurementHistory(
                    records
            );


            writeProgressCharts(
                    records,
                    viewMode
            );


            closeContentStream();


            document.save(
                    outputFile
            );


        } finally {

            closeContentStream();


            document.close();
        }


        return outputFile;
    }


    // =========================================================
    // FIND LATEST DATE
    // =========================================================

    private LocalDate findLatestDate(
            List<BodyMetrics> records) {

        LocalDate latest =
                records
                        .get(0)
                        .getMeasurementDate();


        for (
                BodyMetrics metrics :
                        records
        ) {

            if (
                    metrics
                            .getMeasurementDate()
                            .isAfter(
                                    latest
                            )
            ) {

                latest =
                        metrics.getMeasurementDate();
            }
        }


        return latest;
    }


    // =========================================================
    // NEW PAGE
    // =========================================================

    private void createNewPage()
            throws IOException {

        closeContentStream();


        page =
                new PDPage(
                        PDRectangle.LETTER
                );


        document.addPage(
                page
        );


        contentStream =
                new PDPageContentStream(
                        document,
                        page
                );


        currentY =
                page
                        .getMediaBox()
                        .getHeight()
                        -
                TOP_MARGIN;
    }


    // =========================================================
    // CLOSE STREAM
    // =========================================================

    private void closeContentStream()
            throws IOException {

        if (
                contentStream != null
        ) {

            contentStream.close();

            contentStream =
                    null;
        }
    }


    // =========================================================
    // REPORT TITLE
    // =========================================================

    private void writeReportTitle(
            List<BodyMetrics> records,
            String viewMode)
            throws IOException {

        LocalDate firstDate =
                records
                        .get(0)
                        .getMeasurementDate();


        LocalDate lastDate =
                findLatestDate(
                        records
                );


        for (
                BodyMetrics metrics :
                        records
        ) {

            if (
                    metrics
                            .getMeasurementDate()
                            .isBefore(
                                    firstDate
                            )
            ) {

                firstDate =
                        metrics.getMeasurementDate();
            }
        }


        writeCenteredText(
                "FITNESS TRACKER",
                TITLE_FONT,
                20
        );


        currentY -=
                4;


        writeCenteredText(
                "Body Metrics Progress Report",
                HEADER_FONT,
                16
        );


        currentY -=
                4;


        writeCenteredText(
                "Chart View: "
                        +
                viewMode,
                NORMAL_FONT,
                11
        );


        writeCenteredText(
                "Measurements: "
                        +
                firstDate.format(
                        DATE_FORMAT
                )
                        +
                " to "
                        +
                lastDate.format(
                        DATE_FORMAT
                ),
                NORMAL_FONT,
                11
        );


        currentY -=
                18;
    }


    // =========================================================
    // LATEST MEASUREMENTS
    // =========================================================

    private void writeLatestMeasurements(
            List<BodyMetrics> records)
            throws IOException {

        writeSectionHeader(
                "LATEST BODY METRICS"
        );


        BodyMetrics latestStarfit =
                findLatestForScale(
                        records,
                        "Starfit"
                );


        BodyMetrics latestFitindex =
                findLatestForScale(
                        records,
                        "FITINDEX"
                );


        if (
                latestStarfit != null
        ) {

            writeScaleMeasurement(
                    latestStarfit
            );
        }


        if (
                latestFitindex != null
        ) {

            writeScaleMeasurement(
                    latestFitindex
            );
        }
    }


    // =========================================================
    // FIND LATEST FOR SCALE
    // =========================================================

    private BodyMetrics findLatestForScale(
            List<BodyMetrics> records,
            String scale) {

        BodyMetrics latest =
                null;


        for (
                BodyMetrics metrics :
                        records
        ) {

            if (
                    !scale.equalsIgnoreCase(
                            metrics.getScaleSource()
                    )
            ) {

                continue;
            }


            if (
                    latest == null
                            ||
                    metrics
                            .getMeasurementDate()
                            .isAfter(
                                    latest.getMeasurementDate()
                            )
            ) {

                latest =
                        metrics;
            }
        }


        return latest;
    }


    // =========================================================
    // WRITE SCALE MEASUREMENT
    // =========================================================

    private void writeScaleMeasurement(
            BodyMetrics metrics)
            throws IOException {

        boolean starfit =
                "Starfit".equalsIgnoreCase(
                        metrics.getScaleSource()
                );


        writeSubHeader(
                metrics.getScaleSource()
        );


        writeLabelValue(
                "Measurement Date",
                metrics
                        .getMeasurementDate()
                        .format(
                                DATE_FORMAT
                        )
        );


        writeLabelValue(
                "Weight",
                formatNumber(
                        metrics.getWeight()
                )
                        +
                " lbs"
        );


        writeLabelValue(
                "BMI",
                formatNumber(
                        metrics.getBmi()
                )
        );


        writeLabelValue(
                "Body Fat",
                formatNumber(
                        metrics.getBodyFatPercent()
                )
                        +
                "%"
        );


        if (
                starfit
        ) {

            writeLabelValue(
                    "Muscle Rate",
                    formatNumber(
                            metrics.getMuscleRatePercent()
                    )
                            +
                    "%"
            );
        }


        writeLabelValue(
                starfit
                        ?
                "Lean Body Mass"
                        :
                "Fat-Free Body Weight",

                formatNumber(
                        metrics.getLeanBodyMass()
                )
                        +
                " lbs"
        );


        writeLabelValue(
                "Subcutaneous Fat",
                formatNumber(
                        metrics.getSubcutaneousFatPercent()
                )
                        +
                "%"
        );


        writeLabelValue(
                "Visceral Fat",
                formatNumber(
                        metrics.getVisceralFat()
                )
        );


        writeLabelValue(
                "Body Water",
                formatNumber(
                        metrics.getBodyWaterPercent()
                )
                        +
                "%"
        );


        writeLabelValue(
                "Skeletal Muscle",
                formatNumber(
                        metrics.getSkeletalMuscleRatePercent()
                )
                        +
                "%"
        );


        writeLabelValue(
                "Muscle Mass",
                formatNumber(
                        metrics.getMuscleMass()
                )
                        +
                " lbs"
        );


        writeLabelValue(
                "Bone Mass",
                formatNumber(
                        metrics.getBoneMass()
                )
                        +
                " lbs"
        );


        writeLabelValue(
                "Protein",
                formatNumber(
                        metrics.getProteinPercent()
                )
                        +
                "%"
        );


        writeLabelValue(
                starfit
                        ?
                "Basal Metabolism"
                        :
                "BMR",

                metrics.getBasalMetabolism()
                        +
                " kcal"
        );


        writeLabelValue(
                starfit
                        ?
                "Body Age"
                        :
                "Metabolic Age",

                String.valueOf(
                        metrics.getBodyAge()
                )
        );


        if (
                starfit
        ) {

            writeLabelValue(
                    "Body Fat Mass",
                    formatNumber(
                            metrics.getBodyFatMass()
                    )
                            +
                    " lbs"
            );


            writeLabelValue(
                    "Water Content",
                    formatNumber(
                            metrics.getWaterContent()
                    )
                            +
                    " lbs"
            );


            writeLabelValue(
                    "Protein Mass",
                    formatNumber(
                            metrics.getProteinMass()
                    )
                            +
                    " lbs"
            );


            writeLabelValue(
                    "Standard Weight",
                    formatNumber(
                            metrics.getStandardWeight()
                    )
                            +
                    " lbs"
            );


            writeLabelValue(
                    "Obesity Level",
                    safeText(
                            metrics.getObesityLevel()
                    )
            );


            writeLabelValue(
                    "Body Type",
                    safeText(
                            metrics.getBodyType()
                    )
            );
        }


        currentY -=
                12;
    }


    // =========================================================
    // MEASUREMENT HISTORY
    // =========================================================

    private void writeMeasurementHistory(
            List<BodyMetrics> records)
            throws IOException {

        createNewPage();


        writeSectionHeader(
                "MEASUREMENT HISTORY"
        );


        for (
                BodyMetrics metrics :
                        records
        ) {

            ensureSpace(
                    100
            );


            writeText(
                    metrics
                            .getMeasurementDate()
                            .format(
                                    DATE_FORMAT
                            )
                            +
                    " - "
                            +
                    metrics.getScaleSource(),
                    HEADER_FONT,
                    11
            );


            writeLine(
                    "Weight: "
                            +
                    formatNumber(
                            metrics.getWeight()
                    )
                            +
                    " lbs"
                            +
                    "     BMI: "
                            +
                    formatNumber(
                            metrics.getBmi()
                    )
                            +
                    "     Body Fat: "
                            +
                    formatNumber(
                            metrics.getBodyFatPercent()
                    )
                            +
                    "%"
            );


            writeLine(
                    "Lean Body Mass: "
                            +
                    formatNumber(
                            metrics.getLeanBodyMass()
                    )
                            +
                    " lbs"
                            +
                    "     Muscle Mass: "
                            +
                    formatNumber(
                            metrics.getMuscleMass()
                    )
                            +
                    " lbs"
            );


            writeLine(
                    "Body Water: "
                            +
                    formatNumber(
                            metrics.getBodyWaterPercent()
                    )
                            +
                    "%"
                            +
                    "     Visceral Fat: "
                            +
                    formatNumber(
                            metrics.getVisceralFat()
                    )
                            +
                    "     Age: "
                            +
                    metrics.getBodyAge()
            );


            if (
                    "Starfit".equalsIgnoreCase(
                            metrics.getScaleSource()
                    )
            ) {

                writeLine(
                        "Muscle Rate: "
                                +
                        formatNumber(
                                metrics.getMuscleRatePercent()
                        )
                                +
                        "%"
                                +
                        "     Body Fat Mass: "
                                +
                        formatNumber(
                                metrics.getBodyFatMass()
                        )
                                +
                        " lbs"
                );
            }


            currentY -=
                    8;
        }
    }


    // =========================================================
    // PROGRESS CHARTS
    // =========================================================

    private void writeProgressCharts(
            List<BodyMetrics> records,
            String viewMode)
            throws IOException {

        List<MetricDefinition> metrics =
                getMetricDefinitions();


        for (
                MetricDefinition metric :
                        metrics
        ) {

            List<MetricSeries> series =
                    buildSeriesForMetric(
                            records,
                            metric,
                            viewMode
                    );


            drawChartPage(
                    metric,
                    series,
                    viewMode
            );
        }
    }


    // =========================================================
    // BUILD SCALE SERIES
    // =========================================================

    private List<MetricSeries> buildSeriesForMetric(
            List<BodyMetrics> records,
            MetricDefinition metric,
            String viewMode) {

        List<MetricSeries> series =
                new ArrayList<>();


        // =====================================================
        // STARFIT
        // =====================================================

        List<BodyMetrics> starfitRecords =
                filterByScale(
                        records,
                        "Starfit"
                );


        List<MetricPoint> starfitPoints =
                buildChartPoints(
                        starfitRecords,
                        metric,
                        viewMode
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


        // =====================================================
        // FITINDEX
        // =====================================================

        if (
                !metric.starfitOnly
        ) {

            List<BodyMetrics> fitindexRecords =
                    filterByScale(
                            records,
                            "FITINDEX"
                    );


            List<MetricPoint> fitindexPoints =
                    buildChartPoints(
                            fitindexRecords,
                            metric,
                            viewMode
                    );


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
        }


        return series;
    }


    // =========================================================
    // FILTER BY SCALE
    // =========================================================

    private List<BodyMetrics> filterByScale(
            List<BodyMetrics> records,
            String scale) {

        List<BodyMetrics> filtered =
                new ArrayList<>();


        for (
                BodyMetrics metrics :
                        records
        ) {

            if (
                    scale.equalsIgnoreCase(
                            metrics.getScaleSource()
                    )
            ) {

                filtered.add(
                        metrics
                );
            }
        }


        return filtered;
    }


    // =========================================================
    // METRIC DEFINITIONS
    // =========================================================

    private List<MetricDefinition> getMetricDefinitions() {

        List<MetricDefinition> metrics =
                new ArrayList<>();


        // =====================================================
        // SHARED METRICS
        // =====================================================

        metrics.add(
                new MetricDefinition(
                        "Weight",
                        "lbs",
                        false,
                        BodyMetrics::getWeight
                )
        );


        metrics.add(
                new MetricDefinition(
                        "BMI",
                        "",
                        false,
                        BodyMetrics::getBmi
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Body Fat",
                        "%",
                        false,
                        BodyMetrics::getBodyFatPercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Lean Body Mass",
                        "lbs",
                        false,
                        BodyMetrics::getLeanBodyMass
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Subcutaneous Fat",
                        "%",
                        false,
                        BodyMetrics::getSubcutaneousFatPercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Visceral Fat",
                        "",
                        false,
                        BodyMetrics::getVisceralFat
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Body Water",
                        "%",
                        false,
                        BodyMetrics::getBodyWaterPercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Skeletal Muscle",
                        "%",
                        false,
                        BodyMetrics::getSkeletalMuscleRatePercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Muscle Mass",
                        "lbs",
                        false,
                        BodyMetrics::getMuscleMass
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Bone Mass",
                        "lbs",
                        false,
                        BodyMetrics::getBoneMass
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Protein",
                        "%",
                        false,
                        BodyMetrics::getProteinPercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Basal Metabolism / BMR",
                        "kcal",
                        false,
                        m -> m.getBasalMetabolism()
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Body / Metabolic Age",
                        "years",
                        false,
                        m -> m.getBodyAge()
                )
        );


        // =====================================================
        // STARFIT-ONLY METRICS
        // =====================================================

        metrics.add(
                new MetricDefinition(
                        "Muscle Rate",
                        "%",
                        true,
                        BodyMetrics::getMuscleRatePercent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Body Fat Mass",
                        "lbs",
                        true,
                        BodyMetrics::getBodyFatMass
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Water Content",
                        "lbs",
                        true,
                        BodyMetrics::getWaterContent
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Protein Mass",
                        "lbs",
                        true,
                        BodyMetrics::getProteinMass
                )
        );


        metrics.add(
                new MetricDefinition(
                        "Standard Weight",
                        "lbs",
                        true,
                        BodyMetrics::getStandardWeight
                )
        );


        return metrics;
    }


    // =========================================================
    // BUILD CHART POINTS
    // =========================================================

    private List<MetricPoint> buildChartPoints(
            List<BodyMetrics> records,
            MetricDefinition metric,
            String viewMode) {

        if (
                "Monthly".equalsIgnoreCase(
                        viewMode
                )
        ) {

            return buildMonthlyPoints(
                    records,
                    metric
            );
        }


        if (
                "Yearly".equalsIgnoreCase(
                        viewMode
                )
        ) {

            return buildYearlyPoints(
                    records,
                    metric
            );
        }


        // Weekly is the default

        return buildWeeklyPoints(
                records,
                metric
        );
    }


    // =========================================================
    // WEEKLY POINTS
    // =========================================================

    private List<MetricPoint> buildWeeklyPoints(
            List<BodyMetrics> records,
            MetricDefinition metric) {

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
                            metric
                                    .valueProvider
                                    .get(
                                            record
                                    )
                    );
        }


        return averageGroupedPoints(
                grouped
        );
    }


    // =========================================================
    // MONTHLY POINTS
    // =========================================================

    private List<MetricPoint> buildMonthlyPoints(
            List<BodyMetrics> records,
            MetricDefinition metric) {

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
                            metric
                                    .valueProvider
                                    .get(
                                            record
                                    )
                    );
        }


        return averageGroupedPoints(
                grouped
        );
    }


    // =========================================================
    // YEARLY POINTS
    // =========================================================

    private List<MetricPoint> buildYearlyPoints(
            List<BodyMetrics> records,
            MetricDefinition metric) {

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
                            metric
                                    .valueProvider
                                    .get(
                                            record
                                    )
                    );
        }


        return averageGroupedPoints(
                grouped
        );
    }


    // =========================================================
    // AVERAGE GROUPS
    // =========================================================

    private List<MetricPoint> averageGroupedPoints(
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
    // DRAW CHART PAGE
    // =========================================================

    private void drawChartPage(
            MetricDefinition metric,
            List<MetricSeries> series,
            String viewMode)
            throws IOException {

        createNewPage();


        writeCenteredText(
                metric.name
                        +
                " Progress",
                HEADER_FONT,
                16
        );


        writeCenteredText(
                viewMode
                        +
                " View",
                NORMAL_FONT,
                11
        );


        if (
                metric.starfitOnly
        ) {

            writeCenteredText(
                    "Scale: Starfit",
                    NORMAL_FONT,
                    10
            );

        } else {

            writeCenteredText(
                    "Scale Comparison: Starfit / FITINDEX",
                    NORMAL_FONT,
                    10
            );
        }


        if (
                series.isEmpty()
        ) {

            writeCenteredText(
                    "No data available.",
                    NORMAL_FONT,
                    11
            );


            return;
        }


        // =====================================================
        // X LABELS
        // =====================================================

        List<String> allLabels =
                collectAllLabels(
                        series
                );


        // =====================================================
        // GRAPH AREA
        // =====================================================

        float graphLeft =
                85;

        float graphRight =
                page
                        .getMediaBox()
                        .getWidth()
                        -
                55;

        float graphBottom =
                120;

        float graphTop =
                625;


        float graphWidth =
                graphRight
                        -
                graphLeft;

        float graphHeight =
                graphTop
                        -
                graphBottom;


        // =====================================================
        // MIN/MAX
        // =====================================================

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


        // =====================================================
        // AXES
        // =====================================================

        setBlack();


        contentStream.moveTo(
                graphLeft,
                graphBottom
        );


        contentStream.lineTo(
                graphLeft,
                graphTop
        );


        contentStream.stroke();


        contentStream.moveTo(
                graphLeft,
                graphBottom
        );


        contentStream.lineTo(
                graphRight,
                graphBottom
        );


        contentStream.stroke();


        // =====================================================
        // GRID
        // =====================================================

        int ySteps =
                5;


        for (
                int i = 0;
                i <= ySteps;
                i++
        ) {

            double ratio =
                    (double) i
                            /
                    ySteps;


            float y =
                    graphBottom
                            +
                    (float)
                            (
                                    graphHeight
                                            *
                                    ratio
                            );


            double value =
                    min
                            +
                    (
                            max
                                    -
                            min
                    )
                            *
                    ratio;


            // PDFBox RGB values must be 0.0 - 1.0

            contentStream.setStrokingColor(
                    210f / 255f,
                    210f / 255f,
                    210f / 255f
            );


            contentStream.moveTo(
                    graphLeft,
                    y
            );


            contentStream.lineTo(
                    graphRight,
                    y
            );


            contentStream.stroke();


            setBlack();


            drawTextAt(
                    formatNumber(
                            value
                    ),
                    NORMAL_FONT,
                    8,
                    30,
                    y - 3
            );
        }


        // =====================================================
        // METRIC NAME
        // =====================================================

        drawTextAt(
                metric.name
                        +
                (
                        metric.unit.isEmpty()
                                ?
                        ""
                                :
                        " (" + metric.unit + ")"
                ),

                HEADER_FONT,
                9,
                graphLeft,
                graphTop + 18
        );


        // =====================================================
        // LEGEND
        // =====================================================

        float legendX =
                graphLeft;


        float legendY =
                graphTop + 40;


        for (
                int i = 0;
                i < series.size();
                i++
        ) {

            MetricSeries metricSeries =
                    series.get(
                            i
                    );


            setSeriesColor(
                    i
            );


            contentStream.moveTo(
                    legendX,
                    legendY
            );


            contentStream.lineTo(
                    legendX + 18,
                    legendY
            );


            contentStream.stroke();


            setBlack();


            drawTextAt(
                    metricSeries.name,
                    NORMAL_FONT,
                    9,
                    legendX + 23,
                    legendY - 3
            );


            legendX +=
                    115;
        }


        // =====================================================
        // SERIES
        // =====================================================

        for (
                int seriesIndex = 0;
                seriesIndex < series.size();
                seriesIndex++
        ) {

            drawSeries(
                    series.get(
                            seriesIndex
                    ),
                    seriesIndex,
                    allLabels,
                    min,
                    max,
                    graphLeft,
                    graphBottom,
                    graphWidth,
                    graphHeight
            );
        }


        // =====================================================
        // X AXIS LABELS
        // =====================================================

        setBlack();


        for (
                int i = 0;
                i < allLabels.size();
                i++
        ) {

            if (
                    !shouldDrawXAxisLabel(
                            i,
                            allLabels.size()
                    )
            ) {

                continue;
            }


            float x =
                    getXPosition(
                            i,
                            allLabels.size(),
                            graphLeft,
                            graphWidth
                    );


            drawTextAt(
                    allLabels.get(
                            i
                    ),
                    NORMAL_FONT,
                    7,
                    x - 14,
                    graphBottom - 18
            );
        }


        setBlack();
    }


    // =========================================================
    // DRAW SERIES
    // =========================================================

    private void drawSeries(
            MetricSeries metricSeries,
            int seriesIndex,
            List<String> allLabels,
            double min,
            double max,
            float graphLeft,
            float graphBottom,
            float graphWidth,
            float graphHeight)
            throws IOException {

        setSeriesColor(
                seriesIndex
        );


        float previousX =
                -1;


        float previousY =
                -1;


        for (
                MetricPoint point :
                        metricSeries.points
        ) {

            int labelIndex =
                    allLabels.indexOf(
                            point.label
                    );


            if (
                    labelIndex < 0
            ) {

                continue;
            }


            float x =
                    getXPosition(
                            labelIndex,
                            allLabels.size(),
                            graphLeft,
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


            float y =
                    graphBottom
                            +
                    (float)
                            (
                                    graphHeight
                                            *
                                    yRatio
                            );


            if (
                    previousX >= 0
            ) {

                contentStream.moveTo(
                        previousX,
                        previousY
                );


                contentStream.lineTo(
                        x,
                        y
                );


                contentStream.stroke();
            }


            // =================================================
            // POINT
            // =================================================

            contentStream.addRect(
                    x - 2,
                    y - 2,
                    4,
                    4
            );


            contentStream.fill();


            // =================================================
            // VALUE
            // =================================================

            drawTextAt(
                    formatNumber(
                            point.value
                    ),
                    NORMAL_FONT,
                    7,
                    x - 8,
                    y + 8
            );


            previousX =
                    x;


            previousY =
                    y;
        }
    }


    // =========================================================
    // SERIES COLORS
    // =========================================================

    private void setSeriesColor(
            int seriesIndex)
            throws IOException {

        if (
                seriesIndex == 0
        ) {

            // Starfit

            contentStream.setStrokingColor(
                    30f / 255f,
                    90f / 255f,
                    180f / 255f
            );


            contentStream.setNonStrokingColor(
                    30f / 255f,
                    90f / 255f,
                    180f / 255f
            );


        } else {

            // FITINDEX

            contentStream.setStrokingColor(
                    190f / 255f,
                    60f / 255f,
                    80f / 255f
            );


            contentStream.setNonStrokingColor(
                    190f / 255f,
                    60f / 255f,
                    80f / 255f
            );
        }
    }


    // =========================================================
    // SET BLACK
    // =========================================================

    private void setBlack()
            throws IOException {

        contentStream.setStrokingColor(
                0f,
                0f,
                0f
        );


        contentStream.setNonStrokingColor(
                0f,
                0f,
                0f
        );
    }


    // =========================================================
    // COLLECT X LABELS
    // =========================================================

    private List<String> collectAllLabels(
            List<MetricSeries> series) {

        Set<String> labels =
                new LinkedHashSet<>();


        for (
                MetricSeries metricSeries :
                        series
        ) {

            for (
                    MetricPoint point :
                            metricSeries.points
            ) {

                labels.add(
                        point.label
                );
            }
        }


        return new ArrayList<>(
                labels
        );
    }


    // =========================================================
    // X POSITION
    // =========================================================

    private float getXPosition(
            int index,
            int count,
            float graphLeft,
            float graphWidth) {

        if (
                count <= 1
        ) {

            return graphLeft
                    +
                    graphWidth
                            /
                    2;
        }


        double ratio =
                (double) index
                        /
                (
                        count
                                -
                        1
                );


        return graphLeft
                +
                (float)
                        (
                                graphWidth
                                        *
                                ratio
                        );
    }


    // =========================================================
    // X LABEL THINNING
    // =========================================================

    private boolean shouldDrawXAxisLabel(
            int index,
            int count) {

        if (
                count <= 8
        ) {

            return true;
        }


        int interval =
                (int)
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


    // =========================================================
    // SECTION HEADER
    // =========================================================

    private void writeSectionHeader(
            String title)
            throws IOException {

        ensureSpace(
                45
        );


        drawHorizontalLine();


        currentY -=
                16;


        writeText(
                title,
                HEADER_FONT,
                13
        );


        currentY -=
                3;


        drawHorizontalLine();


        currentY -=
                14;
    }


    // =========================================================
    // SUBHEADER
    // =========================================================

    private void writeSubHeader(
            String title)
            throws IOException {

        ensureSpace(
                30
        );


        writeText(
                title,
                HEADER_FONT,
                11
        );


        currentY -=
                3;
    }


    // =========================================================
    // LABEL VALUE
    // =========================================================

    private void writeLabelValue(
            String label,
            String value)
            throws IOException {

        writeLine(
                label
                        +
                ": "
                        +
                safeText(
                        value
                )
        );
    }


    // =========================================================
    // WRITE LINE
    // =========================================================

    private void writeLine(
            String text)
            throws IOException {

        ensureSpace(
                LINE_HEIGHT
        );


        writeText(
                text,
                NORMAL_FONT,
                10
        );
    }


    // =========================================================
    // WRITE TEXT
    // =========================================================

    private void writeText(
            String text,
            PDType1Font font,
            float size)
            throws IOException {

        ensureSpace(
                LINE_HEIGHT
        );


        setBlack();


        drawTextAt(
                cleanPdfText(
                        text
                ),
                font,
                size,
                LEFT_MARGIN,
                currentY
        );


        currentY -=
                LINE_HEIGHT;
    }


    // =========================================================
    // CENTER TEXT
    // =========================================================

    private void writeCenteredText(
            String text,
            PDType1Font font,
            float size)
            throws IOException {

        ensureSpace(
                LINE_HEIGHT
        );


        String clean =
                cleanPdfText(
                        text
                );


        float width =
                font
                        .getStringWidth(
                                clean
                        )
                        /
                1000
                        *
                size;


        float pageWidth =
                page
                        .getMediaBox()
                        .getWidth();


        setBlack();


        drawTextAt(
                clean,
                font,
                size,
                (
                        pageWidth
                                -
                        width
                )
                        /
                2,
                currentY
        );


        currentY -=
                LINE_HEIGHT;
    }


    // =========================================================
    // DRAW TEXT AT POSITION
    // =========================================================

    private void drawTextAt(
            String text,
            PDType1Font font,
            float size,
            float x,
            float y)
            throws IOException {

        contentStream.beginText();


        contentStream.setFont(
                font,
                size
        );


        contentStream.newLineAtOffset(
                x,
                y
        );


        contentStream.showText(
                cleanPdfText(
                        text
                )
        );


        contentStream.endText();
    }


    // =========================================================
    // HORIZONTAL LINE
    // =========================================================

    private void drawHorizontalLine()
            throws IOException {

        float pageWidth =
                page
                        .getMediaBox()
                        .getWidth();


        setBlack();


        contentStream.moveTo(
                LEFT_MARGIN,
                currentY
        );


        contentStream.lineTo(
                pageWidth
                        -
                RIGHT_MARGIN,
                currentY
        );


        contentStream.stroke();
    }


    // =========================================================
    // PAGE SPACE
    // =========================================================

    private void ensureSpace(
            float requiredSpace)
            throws IOException {

        if (
                currentY
                        -
                requiredSpace
                        <
                BOTTOM_MARGIN
        ) {

            createNewPage();
        }
    }


    // =========================================================
    // FORMAT NUMBER
    // =========================================================

    private String formatNumber(
            double value) {

        if (
                value
                        ==
                Math.rint(
                        value
                )
        ) {

            return String.format(
                    Locale.US,
                    "%.0f",
                    value
            );
        }


        return String.format(
                Locale.US,
                "%.1f",
                value
        );
    }


    // =========================================================
    // SAFE TEXT
    // =========================================================

    private String safeText(
            String text) {

        if (
                text == null
                        ||
                text.trim().isEmpty()
        ) {

            return "--";
        }


        return text;
    }


    // =========================================================
    // CLEAN PDF TEXT
    // =========================================================

    private String cleanPdfText(
            String text) {

        if (
                text == null
        ) {

            return "";
        }


        return text
                .replace(
                        "\u2013",
                        "-"
                )
                .replace(
                        "\u2014",
                        "-"
                )
                .replace(
                        "\u2018",
                        "'"
                )
                .replace(
                        "\u2019",
                        "'"
                )
                .replace(
                        "\u201c",
                        "\""
                )
                .replace(
                        "\u201d",
                        "\""
                );
    }


    // =========================================================
    // VALUE PROVIDER
    // =========================================================

    @FunctionalInterface
    private interface MetricValueProvider {

        double get(
                BodyMetrics metrics
        );
    }


    // =========================================================
    // METRIC DEFINITION
    // =========================================================

    private static class MetricDefinition {

        private final String name;

        private final String unit;

        private final boolean starfitOnly;

        private final MetricValueProvider valueProvider;


        private MetricDefinition(
                String name,
                String unit,
                boolean starfitOnly,
                MetricValueProvider valueProvider) {

            this.name =
                    name;


            this.unit =
                    unit;


            this.starfitOnly =
                    starfitOnly;


            this.valueProvider =
                    valueProvider;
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
}
