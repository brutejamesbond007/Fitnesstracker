import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.ArrayList;
import java.util.List;

public class GymSessionDAO {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fitness_tracker";

    private static final String USER =
            "USERNAME";

    private static final String PASSWORD =
            "PASSWORD!";


    private final RecoveryDAO recoveryDAO =
            new RecoveryDAO();


    // =========================================================
    // DATABASE CONNECTION
    // =========================================================

    private Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }


    // =========================================================
    // SAVE MANUAL GYM SESSION
    // =========================================================

    public boolean saveSession(
            LocalDate date,
            LocalTime checkIn,
            LocalTime checkOut) {

        int durationMinutes =
                calculateDuration(
                        checkIn,
                        checkOut
                );


        String sql =
                "INSERT INTO gym_session " +
                "(session_date, check_in, check_out, duration_minutes) " +
                "VALUES (?, ?, ?, ?)";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            date
                    )
            );


            statement.setTime(
                    2,
                    Time.valueOf(
                            checkIn
                    )
            );


            statement.setTime(
                    3,
                    Time.valueOf(
                            checkOut
                    )
            );


            statement.setInt(
                    4,
                    durationMinutes
            );


            return statement.executeUpdate()
                    == 1;

        } catch (SQLException e) {

            System.err.println(
                    "Could not save gym session:"
            );

            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // CHECK IN NOW
    // =========================================================

    public int checkIn() {

        if (
                getActiveSessionId()
                        != -1
        ) {

            return -1;
        }


        LocalDate date =
                LocalDate.now();


        LocalTime time =
                LocalTime.now()
                        .withSecond(0)
                        .withNano(0);


        String sql =
                "INSERT INTO gym_session " +
                "(session_date, check_in) " +
                "VALUES (?, ?)";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            date
                    )
            );


            statement.setTime(
                    2,
                    Time.valueOf(
                            time
                    )
            );


            if (
                    statement.executeUpdate()
                            != 1
            ) {

                return -1;
            }


            try (
                    ResultSet keys =
                            statement.getGeneratedKeys()
            ) {

                if (
                        keys.next()
                ) {

                    return keys.getInt(
                            1
                    );
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "Check-in failed:"
            );

            e.printStackTrace();
        }


        return -1;
    }


    // =========================================================
    // CHECK OUT NOW
    // =========================================================

    public boolean checkOut(
            int sessionId) {

        String selectSql =
                "SELECT check_in " +
                "FROM gym_session " +
                "WHERE session_id = ? " +
                "AND check_out IS NULL";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement selectStatement =
                        connection.prepareStatement(
                                selectSql
                        )
        ) {

            selectStatement.setInt(
                    1,
                    sessionId
            );


            LocalTime checkIn;


            try (
                    ResultSet result =
                            selectStatement.executeQuery()
            ) {

                if (
                        !result.next()
                ) {

                    return false;
                }


                checkIn =
                        result.getTime(
                                "check_in"
                        ).toLocalTime();
            }


            LocalTime checkOut =
                    LocalTime.now()
                            .withSecond(0)
                            .withNano(0);


            int durationMinutes =
                    calculateDuration(
                            checkIn,
                            checkOut
                    );


            String updateSql =
                    "UPDATE gym_session " +
                    "SET check_out = ?, " +
                    "duration_minutes = ? " +
                    "WHERE session_id = ?";


            try (
                    PreparedStatement updateStatement =
                            connection.prepareStatement(
                                    updateSql
                            )
            ) {

                updateStatement.setTime(
                        1,
                        Time.valueOf(
                                checkOut
                        )
                );


                updateStatement.setInt(
                        2,
                        durationMinutes
                );


                updateStatement.setInt(
                        3,
                        sessionId
                );


                return updateStatement.executeUpdate()
                        == 1;
            }

        } catch (SQLException e) {

            System.err.println(
                    "Check-out failed:"
            );

            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // DELETE SESSION
    // =========================================================

    public boolean deleteSession(
            int sessionId) {

        // =====================================================
        // BACK UP TO TRASH FIRST
        // =====================================================

        boolean backedUp =
                recoveryDAO
                        .backupGymSession(
                                sessionId
                        );


        if (
                !backedUp
        ) {

            System.err.println(
                    "Delete cancelled: could not back up " +
                    "gym session " +
                    sessionId +
                    " to Trash."
            );

            return false;
        }


        String sql =
                "DELETE FROM gym_session " +
                "WHERE session_id = ?";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setInt(
                    1,
                    sessionId
            );


            boolean deleted =
                    statement.executeUpdate()
                            == 1;


            if (
                    deleted
            ) {

                System.out.println(
                        "Gym session " +
                        sessionId +
                        " moved to Trash."
                );
            }


            return deleted;


        } catch (SQLException e) {

            System.err.println(
                    "Could not delete gym session:"
            );


            e.printStackTrace();


            return false;
        }
    }


    // =========================================================
    // GET ACTIVE SESSION
    // =========================================================

    public int getActiveSessionId() {

        String sql =
                "SELECT session_id " +
                "FROM gym_session " +
                "WHERE check_out IS NULL " +
                "ORDER BY session_id DESC " +
                "LIMIT 1";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet result =
                        statement.executeQuery()
        ) {

            if (
                    result.next()
            ) {

                return result.getInt(
                        "session_id"
                );
            }

        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve active gym session:"
            );

            e.printStackTrace();
        }


        return -1;
    }


    // =========================================================
    // GET ALL GYM SESSIONS
    // OLDEST -> NEWEST
    // =========================================================

    public List<GymSession> getAllSessions() {

        List<GymSession> sessions =
                new ArrayList<>();


        String sql =
                "SELECT session_id, " +
                "session_date, " +
                "check_in, " +
                "check_out " +
                "FROM gym_session " +
                "ORDER BY session_date ASC, " +
                "session_id ASC";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet result =
                        statement.executeQuery()
        ) {

            while (
                    result.next()
            ) {

                int id =
                        result.getInt(
                                "session_id"
                        );


                LocalDate date =
                        result.getDate(
                                "session_date"
                        ).toLocalDate();


                LocalTime checkIn =
                        result.getTime(
                                "check_in"
                        ).toLocalTime();


                Time sqlCheckOut =
                        result.getTime(
                                "check_out"
                        );


                LocalTime checkOut =
                        null;


                if (
                        sqlCheckOut != null
                ) {

                    checkOut =
                            sqlCheckOut.toLocalTime();
                }


                GymSession session =
                        new GymSession(
                                id,
                                date,
                                checkIn,
                                checkOut
                        );


                sessions.add(
                        session
                );
            }

        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve gym history:"
            );

            e.printStackTrace();
        }


        return sessions;
    }


    // =========================================================
    // CALCULATE DURATION
    // =========================================================

    private int calculateDuration(
            LocalTime checkIn,
            LocalTime checkOut) {

        long minutes =
                Duration.between(
                        checkIn,
                        checkOut
                ).toMinutes();


        if (
                minutes < 0
        ) {

            minutes +=
                    24 * 60;
        }


        return (int) minutes;
    }
}
