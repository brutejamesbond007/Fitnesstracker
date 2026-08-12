import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class GymSession {

    private int sessionId;
    private LocalDate sessionDate;
    private LocalTime checkIn;
    private LocalTime checkOut;
    private int durationMinutes;

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern(
                    "h:mm a"
            );


    // =========================================================
    // CONSTRUCTOR FOR NEW SESSION
    // =========================================================

    public GymSession(
            LocalDate sessionDate,
            LocalTime checkIn,
            LocalTime checkOut) {

        this.sessionDate =
                sessionDate;

        this.checkIn =
                checkIn;

        this.checkOut =
                checkOut;

        calculateDuration();
    }


    // =========================================================
    // CONSTRUCTOR FOR SESSION FROM DATABASE
    // =========================================================

    public GymSession(
            int sessionId,
            LocalDate sessionDate,
            LocalTime checkIn,
            LocalTime checkOut) {

        this.sessionId =
                sessionId;

        this.sessionDate =
                sessionDate;

        this.checkIn =
                checkIn;

        this.checkOut =
                checkOut;

        calculateDuration();
    }


    // =========================================================
    // CALCULATE DURATION
    // =========================================================

    private void calculateDuration() {

        if (
                checkIn == null
                        || checkOut == null
        ) {

            durationMinutes = 0;

            return;
        }


        long minutes =
                Duration.between(
                        checkIn,
                        checkOut
                ).toMinutes();


        /*
         * Handle a session that crosses midnight.
         *
         * Example:
         *
         * Check In:  11:00 PM
         * Check Out:  1:00 AM
         *
         * Duration = 2 hours
         */
        if (
                minutes < 0
        ) {

            minutes +=
                    24 * 60;
        }


        durationMinutes =
                (int) minutes;
    }


    // =========================================================
    // GET SESSION ID
    // =========================================================

    public int getSessionId() {

        return sessionId;
    }


    // =========================================================
    // GET SESSION DATE
    // =========================================================

    public LocalDate getSessionDate() {

        return sessionDate;
    }


    // =========================================================
    // GET CHECK IN
    // =========================================================

    public LocalTime getCheckIn() {

        return checkIn;
    }


    // =========================================================
    // GET CHECK OUT
    // =========================================================

    public LocalTime getCheckOut() {

        return checkOut;
    }


    // =========================================================
    // GET DURATION IN MINUTES
    // =========================================================

    public int getDurationMinutes() {

        return durationMinutes;
    }


    // =========================================================
    // FORMAT CHECK IN AS 12-HOUR TIME
    // =========================================================

    public String getFormattedCheckIn() {

        if (
                checkIn == null
        ) {

            return "--";
        }


        return checkIn.format(
                TIME_FORMAT
        );
    }


    // =========================================================
    // FORMAT CHECK OUT AS 12-HOUR TIME
    // =========================================================

    public String getFormattedCheckOut() {

        if (
                checkOut == null
        ) {

            return "--";
        }


        return checkOut.format(
                TIME_FORMAT
        );
    }


    // =========================================================
    // FORMAT DURATION
    // =========================================================

    public String getFormattedDuration() {

        if (
                checkOut == null
        ) {

            return "--";
        }


        int hours =
                durationMinutes / 60;


        int minutes =
                durationMinutes % 60;


        return String.format(
                "%d:%02d",
                hours,
                minutes
        );
    }
}
