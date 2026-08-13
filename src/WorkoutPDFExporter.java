import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;

import org.apache.pdfbox.pdmodel.common.PDRectangle;

import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.File;
import java.io.IOException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;

import java.util.List;
import java.util.Locale;


public class WorkoutPDFExporter {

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
            17;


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
    // DATABASE ACCESS
    // =========================================================

    private final WorkoutDAO workoutDAO;

    private final GymSessionDAO gymSessionDAO;

    private final WeightTrainingDAO weightTrainingDAO;

    private final HoldTrainingDAO holdTrainingDAO;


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

    public WorkoutPDFExporter(
            WorkoutDAO workoutDAO,
            GymSessionDAO gymSessionDAO,
            WeightTrainingDAO weightTrainingDAO,
            HoldTrainingDAO holdTrainingDAO) {

        this.workoutDAO =
                workoutDAO;

        this.gymSessionDAO =
                gymSessionDAO;

        this.weightTrainingDAO =
                weightTrainingDAO;

        this.holdTrainingDAO =
                holdTrainingDAO;
    }


    // =========================================================
    // EXPORT DAILY REPORT
    // =========================================================

    public File exportDailyWorkout(
            LocalDate selectedDate)
            throws IOException {

        if (
                selectedDate == null
        ) {

            throw new IllegalArgumentException(
                    "Workout date cannot be null."
            );
        }


        // =====================================================
        // CREATE WORKOUT RECORDS DIRECTORY
        // =====================================================

        File reportDirectory =
                new File(
                        "WorkoutRecords"
                );


        if (
                !reportDirectory.exists()
        ) {

            boolean created =
                    reportDirectory.mkdirs();


            if (
                    !created
                            &&
                    !reportDirectory.exists()
            ) {

                throw new IOException(
                        "Could not create WorkoutRecords directory."
                );
            }
        }


        // =====================================================
        // AUTOMATIC FILE NAME
        // =====================================================

        String fileName =
                selectedDate.format(
                        DATE_FORMAT
                )
                        +
                ".pdf";


        File outputFile =
                new File(
                        reportDirectory,
                        fileName
                );


        // =====================================================
        // CREATE PDF
        // =====================================================

        document =
                new PDDocument();


        try {

            createNewPage();


            writeTitle(
                    selectedDate
            );


            writeGymSection(
                    selectedDate
            );


            writeCardioSection(
                    selectedDate
            );


            writeStrengthSection(
                    selectedDate
            );


            writeHoldSection(
                    selectedDate
            );


            writeDailySummary(
                    selectedDate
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
    // CREATE NEW PAGE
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
    // CLOSE CONTENT STREAM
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
    // CHECK PAGE SPACE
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
    // MAIN TITLE
    // =========================================================

    private void writeTitle(
            LocalDate date)
            throws IOException {

        String day =
                date
                        .getDayOfWeek()
                        .getDisplayName(
                                TextStyle.FULL,
                                Locale.US
                        );


        writeCenteredText(
                "FITNESS TRACKER",
                TITLE_FONT,
                20
        );


        currentY -=
                5;


        writeCenteredText(
                "Daily Workout Audit",
                HEADER_FONT,
                16
        );


        currentY -=
                3;


        writeCenteredText(
                "Date: "
                        +
                date.format(
                        DATE_FORMAT
                )
                        +
                " - "
                        +
                day,
                NORMAL_FONT,
                12
        );


        currentY -=
                20;
    }


    // =========================================================
    // GYM SESSION SECTION
    // =========================================================

    private void writeGymSection(
            LocalDate date)
            throws IOException {

        writeSectionHeader(
                "GYM SESSION"
        );


        List<GymSession> sessions =
                gymSessionDAO
                        .getAllSessions();


        boolean found =
                false;


        for (
                GymSession session : sessions
        ) {

            if (
                    !date.equals(
                            session.getSessionDate()
                    )
            ) {

                continue;
            }


            found =
                    true;


            writeLabelValue(
                    "Check In",
                    session.getFormattedCheckIn()
            );


            writeLabelValue(
                    "Check Out",
                    session.getFormattedCheckOut()
            );


            if (
                    session.getCheckIn()
                            != null
                            &&
                    session.getCheckOut()
                            != null
            ) {

                long minutes =
                        Duration
                                .between(
                                        session.getCheckIn(),
                                        session.getCheckOut()
                                )
                                .toMinutes();


                if (
                        minutes < 0
                ) {

                    minutes +=
                            24 * 60;
                }


                writeLabelValue(
                        "Duration",
                        formatDuration(
                                minutes
                        )
                );
            }


            blankLine();
        }


        if (
                !found
        ) {

            writeLine(
                    "No gym session recorded."
            );
        }


        sectionSpacing();
    }


    // =========================================================
    // CARDIO SECTION
    // =========================================================

    private void writeCardioSection(
            LocalDate date)
            throws IOException {

        writeSectionHeader(
                "CARDIO"
        );


        List<String[]> cardio =
                workoutDAO
                        .getWorkoutDetailsForDate(
                                date
                        );


        int totalMinutes =
                0;

        int totalCalories =
                0;


        if (
                cardio.isEmpty()
        ) {

            writeLine(
                    "No cardio workout recorded."
            );


            sectionSpacing();

            return;
        }


        for (
                String[] row : cardio
        ) {

            String machine =
                    safeArrayValue(
                            row,
                            3
                    );


            int minutes =
                    parseInteger(
                            safeArrayValue(
                                    row,
                                    4
                            )
                    );


            int calories =
                    parseInteger(
                            safeArrayValue(
                                    row,
                                    5
                            )
                    );


            totalMinutes +=
                    minutes;


            totalCalories +=
                    calories;


            writeExerciseName(
                    machine
            );


            writeLabelValue(
                    "Minutes",
                    String.valueOf(
                            minutes
                    )
            );


            writeLabelValue(
                    "Calories",
                    String.valueOf(
                            calories
                    )
            );


            blankLine();
        }


        writeSubHeader(
                "Cardio Totals"
        );


        writeLabelValue(
                "Total Time",
                totalMinutes
                        +
                " minutes"
        );


        writeLabelValue(
                "Total Calories",
                String.valueOf(
                        totalCalories
                )
        );


        sectionSpacing();
    }


    // =========================================================
    // STRENGTH TRAINING SECTION
    // =========================================================

    private void writeStrengthSection(
            LocalDate date)
            throws IOException {

        writeSectionHeader(
                "STRENGTH TRAINING"
        );


        List<WeightTraining> workouts =
                weightTrainingDAO
                        .getWeightTrainingByDate(
                                date
                        );


        if (
                workouts.isEmpty()
        ) {

            writeLine(
                    "No strength training recorded."
            );


            sectionSpacing();

            return;
        }


        String dayArmPattern =
                getDayArmPattern(
                        workouts
                );


        writeLabelValue(
                "Day Arm Pattern",
                dayArmPattern
        );


        blankLine();


        String[] groups = {

                "DUMBBELLS",
                "BARBELL",
                "WEIGHTS",
                "CABLE MACHINE",
                "ASSISTED MACHINE",
                "RESISTANCE BAND",
                "BODY WEIGHT"
        };


        for (
                String group : groups
        ) {

            boolean groupFound =
                    false;


            for (
                    WeightTraining workout : workouts
            ) {

                if (
                        group.equals(
                                getStrengthGroup(
                                        workout
                                )
                        )
                ) {

                    groupFound =
                            true;

                    break;
                }
            }


            if (
                    !groupFound
            ) {

                continue;
            }


            writeSubHeader(
                    group
            );


            currentY -=
                    5;


            for (
                    WeightTraining workout : workouts
            ) {

                if (
                        !group.equals(
                                getStrengthGroup(
                                        workout
                                )
                        )
                ) {

                    continue;
                }


                writeExerciseName(
                        workout.getExercise()
                );


                writeLabelValue(
                        "Equipment",
                        workout.getEquipment()
                );


                String exerciseArmPattern =
                        workout.getArmPattern();


                if (
                        exerciseArmPattern != null
                                &&
                        !exerciseArmPattern.trim().isEmpty()
                                &&
                        !"Not Applicable".equalsIgnoreCase(
                                exerciseArmPattern.trim()
                        )
                ) {

                    writeLabelValue(
                            "Arm Pattern",
                            exerciseArmPattern
                    );
                }


                if (
                        workout.isWeights()
                ) {

                    writeLabelValue(
                            "Left",
                            formatWeight(
                                    workout.getLeftWeight()
                            )
                                    +
                            " lbs"
                    );


                    writeLabelValue(
                            "Right",
                            formatWeight(
                                    workout.getRightWeight()
                            )
                                    +
                            " lbs"
                    );


                    writeLabelValue(
                            "Bar",
                            formatWeight(
                                    workout.getBarWeight()
                            )
                                    +
                            " lbs"
                    );


                    writeLabelValue(
                            "Total Weight",
                            formatWeight(
                                    workout.getTotalWeight()
                            )
                                    +
                            " lbs"
                    );


                } else if (
                        workout.isCableMachine()
                ) {

                    writeLabelValue(
                            "Left",
                            formatWeight(
                                    workout.getLeftWeight()
                            )
                                    +
                            " lbs"
                    );


                    writeLabelValue(
                            "Right",
                            formatWeight(
                                    workout.getRightWeight()
                            )
                                    +
                            " lbs"
                    );


                    writeLabelValue(
                            "Total Weight",
                            formatWeight(
                                    workout.getTotalWeight()
                            )
                                    +
                            " lbs"
                    );


                } else if (
                        workout.isAssistedMachine()
                ) {

                    writeLabelValue(
                            "Assistance Weight",
                            formatWeight(
                                    workout.getAssistanceWeight()
                            )
                                    +
                            " lbs"
                    );


                } else if (
                        workout.isResistanceBand()
                ) {

                    writeLabelValue(
                            "Resistance",
                            workout.getBandResistance()
                    );


                } else if (
                        workout.isBodyWeight()
                ) {

                    writeLine(
                            "Resistance: Body Weight"
                    );
                }


                writeLabelValue(
                        "Sets",
                        String.valueOf(
                                workout.getSets()
                        )
                );


                writeLabelValue(
                        "Reps",
                        String.valueOf(
                                workout.getReps()
                        )
                );


                blankLine();
            }


            currentY -=
                    10;
        }


        sectionSpacing();
    }


    // =========================================================
    // DETERMINE DAY ARM PATTERN
    // =========================================================

    private String getDayArmPattern(
            List<WeightTraining> workouts) {

        String foundPattern =
                null;


        for (
                WeightTraining workout : workouts
        ) {

            String pattern =
                    workout.getArmPattern();


            if (
                    pattern == null
                            ||
                    pattern.trim().isEmpty()
                            ||
                    "Not Applicable".equalsIgnoreCase(
                            pattern.trim()
                    )
            ) {

                continue;
            }


            pattern =
                    pattern.trim();


            if (
                    foundPattern == null
            ) {

                foundPattern =
                        pattern;

            } else if (
                    !foundPattern.equalsIgnoreCase(
                            pattern
                    )
            ) {

                return "Mixed Arm Patterns";
            }
        }


        if (
                foundPattern == null
        ) {

            return "Not Applicable";
        }


        return foundPattern;
    }


    // =========================================================
    // DETERMINE STRENGTH GROUP
    // =========================================================

    private String getStrengthGroup(
            WeightTraining workout) {

        String equipment =
                workout.getEquipment();


        String exercise =
                workout.getExercise() == null
                        ? ""
                        : workout.getExercise()
                                .toLowerCase();


        if (
                "Weights".equalsIgnoreCase(
                        equipment
                )
        ) {

            if (
                    exercise.contains(
                            "dumbbell"
                    )
            ) {

                return "DUMBBELLS";
            }


            if (
                    exercise.contains(
                            "barbell"
                    )
            ) {

                return "BARBELL";
            }


            return "WEIGHTS";
        }


        if (
                "Cable Machine".equalsIgnoreCase(
                        equipment
                )
        ) {

            return "CABLE MACHINE";
        }


        if (
                "Assisted Machine".equalsIgnoreCase(
                        equipment
                )
        ) {

            return "ASSISTED MACHINE";
        }


        if (
                "Resistance Band".equalsIgnoreCase(
                        equipment
                )
        ) {

            return "RESISTANCE BAND";
        }


        if (
                "Body Weight".equalsIgnoreCase(
                        equipment
                )
        ) {

            return "BODY WEIGHT";
        }


        return "WEIGHTS";
    }


    // =========================================================
    // HOLD TRAINING SECTION
    // =========================================================

    private void writeHoldSection(
            LocalDate date)
            throws IOException {

        writeSectionHeader(
                "HOLD TRAINING"
        );


        List<HoldTraining> workouts =
                holdTrainingDAO
                        .getHoldTrainingByDate(
                                date
                        );


        if (
                workouts.isEmpty()
        ) {

            writeLine(
                    "No hold training recorded."
            );


            sectionSpacing();

            return;
        }


        for (
                HoldTraining workout : workouts
        ) {

            writeExerciseName(
                    workout.getExercise()
            );


            writeLabelValue(
                    "Hold Per Set",
                    workout.getMinutes()
                            +
                    " min "
                            +
                    workout.getSeconds()
                            +
                    " sec"
            );


            writeLabelValue(
                    "Sets",
                    String.valueOf(
                            workout.getSets()
                    )
            );


            writeLabelValue(
                    "Total Hold",
                    workout.getFormattedTotalTime()
            );


            blankLine();
        }


        sectionSpacing();
    }


    // =========================================================
    // DAILY SUMMARY
    // =========================================================

    private void writeDailySummary(
            LocalDate date)
            throws IOException {

        writeSectionHeader(
                "DAILY SUMMARY"
        );


        long gymMinutes =
                0;


        List<GymSession> sessions =
                gymSessionDAO
                        .getAllSessions();


        for (
                GymSession session : sessions
        ) {

            if (
                    !date.equals(
                            session.getSessionDate()
                    )
            ) {

                continue;
            }


            if (
                    session.getCheckIn()
                            == null
                            ||
                    session.getCheckOut()
                            == null
            ) {

                continue;
            }


            long minutes =
                    Duration
                            .between(
                                    session.getCheckIn(),
                                    session.getCheckOut()
                            )
                            .toMinutes();


            if (
                    minutes < 0
            ) {

                minutes +=
                        24 * 60;
            }


            gymMinutes +=
                    minutes;
        }


        int cardioMinutes =
                0;

        int cardioCalories =
                0;


        List<String[]> cardio =
                workoutDAO
                        .getWorkoutDetailsForDate(
                                date
                        );


        for (
                String[] row : cardio
        ) {

            cardioMinutes +=
                    parseInteger(
                            safeArrayValue(
                                    row,
                                    4
                            )
                    );


            cardioCalories +=
                    parseInteger(
                            safeArrayValue(
                                    row,
                                    5
                            )
                    );
        }


        int strengthExercises =
                weightTrainingDAO
                        .getWeightTrainingByDate(
                                date
                        )
                        .size();


        int holdExercises =
                holdTrainingDAO
                        .getHoldTrainingByDate(
                                date
                        )
                        .size();


        writeLabelValue(
                "Gym Time",
                formatDuration(
                        gymMinutes
                )
        );


        writeLabelValue(
                "Total Cardio Time",
                cardioMinutes
                        +
                " minutes"
        );


        writeLabelValue(
                "Total Cardio Calories",
                String.valueOf(
                        cardioCalories
                )
        );


        writeLabelValue(
                "Strength Exercises",
                String.valueOf(
                        strengthExercises
                )
        );


        writeLabelValue(
                "Hold Exercises",
                String.valueOf(
                        holdExercises
                )
        );
    }


    // =========================================================
    // SECTION HEADER
    // =========================================================

    private void writeSectionHeader(
            String title)
            throws IOException {

        ensureSpace(
                50
        );


        drawHorizontalLine();


        currentY -=
                17;


        writeTextAtCurrentPosition(
                title,
                HEADER_FONT,
                14
        );


        currentY -=
                4;


        drawHorizontalLine();


        currentY -=
                18;
    }


    // =========================================================
    // SUB HEADER
    // =========================================================

    private void writeSubHeader(
            String text)
            throws IOException {

        ensureSpace(
                30
        );


        writeTextAtCurrentPosition(
                text,
                HEADER_FONT,
                11
        );
    }


    // =========================================================
    // EXERCISE NAME
    // =========================================================

    private void writeExerciseName(
            String text)
            throws IOException {

        ensureSpace(
                35
        );


        writeTextAtCurrentPosition(
                text,
                HEADER_FONT,
                11
        );
    }


    // =========================================================
    // LABEL + VALUE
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
    // NORMAL LINE
    // =========================================================

    private void writeLine(
            String text)
            throws IOException {

        ensureSpace(
                LINE_HEIGHT
        );


        writeTextAtCurrentPosition(
                safeText(
                        text
                ),
                NORMAL_FONT,
                10
        );
    }


    // =========================================================
    // WRITE TEXT
    // =========================================================

    private void writeTextAtCurrentPosition(
            String text,
            PDType1Font font,
            float fontSize)
            throws IOException {

        contentStream.beginText();


        contentStream.setFont(
                font,
                fontSize
        );


        contentStream.newLineAtOffset(
                LEFT_MARGIN,
                currentY
        );


        contentStream.showText(
                cleanPdfText(
                        text
                )
        );


        contentStream.endText();


        currentY -=
                LINE_HEIGHT;
    }


    // =========================================================
    // CENTER TEXT
    // =========================================================

    private void writeCenteredText(
            String text,
            PDType1Font font,
            float fontSize)
            throws IOException {

        ensureSpace(
                LINE_HEIGHT
        );


        String clean =
                cleanPdfText(
                        text
                );


        float textWidth =
                font
                        .getStringWidth(
                                clean
                        )
                        /
                1000
                        *
                fontSize;


        float pageWidth =
                page
                        .getMediaBox()
                        .getWidth();


        float x =
                (
                        pageWidth
                                -
                        textWidth
                )
                        /
                2;


        contentStream.beginText();


        contentStream.setFont(
                font,
                fontSize
        );


        contentStream.newLineAtOffset(
                x,
                currentY
        );


        contentStream.showText(
                clean
        );


        contentStream.endText();


        currentY -=
                LINE_HEIGHT;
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
    // SPACING
    // =========================================================

    private void blankLine() {

        currentY -=
                8;
    }


    private void sectionSpacing() {

        currentY -=
                16;
    }


    // =========================================================
    // FORMAT DURATION
    // =========================================================

    private String formatDuration(
            long totalMinutes) {

        if (
                totalMinutes <= 0
        ) {

            return "0 min";
        }


        long hours =
                totalMinutes
                        /
                60;


        long minutes =
                totalMinutes
                        %
                60;


        if (
                hours == 0
        ) {

            return minutes
                    +
                    " min";
        }


        return hours
                +
                " hr "
                +
                minutes
                +
                " min";
    }


    // =========================================================
    // FORMAT WEIGHT
    // =========================================================

    private String formatWeight(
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
    // INTEGER PARSER
    // =========================================================

    private int parseInteger(
            String value) {

        try {

            return Integer.parseInt(
                    value
                            .trim()
            );

        } catch (Exception e) {

            return 0;
        }
    }


    // =========================================================
    // ARRAY HELPER
    // =========================================================

    private String safeArrayValue(
            String[] row,
            int index) {

        if (
                row == null
                        ||
                index < 0
                        ||
                index >= row.length
                        ||
                row[index] == null
        ) {

            return "";
        }


        return row[index];
    }


    // =========================================================
    // NULL TEXT HELPER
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
    // PDFBOX STANDARD FONT CLEANUP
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
}
