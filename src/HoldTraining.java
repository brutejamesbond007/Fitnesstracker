import java.time.LocalDate;

public class HoldTraining {

    // =========================================================
    // FIELDS
    // =========================================================

    private int detailId;

    private int holdWorkoutId;

    private LocalDate workoutDate;

    private String exercise;

    private int minutes;

    private int seconds;

    private int sets;

    private int totalSeconds;


    // =========================================================
    // CONSTRUCTOR FOR A NEW HOLD WORKOUT
    // =========================================================

    public HoldTraining(
            LocalDate workoutDate,
            String exercise,
            int minutes,
            int seconds,
            int sets) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.minutes =
                minutes;

        this.seconds =
                seconds;

        this.sets =
                sets;


        // =====================================================
        // CALCULATE TOTAL HOLD TIME
        //
        // Example:
        //
        // 0 minutes
        // 45 seconds
        // 3 sets
        //
        // 45 x 3 = 135 seconds
        // =====================================================

        this.totalSeconds =
                (
                        minutes * 60
                                +
                        seconds
                )
                        *
                sets;
    }


    // =========================================================
    // CONSTRUCTOR FOR DATA LOADED FROM MYSQL
    // =========================================================

    public HoldTraining(
            int detailId,
            int holdWorkoutId,
            LocalDate workoutDate,
            String exercise,
            int minutes,
            int seconds,
            int sets,
            int totalSeconds) {

        this.detailId =
                detailId;

        this.holdWorkoutId =
                holdWorkoutId;

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.minutes =
                minutes;

        this.seconds =
                seconds;

        this.sets =
                sets;

        this.totalSeconds =
                totalSeconds;
    }


    // =========================================================
    // GET DETAIL ID
    // =========================================================

    public int getDetailId() {

        return detailId;
    }


    // =========================================================
    // GET HOLD WORKOUT ID
    // =========================================================

    public int getHoldWorkoutId() {

        return holdWorkoutId;
    }


    // =========================================================
    // GET WORKOUT DATE
    // =========================================================

    public LocalDate getWorkoutDate() {

        return workoutDate;
    }


    // =========================================================
    // GET EXERCISE
    // =========================================================

    public String getExercise() {

        return exercise;
    }


    // =========================================================
    // GET MINUTES
    // =========================================================

    public int getMinutes() {

        return minutes;
    }


    // =========================================================
    // GET SECONDS
    // =========================================================

    public int getSeconds() {

        return seconds;
    }


    // =========================================================
    // GET SETS
    // =========================================================

    public int getSets() {

        return sets;
    }


    // =========================================================
    // GET TOTAL SECONDS
    // =========================================================

    public int getTotalSeconds() {

        return totalSeconds;
    }


    // =========================================================
    // GET HOLD TIME FOR ONE SET
    //
    // This will be useful for the Hold Progress graph.
    //
    // Example:
    //
    // 1 minute 15 seconds
    //
    // = 75 seconds
    // =========================================================

    public int getSecondsPerSet() {

        return
                minutes * 60
                        +
                seconds;
    }


    // =========================================================
    // GET TOTAL MINUTES PORTION
    //
    // Example:
    //
    // totalSeconds = 135
    //
    // 135 / 60 = 2 minutes
    // =========================================================

    public int getTotalMinutesPart() {

        return totalSeconds
                /
                60;
    }


    // =========================================================
    // GET TOTAL SECONDS PORTION
    //
    // Example:
    //
    // totalSeconds = 135
    //
    // 135 % 60 = 15 seconds
    // =========================================================

    public int getTotalSecondsPart() {

        return totalSeconds
                %
                60;
    }


    // =========================================================
    // GET FORMATTED TOTAL HOLD TIME
    //
    // Example:
    //
    // 135 seconds
    //
    // becomes:
    //
    // 2 min 15 sec
    // =========================================================

    public String getFormattedTotalTime() {

        int totalMinutes =
                totalSeconds
                        /
                60;

        int remainingSeconds =
                totalSeconds
                        %
                60;


        return totalMinutes
                +
                " min "
                +
                remainingSeconds
                +
                " sec";
    }


    // =========================================================
    // GET FORMATTED PER-SET HOLD TIME
    //
    // Example:
    //
    // 75 seconds
    //
    // becomes:
    //
    // 1 min 15 sec
    // =========================================================

    public String getFormattedTimePerSet() {

        int secondsPerSet =
                getSecondsPerSet();


        int setMinutes =
                secondsPerSet
                        /
                60;


        int remainingSeconds =
                secondsPerSet
                        %
                60;


        return setMinutes
                +
                " min "
                +
                remainingSeconds
                +
                " sec";
    }
}
