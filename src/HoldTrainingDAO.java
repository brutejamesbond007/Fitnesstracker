import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;


public class HoldTrainingDAO {

    // =========================================================
    // DATABASE CONNECTION
    // =========================================================

    private static final String URL =
            "jdbc:mysql://localhost:3306/fitness_tracker";

    private static final String USER =
            "USERNAME";

    private static final String PASSWORD =
            "PASSWORD";


    private Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }


    // =========================================================
    // GET OR CREATE HOLD WORKOUT DAY
    // =========================================================

    private int getOrCreateWorkoutDay(
            Connection connection,
            LocalDate date)
            throws SQLException {

        // -----------------------------------------------------
        // Check whether this workout date already exists.
        // -----------------------------------------------------

        String findSql =
                "SELECT hold_workout_id " +
                "FROM hold_workout " +
                "WHERE workout_date = ?";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                findSql
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            date
                    )
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (
                        resultSet.next()
                ) {

                    return resultSet.getInt(
                            "hold_workout_id"
                    );
                }
            }
        }


        // -----------------------------------------------------
        // No parent workout exists for that date.
        // Create one.
        // -----------------------------------------------------

        String insertSql =
                "INSERT INTO hold_workout " +
                "(workout_date) " +
                "VALUES (?)";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            date
                    )
            );


            statement.executeUpdate();


            try (
                    ResultSet generatedKeys =
                            statement.getGeneratedKeys()
            ) {

                if (
                        generatedKeys.next()
                ) {

                    return generatedKeys.getInt(
                            1
                    );
                }
            }
        }


        throw new SQLException(
                "Could not create hold workout day."
        );
    }


    // =========================================================
    // SAVE HOLD TRAINING
    // =========================================================

    public boolean saveHoldTraining(
            HoldTraining workout) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            int holdWorkoutId =
                    getOrCreateWorkoutDay(
                            connection,
                            workout.getWorkoutDate()
                    );


            String sql =
                    "INSERT INTO hold_detail (" +
                    "hold_workout_id, " +
                    "exercise, " +
                    "minutes, " +
                    "seconds, " +
                    "sets, " +
                    "total_seconds" +
                    ") " +
                    "VALUES (?, ?, ?, ?, ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql
                            )
            ) {

                statement.setInt(
                        1,
                        holdWorkoutId
                );


                statement.setString(
                        2,
                        workout.getExercise()
                );


                statement.setInt(
                        3,
                        workout.getMinutes()
                );


                statement.setInt(
                        4,
                        workout.getSeconds()
                );


                statement.setInt(
                        5,
                        workout.getSets()
                );


                statement.setInt(
                        6,
                        workout.getTotalSeconds()
                );


                statement.executeUpdate();
            }


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not save hold training:"
            );


            e.printStackTrace();


            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    // =========================================================
    // UPDATE HOLD TRAINING
    // =========================================================

    public boolean updateHoldTraining(
            int detailId,
            LocalDate workoutDate,
            String exercise,
            int minutes,
            int seconds,
            int sets,
            int totalSeconds) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            // -------------------------------------------------
            // Determine the old parent workout.
            // -------------------------------------------------

            Integer oldHoldWorkoutId =
                    null;


            String findOldSql =
                    "SELECT hold_workout_id " +
                    "FROM hold_detail " +
                    "WHERE detail_id = ?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    findOldSql
                            )
            ) {

                statement.setInt(
                        1,
                        detailId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (
                            resultSet.next()
                    ) {

                        oldHoldWorkoutId =
                                resultSet.getInt(
                                        "hold_workout_id"
                                );
                    }
                }
            }


            if (
                    oldHoldWorkoutId == null
            ) {

                connection.rollback();

                return false;
            }


            // -------------------------------------------------
            // Find/create the parent for the corrected date.
            // -------------------------------------------------

            int newHoldWorkoutId =
                    getOrCreateWorkoutDay(
                            connection,
                            workoutDate
                    );


            // -------------------------------------------------
            // Update the selected hold exercise.
            // -------------------------------------------------

            String updateSql =
                    "UPDATE hold_detail SET " +
                    "hold_workout_id = ?, " +
                    "exercise = ?, " +
                    "minutes = ?, " +
                    "seconds = ?, " +
                    "sets = ?, " +
                    "total_seconds = ? " +
                    "WHERE detail_id = ?";


            int affected;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    updateSql
                            )
            ) {

                statement.setInt(
                        1,
                        newHoldWorkoutId
                );


                statement.setString(
                        2,
                        exercise
                );


                statement.setInt(
                        3,
                        minutes
                );


                statement.setInt(
                        4,
                        seconds
                );


                statement.setInt(
                        5,
                        sets
                );


                statement.setInt(
                        6,
                        totalSeconds
                );


                statement.setInt(
                        7,
                        detailId
                );


                affected =
                        statement.executeUpdate();
            }


            if (
                    affected != 1
            ) {

                connection.rollback();

                return false;
            }


            // -------------------------------------------------
            // If the date changed, the old workout day might
            // now be empty.
            // -------------------------------------------------

            if (
                    oldHoldWorkoutId
                            !=
                    newHoldWorkoutId
            ) {

                removeWorkoutDayIfEmpty(
                        connection,
                        oldHoldWorkoutId
                );
            }


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not update hold training:"
            );


            e.printStackTrace();


            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    // =========================================================
    // GET HOLD TRAINING FOR ONE DATE
    // =========================================================

    public List<HoldTraining> getHoldTrainingByDate(
            LocalDate date) {

        List<HoldTraining> workouts =
                new ArrayList<>();


        String sql =
                "SELECT " +
                "hd.detail_id, " +
                "hw.hold_workout_id, " +
                "hw.workout_date, " +
                "hd.exercise, " +
                "hd.minutes, " +
                "hd.seconds, " +
                "hd.sets, " +
                "hd.total_seconds " +

                "FROM hold_workout hw " +

                "JOIN hold_detail hd " +
                "ON hw.hold_workout_id = " +
                "hd.hold_workout_id " +

                "WHERE hw.workout_date = ? " +

                "ORDER BY hd.detail_id ASC";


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


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (
                        resultSet.next()
                ) {

                    workouts.add(
                            createHoldTraining(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve hold workout for "
                            + date
            );


            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // GET ALL HOLD TRAINING
    // =========================================================

    public List<HoldTraining> getAllHoldTraining() {

        List<HoldTraining> workouts =
                new ArrayList<>();


        String sql =
                "SELECT " +
                "hd.detail_id, " +
                "hw.hold_workout_id, " +
                "hw.workout_date, " +
                "hd.exercise, " +
                "hd.minutes, " +
                "hd.seconds, " +
                "hd.sets, " +
                "hd.total_seconds " +

                "FROM hold_workout hw " +

                "JOIN hold_detail hd " +
                "ON hw.hold_workout_id = " +
                "hd.hold_workout_id " +

                "ORDER BY " +
                "hw.workout_date ASC, " +
                "hd.detail_id ASC";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (
                    resultSet.next()
            ) {

                workouts.add(
                        createHoldTraining(
                                resultSet
                        )
                );
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve hold training:"
            );


            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // GET DISTINCT HOLD EXERCISE NAMES
    // Used later by HoldProgressPanel.
    // =========================================================

    public List<String> getExerciseNames() {

        List<String> exercises =
                new ArrayList<>();


        String sql =
                "SELECT DISTINCT exercise " +
                "FROM hold_detail " +
                "ORDER BY exercise ASC";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (
                    resultSet.next()
            ) {

                exercises.add(
                        resultSet.getString(
                                "exercise"
                        )
                );
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve hold exercise names:"
            );


            e.printStackTrace();
        }


        return exercises;
    }


    // =========================================================
    // GET HOLD PROGRESSION FOR ONE EXERCISE
    // =========================================================

    public List<HoldTraining> getHoldProgress(
            String exercise) {

        List<HoldTraining> workouts =
                new ArrayList<>();


        String sql =
                "SELECT " +
                "hd.detail_id, " +
                "hw.hold_workout_id, " +
                "hw.workout_date, " +
                "hd.exercise, " +
                "hd.minutes, " +
                "hd.seconds, " +
                "hd.sets, " +
                "hd.total_seconds " +

                "FROM hold_workout hw " +

                "JOIN hold_detail hd " +
                "ON hw.hold_workout_id = " +
                "hd.hold_workout_id " +

                "WHERE hd.exercise = ? " +

                "ORDER BY " +
                "hw.workout_date ASC, " +
                "hd.detail_id ASC";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setString(
                    1,
                    exercise
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (
                        resultSet.next()
                ) {

                    workouts.add(
                            createHoldTraining(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve hold progression for "
                            + exercise
            );


            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // DELETE ONE HOLD EXERCISE
    // =========================================================

    public boolean deleteHoldTraining(
            int detailId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            Integer holdWorkoutId =
                    null;


            String findSql =
                    "SELECT hold_workout_id " +
                    "FROM hold_detail " +
                    "WHERE detail_id = ?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    findSql
                            )
            ) {

                statement.setInt(
                        1,
                        detailId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (
                            resultSet.next()
                    ) {

                        holdWorkoutId =
                                resultSet.getInt(
                                        "hold_workout_id"
                                );
                    }
                }
            }


            if (
                    holdWorkoutId == null
            ) {

                connection.rollback();

                return false;
            }


            String deleteSql =
                    "DELETE FROM hold_detail " +
                    "WHERE detail_id = ?";


            int affected;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteSql
                            )
            ) {

                statement.setInt(
                        1,
                        detailId
                );


                affected =
                        statement.executeUpdate();
            }


            if (
                    affected != 1
            ) {

                connection.rollback();

                return false;
            }


            removeWorkoutDayIfEmpty(
                    connection,
                    holdWorkoutId
            );


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not delete hold training:"
            );


            e.printStackTrace();


            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    // =========================================================
    // CREATE HOLD TRAINING OBJECT
    // =========================================================

    private HoldTraining createHoldTraining(
            ResultSet resultSet)
            throws SQLException {

        return new HoldTraining(

                resultSet.getInt(
                        "detail_id"
                ),

                resultSet.getInt(
                        "hold_workout_id"
                ),

                resultSet
                        .getDate(
                                "workout_date"
                        )
                        .toLocalDate(),

                resultSet.getString(
                        "exercise"
                ),

                resultSet.getInt(
                        "minutes"
                ),

                resultSet.getInt(
                        "seconds"
                ),

                resultSet.getInt(
                        "sets"
                ),

                resultSet.getInt(
                        "total_seconds"
                )
        );
    }


    // =========================================================
    // REMOVE EMPTY HOLD WORKOUT DAY
    // =========================================================

    private void removeWorkoutDayIfEmpty(
            Connection connection,
            int holdWorkoutId)
            throws SQLException {

        String countSql =
                "SELECT COUNT(*) " +
                "FROM hold_detail " +
                "WHERE hold_workout_id = ?";


        int remaining =
                0;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                countSql
                        )
        ) {

            statement.setInt(
                    1,
                    holdWorkoutId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (
                        resultSet.next()
                ) {

                    remaining =
                            resultSet.getInt(
                                    1
                            );
                }
            }
        }


        if (
                remaining == 0
        ) {

            String deleteDaySql =
                    "DELETE FROM hold_workout " +
                    "WHERE hold_workout_id = ?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteDaySql
                            )
            ) {

                statement.setInt(
                        1,
                        holdWorkoutId
                );


                statement.executeUpdate();
            }
        }
    }


    // =========================================================
    // ROLLBACK HELPER
    // =========================================================

    private void rollbackQuietly(
            Connection connection) {

        if (
                connection != null
        ) {

            try {

                connection.rollback();

            } catch (SQLException ignored) {

            }
        }
    }


    // =========================================================
    // CLOSE CONNECTION HELPER
    // =========================================================

    private void closeQuietly(
            Connection connection) {

        if (
                connection != null
        ) {

            try {

                connection.setAutoCommit(
                        true
                );


                connection.close();

            } catch (SQLException ignored) {

            }
        }
    }
}
