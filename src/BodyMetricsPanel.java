import javax.swing.*;

import java.awt.*;
import java.io.File;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;


public class BodyMetricsPanel extends JPanel {

    // =========================================================
    // DATE FORMAT
    // =========================================================

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "MM-dd-yyyy"
            );


    // =========================================================
    // DATABASE
    // =========================================================

    private final BodyMetricsDAO bodyMetricsDAO;


    // =========================================================
    // SELECTED RECORD
    // =========================================================

    private BodyMetrics selectedBodyMetrics;


    // =========================================================
    // SCALE
    // =========================================================

    private JComboBox<String> scaleSourceBox;


    // =========================================================
    // INPUT FIELDS
    // =========================================================

    private JTextField dateField;

    private JTextField weightField;
    private JTextField bmiField;

    private JTextField bodyFatPercentField;
    private JTextField muscleRatePercentField;

    private JTextField leanBodyMassField;

    private JTextField subcutaneousFatPercentField;
    private JTextField visceralFatField;

    private JTextField bodyWaterPercentField;
    private JTextField skeletalMuscleRatePercentField;

    private JTextField muscleMassField;
    private JTextField boneMassField;

    private JTextField proteinPercentField;

    private JTextField basalMetabolismField;
    private JTextField bodyAgeField;

    private JTextField bodyFatMassField;
    private JTextField waterContentField;
    private JTextField proteinMassField;

    private JTextField standardWeightField;

    private JTextField obesityLevelField;
    private JTextField bodyTypeField;


    // =========================================================
    // SCALE-SPECIFIC LABELS
    // =========================================================

    private JLabel muscleRateLabel;
    private JLabel muscleRateUnitLabel;

    private JLabel leanBodyMassLabel;

    private JLabel basalMetabolismLabel;
    private JLabel bodyAgeLabel;

    private JLabel bodyFatMassLabel;
    private JLabel bodyFatMassUnitLabel;

    private JLabel waterContentLabel;
    private JLabel waterContentUnitLabel;

    private JLabel proteinMassLabel;
    private JLabel proteinMassUnitLabel;

    private JLabel standardWeightLabel;
    private JLabel standardWeightUnitLabel;

    private JLabel obesityLevelLabel;

    private JLabel bodyTypeLabel;


    // =========================================================
    // HISTORY
    // =========================================================

    private JTextField historyDateField;

    private JComboBox<String> historyScaleBox;

    private JPanel historyRecordsPanel;


    // =========================================================
    // PROGRESS
    // =========================================================

    private BodyMetricsProgressPanel progressPanel;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public BodyMetricsPanel(
            BodyMetricsDAO bodyMetricsDAO) {

        this.bodyMetricsDAO =
                bodyMetricsDAO;


        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );


        add(
                createInputPanel(),
                BorderLayout.NORTH
        );


        add(
                createHistoryAndProgressPanel(),
                BorderLayout.CENTER
        );


        add(
                createExportPanel(),
                BorderLayout.SOUTH
        );


        refreshAllBodyMetrics();

        updateScaleMode();
    }


    // =========================================================
    // INPUT PANEL
    // =========================================================

    private JPanel createInputPanel() {

        JPanel outerPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        outerPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Body Metrics Entry"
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
        // SCALE
        // =====================================================

        scaleSourceBox =
                new JComboBox<>(
                        new String[] {

                                "Starfit",
                                "FITINDEX"
                        }
                );


        JLabel scaleLabel =
                new JLabel(
                        "Scale:"
                );


        scaleLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;


        form.add(
                scaleLabel,
                gbc
        );


        gbc.gridx = 1;
        gbc.weightx = 1;


        form.add(
                scaleSourceBox,
                gbc
        );


        // =====================================================
        // CREATE FIELDS
        // =====================================================

        dateField =
                new JTextField(
                        LocalDate.now()
                                .format(
                                        DATE_FORMAT
                                ),
                        12
                );


        weightField =
                new JTextField(10);

        bmiField =
                new JTextField(10);

        bodyFatPercentField =
                new JTextField(10);

        muscleRatePercentField =
                new JTextField(10);

        leanBodyMassField =
                new JTextField(10);

        subcutaneousFatPercentField =
                new JTextField(10);

        visceralFatField =
                new JTextField(10);

        bodyWaterPercentField =
                new JTextField(10);

        skeletalMuscleRatePercentField =
                new JTextField(10);

        muscleMassField =
                new JTextField(10);

        boneMassField =
                new JTextField(10);

        proteinPercentField =
                new JTextField(10);

        basalMetabolismField =
                new JTextField(10);

        bodyAgeField =
                new JTextField(10);

        bodyFatMassField =
                new JTextField(10);

        waterContentField =
                new JTextField(10);

        proteinMassField =
                new JTextField(10);

        standardWeightField =
                new JTextField(10);

        obesityLevelField =
                new JTextField(10);

        bodyTypeField =
                new JTextField(10);


        // =====================================================
        // LEFT SIDE
        // =====================================================

        int row = 1;


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Measurement Date:",
                dateField,
                ""
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Weight:",
                weightField,
                "lbs"
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "BMI:",
                bmiField,
                ""
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Body Fat:",
                bodyFatPercentField,
                "%"
        );


        muscleRateLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        0,
                        "Muscle Rate:",
                        muscleRatePercentField,
                        "%"
                );


        muscleRateUnitLabel =
                getUnitLabel(
                        muscleRatePercentField
                );


        leanBodyMassLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        0,
                        "Lean Body Mass:",
                        leanBodyMassField,
                        "lbs"
                );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Subcutaneous Fat:",
                subcutaneousFatPercentField,
                "%"
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Visceral Fat:",
                visceralFatField,
                ""
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Body Water:",
                bodyWaterPercentField,
                "%"
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Skeletal Muscle Rate:",
                skeletalMuscleRatePercentField,
                "%"
        );


        addFormField(
                form,
                gbc,
                row++,
                0,
                "Muscle Mass:",
                muscleMassField,
                "lbs"
        );


        // =====================================================
        // RIGHT SIDE
        // =====================================================

        row = 1;


        addFormField(
                form,
                gbc,
                row++,
                3,
                "Bone Mass:",
                boneMassField,
                "lbs"
        );


        addFormField(
                form,
                gbc,
                row++,
                3,
                "Protein:",
                proteinPercentField,
                "%"
        );


        basalMetabolismLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Basal Metabolism:",
                        basalMetabolismField,
                        "kcal"
                );


        bodyAgeLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Body Age:",
                        bodyAgeField,
                        ""
                );


        bodyFatMassLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Body Fat Mass:",
                        bodyFatMassField,
                        "lbs"
                );


        bodyFatMassUnitLabel =
                getUnitLabel(
                        bodyFatMassField
                );


        waterContentLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Water Content:",
                        waterContentField,
                        "lbs"
                );


        waterContentUnitLabel =
                getUnitLabel(
                        waterContentField
                );


        proteinMassLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Protein Mass:",
                        proteinMassField,
                        "lbs"
                );


        proteinMassUnitLabel =
                getUnitLabel(
                        proteinMassField
                );


        standardWeightLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Standard Weight:",
                        standardWeightField,
                        "lbs"
                );


        standardWeightUnitLabel =
                getUnitLabel(
                        standardWeightField
                );


        obesityLevelLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Obesity Level:",
                        obesityLevelField,
                        ""
                );


        bodyTypeLabel =
                addFormField(
                        form,
                        gbc,
                        row++,
                        3,
                        "Body Type:",
                        bodyTypeField,
                        ""
                );


        outerPanel.add(
                form,
                BorderLayout.CENTER
        );


        // =====================================================
        // BUTTONS
        // =====================================================

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                8
                        )
                );


        JButton saveButton =
                new JButton(
                        "Save Metrics"
                );


        JButton updateButton =
                new JButton(
                        "Update Selected"
                );


        JButton deleteButton =
                new JButton(
                        "Delete Selected"
                );


        JButton clearButton =
                new JButton(
                        "Clear Form"
                );


        buttons.add(saveButton);

        buttons.add(updateButton);

        buttons.add(deleteButton);

        buttons.add(clearButton);


        outerPanel.add(
                buttons,
                BorderLayout.SOUTH
        );


        // =====================================================
        // EVENTS
        // =====================================================

        scaleSourceBox.addActionListener(
                e -> updateScaleMode()
        );


        saveButton.addActionListener(
                e -> saveBodyMetrics()
        );


        updateButton.addActionListener(
                e -> updateSelectedBodyMetrics()
        );


        deleteButton.addActionListener(
                e -> deleteSelectedBodyMetrics()
        );


        clearButton.addActionListener(
                e -> clearForm()
        );


        return outerPanel;
    }


    // =========================================================
    // FORM FIELD
    // =========================================================

    private JLabel addFormField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            int startColumn,
            String labelText,
            JTextField field,
            String unit) {

        JLabel label =
                new JLabel(
                        labelText
                );


        label.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        gbc.gridx =
                startColumn;

        gbc.gridy =
                row;

        gbc.weightx =
                0;


        panel.add(
                label,
                gbc
        );


        gbc.gridx =
                startColumn + 1;

        gbc.weightx =
                1;


        panel.add(
                field,
                gbc
        );


        JLabel unitLabel =
                new JLabel(
                        unit
                );


        field.putClientProperty(
                "unitLabel",
                unitLabel
        );


        gbc.gridx =
                startColumn + 2;

        gbc.weightx =
                0;


        panel.add(
                unitLabel,
                gbc
        );


        return label;
    }


    private JLabel getUnitLabel(
            JTextField field) {

        Object value =
                field.getClientProperty(
                        "unitLabel"
                );


        if (
                value instanceof JLabel
        ) {

            return (JLabel) value;
        }


        return null;
    }


    // =========================================================
    // SCALE MODE
    // =========================================================

    private void updateScaleMode() {

        String scale =
                (String)
                        scaleSourceBox
                                .getSelectedItem();


        boolean starfit =
                "Starfit".equalsIgnoreCase(
                        scale
                );


        if (
                starfit
        ) {

            leanBodyMassLabel.setText(
                    "Lean Body Mass:"
            );


            basalMetabolismLabel.setText(
                    "Basal Metabolism:"
            );


            bodyAgeLabel.setText(
                    "Body Age:"
            );

        } else {

            leanBodyMassLabel.setText(
                    "Fat-Free Body Weight:"
            );


            basalMetabolismLabel.setText(
                    "BMR:"
            );


            bodyAgeLabel.setText(
                    "Metabolic Age:"
            );
        }


        setFieldVisibility(
                muscleRateLabel,
                muscleRatePercentField,
                muscleRateUnitLabel,
                starfit
        );


        setFieldVisibility(
                bodyFatMassLabel,
                bodyFatMassField,
                bodyFatMassUnitLabel,
                starfit
        );


        setFieldVisibility(
                waterContentLabel,
                waterContentField,
                waterContentUnitLabel,
                starfit
        );


        setFieldVisibility(
                proteinMassLabel,
                proteinMassField,
                proteinMassUnitLabel,
                starfit
        );


        setFieldVisibility(
                standardWeightLabel,
                standardWeightField,
                standardWeightUnitLabel,
                starfit
        );


        obesityLevelLabel.setVisible(
                starfit
        );


        obesityLevelField.setVisible(
                starfit
        );


        bodyTypeLabel.setVisible(
                starfit
        );


        bodyTypeField.setVisible(
                starfit
        );


        if (
                !starfit
        ) {

            muscleRatePercentField.setText("");

            bodyFatMassField.setText("");

            waterContentField.setText("");

            proteinMassField.setText("");

            standardWeightField.setText("");

            obesityLevelField.setText("");

            bodyTypeField.setText("");
        }


        revalidate();

        repaint();
    }


    private void setFieldVisibility(
            JLabel label,
            JTextField field,
            JLabel unitLabel,
            boolean visible) {

        label.setVisible(
                visible
        );


        field.setVisible(
                visible
        );


        if (
                unitLabel != null
        ) {

            unitLabel.setVisible(
                    visible
            );
        }
    }


    // =========================================================
    // HISTORY + PROGRESS
    // =========================================================

    private JPanel createHistoryAndProgressPanel() {

        JTabbedPane tabs =
                new JTabbedPane();


        tabs.addTab(
                "Body Metrics History",
                createHistoryPanel()
        );


        progressPanel =
                new BodyMetricsProgressPanel(
                        bodyMetricsDAO
                );


        tabs.addTab(
                "Body Metrics Progress",
                progressPanel
        );


        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );


        panel.add(
                tabs,
                BorderLayout.CENTER
        );


        return panel;
    }


    // =========================================================
    // HISTORY PANEL
    // =========================================================

    private JPanel createHistoryPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );


        JPanel controls =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                8
                        )
                );


        historyDateField =
                new JTextField(
                        LocalDate.now()
                                .format(
                                        DATE_FORMAT
                                ),
                        10
                );


        historyScaleBox =
                new JComboBox<>(
                        new String[] {

                                "All Scales",
                                "Starfit",
                                "FITINDEX"
                        }
                );


        JButton viewDateButton =
                new JButton(
                        "View Date"
                );


        JButton viewAllButton =
                new JButton(
                        "View All"
                );


        controls.add(
                new JLabel(
                        "Measurement Date:"
                )
        );


        controls.add(
                historyDateField
        );


        controls.add(
                new JLabel(
                        "Scale:"
                )
        );


        controls.add(
                historyScaleBox
        );


        controls.add(
                viewDateButton
        );


        controls.add(
                viewAllButton
        );


        panel.add(
                controls,
                BorderLayout.NORTH
        );


        // =====================================================
        // STACKED HISTORY CARDS
        // =====================================================

        historyRecordsPanel =
                new JPanel();


        historyRecordsPanel.setLayout(
                new BoxLayout(
                        historyRecordsPanel,
                        BoxLayout.Y_AXIS
                )
        );


        JScrollPane scrollPane =
                new JScrollPane(
                        historyRecordsPanel
                );


        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );


        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );


        scrollPane
                .getVerticalScrollBar()
                .setUnitIncrement(
                        16
                );


        panel.add(
                scrollPane,
                BorderLayout.CENTER
        );


        viewDateButton.addActionListener(
                e -> viewBodyMetricsByDate()
        );


        viewAllButton.addActionListener(
                e -> refreshAllBodyMetrics()
        );


        return panel;
    }


    // =========================================================
    // HISTORY CARD
    // =========================================================

    private JPanel createBodyMetricsRecordPanel(
            BodyMetrics metrics) {

        boolean starfit =
                "Starfit".equalsIgnoreCase(
                        metrics.getScaleSource()
                );


        JPanel card =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );


        card.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        starfit
                                ? 275
                                : 230
                )
        );


        card.setBorder(
                createRecordBorder(
                        metrics,
                        false
                )
        );


        JPanel metricsPanel =
                new JPanel(
                        new GridLayout(
                                0,
                                4,
                                18,
                                8
                        )
                );


        addMetric(
                metricsPanel,
                "Weight",
                formatNumber(
                        metrics.getWeight()
                )
                        +
                " lbs"
        );


        addMetric(
                metricsPanel,
                "BMI",
                formatNumber(
                        metrics.getBmi()
                )
        );


        addMetric(
                metricsPanel,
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

            addMetric(
                    metricsPanel,
                    "Muscle Rate",
                    formatNumber(
                            metrics.getMuscleRatePercent()
                    )
                            +
                    "%"
            );
        }


        addMetric(
                metricsPanel,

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


        addMetric(
                metricsPanel,
                "Subcutaneous Fat",
                formatNumber(
                        metrics.getSubcutaneousFatPercent()
                )
                        +
                "%"
        );


        addMetric(
                metricsPanel,
                "Visceral Fat",
                formatNumber(
                        metrics.getVisceralFat()
                )
        );


        addMetric(
                metricsPanel,
                "Body Water",
                formatNumber(
                        metrics.getBodyWaterPercent()
                )
                        +
                "%"
        );


        addMetric(
                metricsPanel,
                "Skeletal Muscle",
                formatNumber(
                        metrics.getSkeletalMuscleRatePercent()
                )
                        +
                "%"
        );


        addMetric(
                metricsPanel,
                "Muscle Mass",
                formatNumber(
                        metrics.getMuscleMass()
                )
                        +
                " lbs"
        );


        addMetric(
                metricsPanel,
                "Bone Mass",
                formatNumber(
                        metrics.getBoneMass()
                )
                        +
                " lbs"
        );


        addMetric(
                metricsPanel,
                "Protein",
                formatNumber(
                        metrics.getProteinPercent()
                )
                        +
                "%"
        );


        addMetric(
                metricsPanel,

                starfit
                        ?
                "Basal Metabolism"
                        :
                "BMR",

                metrics.getBasalMetabolism()
                        +
                " kcal"
        );


        addMetric(
                metricsPanel,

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

            addMetric(
                    metricsPanel,
                    "Body Fat Mass",
                    formatNumber(
                            metrics.getBodyFatMass()
                    )
                            +
                    " lbs"
            );


            addMetric(
                    metricsPanel,
                    "Water Content",
                    formatNumber(
                            metrics.getWaterContent()
                    )
                            +
                    " lbs"
            );


            addMetric(
                    metricsPanel,
                    "Protein Mass",
                    formatNumber(
                            metrics.getProteinMass()
                    )
                            +
                    " lbs"
            );


            addMetric(
                    metricsPanel,
                    "Standard Weight",
                    formatNumber(
                            metrics.getStandardWeight()
                    )
                            +
                    " lbs"
            );


            addMetric(
                    metricsPanel,
                    "Obesity Level",
                    safeText(
                            metrics.getObesityLevel()
                    )
            );


            addMetric(
                    metricsPanel,
                    "Body Type",
                    safeText(
                            metrics.getBodyType()
                    )
            );
        }


        card.add(
                metricsPanel,
                BorderLayout.CENTER
        );


        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                5,
                                2
                        )
                );


        JButton selectButton =
                new JButton(
                        "Select Record"
                );


        buttonPanel.add(
                selectButton
        );


        card.add(
                buttonPanel,
                BorderLayout.SOUTH
        );


        selectButton.addActionListener(

                e -> {

                    selectedBodyMetrics =
                            metrics;


                    loadBodyMetricsIntoForm(
                            metrics
                    );


                    refreshAllBodyMetrics();


                    selectedBodyMetrics =
                            metrics;


                    card.setBorder(
                            createRecordBorder(
                                    metrics,
                                    true
                            )
                    );
                }
        );


        return card;
    }


    // =========================================================
    // RECORD BORDER
    // =========================================================

    private javax.swing.border.Border createRecordBorder(
            BodyMetrics metrics,
            boolean selected) {

        String title =
                metrics
                        .getMeasurementDate()
                        .format(
                                DATE_FORMAT
                        )
                        +
                "     |     "
                        +
                metrics.getScaleSource();


        if (
                selected
        ) {

            title +=
                    "     |     SELECTED";
        }


        return BorderFactory.createCompoundBorder(

                BorderFactory.createTitledBorder(
                        selected
                                ?
                        BorderFactory.createLineBorder(
                                Color.DARK_GRAY,
                                2
                        )
                                :
                        BorderFactory.createLineBorder(
                                Color.GRAY,
                                1
                        ),

                        title
                ),

                BorderFactory.createEmptyBorder(
                        8,
                        12,
                        8,
                        12
                )
        );
    }


    // =========================================================
    // ADD METRIC
    // =========================================================

    private void addMetric(
            JPanel panel,
            String name,
            String value) {

        JLabel nameLabel =
                new JLabel(
                        name + ":"
                );


        nameLabel.setHorizontalAlignment(
                SwingConstants.RIGHT
        );


        nameLabel.setFont(
                nameLabel
                        .getFont()
                        .deriveFont(
                                Font.BOLD
                        )
        );


        JLabel valueLabel =
                new JLabel(
                        value
                );


        panel.add(
                nameLabel
        );


        panel.add(
                valueLabel
        );
    }


    // =========================================================
    // SAVE
    // =========================================================

    private void saveBodyMetrics() {

        try {

            BodyMetrics metrics =
                    readForm(
                            0
                    );


            BodyMetrics existing =
                    bodyMetricsDAO
                            .getBodyMetricsByDateAndScale(

                                    metrics.getMeasurementDate(),

                                    metrics.getScaleSource()
                            );


            if (
                    existing != null
            ) {

                JOptionPane.showMessageDialog(
                        this,

                        "A "
                                +
                        metrics.getScaleSource()
                                +
                        " record already exists for "
                                +
                        metrics
                                .getMeasurementDate()
                                .format(
                                        DATE_FORMAT
                                )
                                +
                        ".\nSelect that record and use Update Selected.",

                        "Record Already Exists",

                        JOptionPane.WARNING_MESSAGE
                );


                return;
            }


            if (
                    bodyMetricsDAO
                            .saveBodyMetrics(
                                    metrics
                            )
            ) {

                refreshAllBodyMetrics();


                progressPanel.refreshChart();


                JOptionPane.showMessageDialog(
                        this,
                        "Body Metrics saved successfully!"
                );


                clearForm();
            }


        } catch (Exception e) {

            e.printStackTrace();

            showInputError();
        }
    }


    // =========================================================
    // UPDATE
    // =========================================================

    private void updateSelectedBodyMetrics() {

        if (
                selectedBodyMetrics == null
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a Body Metrics record first."
            );


            return;
        }


        try {

            BodyMetrics updated =
                    readForm(
                            selectedBodyMetrics
                                    .getMetricId()
                    );


            if (
                    bodyMetricsDAO
                            .updateBodyMetrics(
                                    updated
                            )
            ) {

                selectedBodyMetrics =
                        null;


                refreshAllBodyMetrics();


                progressPanel.refreshChart();


                JOptionPane.showMessageDialog(
                        this,
                        "Body Metrics updated successfully!"
                );


                clearForm();
            }


        } catch (Exception e) {

            e.printStackTrace();

            showInputError();
        }
    }


    // =========================================================
    // DELETE
    // =========================================================

    private void deleteSelectedBodyMetrics() {

        if (
                selectedBodyMetrics == null
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a Body Metrics record first."
            );


            return;
        }


        int choice =
                JOptionPane.showConfirmDialog(
                        this,

                        "Delete "
                                +
                        selectedBodyMetrics
                                .getScaleSource()
                                +
                        " Body Metrics for "
                                +
                        selectedBodyMetrics
                                .getMeasurementDate()
                                .format(
                                        DATE_FORMAT
                                )
                                +
                        "?",

                        "Delete Body Metrics",

                        JOptionPane.YES_NO_OPTION,

                        JOptionPane.WARNING_MESSAGE
                );


        if (
                choice
                        !=
                JOptionPane.YES_OPTION
        ) {

            return;
        }


        if (
                bodyMetricsDAO
                        .deleteBodyMetrics(
                                selectedBodyMetrics
                                        .getMetricId()
                        )
        ) {

            selectedBodyMetrics =
                    null;


            refreshAllBodyMetrics();


            progressPanel.refreshChart();


            clearForm();


            JOptionPane.showMessageDialog(
                    this,
                    "Body Metrics deleted successfully!"
            );
        }
    }


    // =========================================================
    // READ FORM
    // =========================================================

    private BodyMetrics readForm(
            int metricId) {

        LocalDate date =
                LocalDate.parse(
                        dateField
                                .getText()
                                .trim(),
                        DATE_FORMAT
                );


        String scaleSource =
                (String)
                        scaleSourceBox
                                .getSelectedItem();


        boolean starfit =
                "Starfit".equalsIgnoreCase(
                        scaleSource
                );


        double weight =
                parseRequiredDouble(
                        weightField
                );


        double bmi =
                parseRequiredDouble(
                        bmiField
                );


        double bodyFat =
                parseRequiredDouble(
                        bodyFatPercentField
                );


        double leanBodyMass =
                parseRequiredDouble(
                        leanBodyMassField
                );


        double subcutaneousFat =
                parseRequiredDouble(
                        subcutaneousFatPercentField
                );


        double visceralFat =
                parseRequiredDouble(
                        visceralFatField
                );


        double bodyWater =
                parseRequiredDouble(
                        bodyWaterPercentField
                );


        double skeletalMuscle =
                parseRequiredDouble(
                        skeletalMuscleRatePercentField
                );


        double muscleMass =
                parseRequiredDouble(
                        muscleMassField
                );


        double boneMass =
                parseRequiredDouble(
                        boneMassField
                );


        double protein =
                parseRequiredDouble(
                        proteinPercentField
                );


        int basalMetabolism =
                parseRequiredInteger(
                        basalMetabolismField
                );


        int bodyAge =
                parseRequiredInteger(
                        bodyAgeField
                );


        double muscleRate =
                starfit
                        ?
                parseOptionalDouble(
                        muscleRatePercentField
                )
                        :
                0.0;


        double bodyFatMass =
                starfit
                        ?
                parseOptionalDouble(
                        bodyFatMassField
                )
                        :
                0.0;


        double waterContent =
                starfit
                        ?
                parseOptionalDouble(
                        waterContentField
                )
                        :
                0.0;


        double proteinMass =
                starfit
                        ?
                parseOptionalDouble(
                        proteinMassField
                )
                        :
                0.0;


        double standardWeight =
                starfit
                        ?
                parseOptionalDouble(
                        standardWeightField
                )
                        :
                0.0;


        String obesityLevel =
                starfit
                        ?
                obesityLevelField
                        .getText()
                        .trim()
                        :
                "";


        String bodyType =
                starfit
                        ?
                bodyTypeField
                        .getText()
                        .trim()
                        :
                "";


        if (
                metricId == 0
        ) {

            return new BodyMetrics(

                    date,
                    scaleSource,

                    weight,
                    bmi,

                    bodyFat,
                    muscleRate,

                    leanBodyMass,

                    subcutaneousFat,
                    visceralFat,

                    bodyWater,
                    skeletalMuscle,

                    muscleMass,
                    boneMass,

                    protein,

                    basalMetabolism,
                    bodyAge,

                    bodyFatMass,
                    waterContent,
                    proteinMass,

                    standardWeight,

                    obesityLevel,
                    bodyType
            );
        }


        return new BodyMetrics(

                metricId,

                date,
                scaleSource,

                weight,
                bmi,

                bodyFat,
                muscleRate,

                leanBodyMass,

                subcutaneousFat,
                visceralFat,

                bodyWater,
                skeletalMuscle,

                muscleMass,
                boneMass,

                protein,

                basalMetabolism,
                bodyAge,

                bodyFatMass,
                waterContent,
                proteinMass,

                standardWeight,

                obesityLevel,
                bodyType
        );
    }


    // =========================================================
    // LOAD RECORD
    // =========================================================

    private void loadBodyMetricsIntoForm(
            BodyMetrics metrics) {

        boolean starfit =
                "Starfit".equalsIgnoreCase(
                        metrics.getScaleSource()
                );


        scaleSourceBox.setSelectedItem(
                metrics.getScaleSource()
        );


        dateField.setText(
                metrics
                        .getMeasurementDate()
                        .format(
                                DATE_FORMAT
                        )
        );


        weightField.setText(
                formatNumber(
                        metrics.getWeight()
                )
        );


        bmiField.setText(
                formatNumber(
                        metrics.getBmi()
                )
        );


        bodyFatPercentField.setText(
                formatNumber(
                        metrics.getBodyFatPercent()
                )
        );


        muscleRatePercentField.setText(
                starfit
                        ?
                formatNumber(
                        metrics.getMuscleRatePercent()
                )
                        :
                ""
        );


        leanBodyMassField.setText(
                formatNumber(
                        metrics.getLeanBodyMass()
                )
        );


        subcutaneousFatPercentField.setText(
                formatNumber(
                        metrics.getSubcutaneousFatPercent()
                )
        );


        visceralFatField.setText(
                formatNumber(
                        metrics.getVisceralFat()
                )
        );


        bodyWaterPercentField.setText(
                formatNumber(
                        metrics.getBodyWaterPercent()
                )
        );


        skeletalMuscleRatePercentField.setText(
                formatNumber(
                        metrics.getSkeletalMuscleRatePercent()
                )
        );


        muscleMassField.setText(
                formatNumber(
                        metrics.getMuscleMass()
                )
        );


        boneMassField.setText(
                formatNumber(
                        metrics.getBoneMass()
                )
        );


        proteinPercentField.setText(
                formatNumber(
                        metrics.getProteinPercent()
                )
        );


        basalMetabolismField.setText(
                String.valueOf(
                        metrics.getBasalMetabolism()
                )
        );


        bodyAgeField.setText(
                String.valueOf(
                        metrics.getBodyAge()
                )
        );


        bodyFatMassField.setText(
                starfit
                        ?
                formatNumber(
                        metrics.getBodyFatMass()
                )
                        :
                ""
        );


        waterContentField.setText(
                starfit
                        ?
                formatNumber(
                        metrics.getWaterContent()
                )
                        :
                ""
        );


        proteinMassField.setText(
                starfit
                        ?
                formatNumber(
                        metrics.getProteinMass()
                )
                        :
                ""
        );


        standardWeightField.setText(
                starfit
                        ?
                formatNumber(
                        metrics.getStandardWeight()
                )
                        :
                ""
        );


        obesityLevelField.setText(
                starfit
                        ?
                safeText(
                        metrics.getObesityLevel()
                )
                        :
                ""
        );


        bodyTypeField.setText(
                starfit
                        ?
                safeText(
                        metrics.getBodyType()
                )
                        :
                ""
        );


        updateScaleMode();
    }


    // =========================================================
    // VIEW DATE
    // =========================================================

    private void viewBodyMetricsByDate() {

        try {

            LocalDate date =
                    LocalDate.parse(
                            historyDateField
                                    .getText()
                                    .trim(),
                            DATE_FORMAT
                    );


            String selectedScale =
                    (String)
                            historyScaleBox
                                    .getSelectedItem();


            historyRecordsPanel.removeAll();


            if (
                    "All Scales".equals(
                            selectedScale
                    )
            ) {

                List<BodyMetrics> records =
                        bodyMetricsDAO
                                .getBodyMetricsByDate(
                                        date
                                );


                for (
                        BodyMetrics metrics :
                                records
                ) {

                    addHistoryRecord(
                            metrics
                    );
                }


                if (
                        records.isEmpty()
                ) {

                    showNoHistoryMessage(
                            "No Body Metrics found for "
                                    +
                            date.format(
                                    DATE_FORMAT
                            )
                    );
                }

            } else {

                BodyMetrics metrics =
                        bodyMetricsDAO
                                .getBodyMetricsByDateAndScale(

                                        date,

                                        selectedScale
                                );


                if (
                        metrics != null
                ) {

                    addHistoryRecord(
                            metrics
                    );

                } else {

                    showNoHistoryMessage(

                            "No "
                                    +
                            selectedScale
                                    +
                            " Body Metrics found for "
                                    +
                            date.format(
                                    DATE_FORMAT
                            )
                    );
                }
            }


            historyRecordsPanel.revalidate();

            historyRecordsPanel.repaint();


        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter the date as MM-DD-YYYY.",
                    "Date Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // =========================================================
    // REFRESH ALL
    // =========================================================

    public void refreshAllBodyMetrics() {

        if (
                historyRecordsPanel == null
        ) {

            return;
        }


        historyRecordsPanel.removeAll();


        List<BodyMetrics> records =
                bodyMetricsDAO
                        .getAllBodyMetrics();


        for (
                BodyMetrics metrics :
                        records
        ) {

            addHistoryRecord(
                    metrics
            );
        }


        if (
                records.isEmpty()
        ) {

            showNoHistoryMessage(
                    "No Body Metrics records available."
            );
        }


        historyRecordsPanel.revalidate();

        historyRecordsPanel.repaint();


        if (
                progressPanel != null
        ) {

            progressPanel.refreshChart();
        }
    }


    private void addHistoryRecord(
            BodyMetrics metrics) {

        historyRecordsPanel.add(
                createBodyMetricsRecordPanel(
                        metrics
                )
        );


        historyRecordsPanel.add(
                Box.createVerticalStrut(
                        8
                )
        );
    }


    private void showNoHistoryMessage(
            String message) {

        JLabel label =
                new JLabel(
                        message,
                        SwingConstants.CENTER
                );


        label.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );


        historyRecordsPanel.add(
                Box.createVerticalStrut(
                        20
                )
        );


        historyRecordsPanel.add(
                label
        );
    }


    // =========================================================
    // EXPORT PANEL
    // =========================================================

    private JPanel createExportPanel() {

        JPanel panel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                12,
                                8
                        )
                );


        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Body Metrics Report"
                )
        );


        // =====================================================
        // WEEKLY / MONTHLY / YEARLY
        // =====================================================

        JComboBox<String> reportViewBox =
                new JComboBox<>(
                        new String[] {

                                "Weekly",
                                "Monthly",
                                "Yearly"
                        }
                );


        JButton exportButton =
                new JButton(
                        "Export Body Metrics Report to PDF"
                );


        panel.add(
                new JLabel(
                        "Chart View:"
                )
        );


        panel.add(
                reportViewBox
        );


        panel.add(
                exportButton
        );


        exportButton.addActionListener(

                e -> {

                    String viewMode =
                            (String)
                                    reportViewBox
                                            .getSelectedItem();


                    exportBodyMetricsReport(
                            viewMode
                    );
                }
        );


        return panel;
    }


    // =========================================================
    // EXPORT
    // =========================================================

    private void exportBodyMetricsReport(
            String viewMode) {

        try {

            BodyMetricsPDFExporter exporter =
                    new BodyMetricsPDFExporter(
                            bodyMetricsDAO
                    );


            File reportFile =
                    exporter
                            .exportBodyMetricsReport(
                                    viewMode
                            );


            JOptionPane.showMessageDialog(
                    this,

                    "Body Metrics report created successfully!\n\n"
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

                    "Could not export the Body Metrics report.\n\n"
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
    // CLEAR
    // =========================================================

    private void clearForm() {

        selectedBodyMetrics =
                null;


        dateField.setText(
                LocalDate.now()
                        .format(
                                DATE_FORMAT
                        )
        );


        weightField.setText("");

        bmiField.setText("");

        bodyFatPercentField.setText("");

        muscleRatePercentField.setText("");

        leanBodyMassField.setText("");

        subcutaneousFatPercentField.setText("");

        visceralFatField.setText("");

        bodyWaterPercentField.setText("");

        skeletalMuscleRatePercentField.setText("");

        muscleMassField.setText("");

        boneMassField.setText("");

        proteinPercentField.setText("");

        basalMetabolismField.setText("");

        bodyAgeField.setText("");

        bodyFatMassField.setText("");

        waterContentField.setText("");

        proteinMassField.setText("");

        standardWeightField.setText("");

        obesityLevelField.setText("");

        bodyTypeField.setText("");


        updateScaleMode();
    }


    // =========================================================
    // PARSING
    // =========================================================

    private double parseRequiredDouble(
            JTextField field) {

        String text =
                field
                        .getText()
                        .trim();


        if (
                text.isEmpty()
        ) {

            throw new IllegalArgumentException();
        }


        return Double.parseDouble(
                text
        );
    }


    private double parseOptionalDouble(
            JTextField field) {

        String text =
                field
                        .getText()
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


    private int parseRequiredInteger(
            JTextField field) {

        String text =
                field
                        .getText()
                        .trim();


        if (
                text.isEmpty()
        ) {

            throw new IllegalArgumentException();
        }


        return Integer.parseInt(
                text
        );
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
            String value) {

        if (
                value == null
                        ||
                value.trim().isEmpty()
        ) {

            return "--";
        }


        return value;
    }


    // =========================================================
    // INPUT ERROR
    // =========================================================

    private void showInputError() {

        JOptionPane.showMessageDialog(
                this,

                "Enter valid Body Metrics data.\n\n"
                        +
                "Date format: MM-DD-YYYY\n"
                        +
                "Select the correct scale: Starfit or FITINDEX.\n"
                        +
                "Enter all measurements shown by the selected scale.\n"
                        +
                "Basal Metabolism / BMR and Body Age / Metabolic Age "
                        +
                "must be whole numbers.",

                "Body Metrics Input Error",

                JOptionPane.ERROR_MESSAGE
        );
    }
}
