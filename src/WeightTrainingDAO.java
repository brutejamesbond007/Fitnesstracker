import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;


public class WeightTrainingDAO {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fitness_tracker";

    private static final String USER =
            "USERNAME";

    private static final String PASSWORD =
            "PASSWORD";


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
    // GET OR CREATE WORKOUT DAY
    // =========================================================

    private int getOrCreateWorkoutDay(
            Connection connection,
            LocalDate date)
            throws SQLException {

        String findSql =
                "SELECT weight_workout_id " +
                "FROM weight_workout " +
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
                            "weight_workout_id"
                    );
                }
            }
        }


        String insertSql =
                "INSERT INTO weight_workout " +
                "(workout_date) VALUES (?)";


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
                "Could not create weight workout day."
        );
    }


    // =========================================================
    // SAVE STRENGTH TRAINING
    // =========================================================

    public boolean saveWeightTraining(
            WeightTraining workout) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            int weightWorkoutId =
                    getOrCreateWorkoutDay(
                            connection,
                            workout.getWorkoutDate()
                    );


            String sql =
                    "INSERT INTO weight_detail (" +
                    "weight_workout_id, " +
                    "exercise, " +
                    "left_weight, " +
                    "right_weight, " +
                    "bar_weight, " +
                    "total_weight, " +
                    "sets, " +
                    "reps, " +
                    "band_resistance, " +
                    "equipment, " +
                    "assistance_weight" +
                    ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql
                            )
            ) {

                statement.setInt(
                        1,
                        weightWorkoutId
                );


                statement.setString(
                        2,
                        workout.getExercise()
                );


                statement.setDouble(
                        3,
                        workout.getLeftWeight()
                );


                statement.setDouble(
                        4,
                        workout.getRightWeight()
                );


                statement.setDouble(
                        5,
                        workout.getBarWeight()
                );


                statement.setDouble(
                        6,
                        workout.getTotalWeight()
                );


                statement.setInt(
                        7,
                        workout.getSets()
                );


                statement.setInt(
                        8,
                        workout.getReps()
                );


                setNullableString(
                        statement,
                        9,
                        workout.getBandResistance()
                );


                statement.setString(
                        10,
                        workout.getEquipment()
                );


                if (
                        workout.isAssistedMachine()
                ) {

                    statement.setDouble(
                            11,
                            workout.getAssistanceWeight()
                    );

                } else {

                    statement.setNull(
                            11,
                            Types.DECIMAL
                    );
                }


                statement.executeUpdate();
            }


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not save strength training:"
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
    // UPDATE STRENGTH TRAINING
    // =========================================================

    public boolean updateWeightTraining(
            int detailId,
            LocalDate workoutDate,
            String exercise,
            double leftWeight,
            double rightWeight,
            double barWeight,
            double totalWeight,
            int sets,
            int reps,
            String bandResistance,
            String equipment,
            double assistanceWeight) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            Integer oldWorkoutId =
                    null;


            String findSql =
                    "SELECT weight_workout_id " +
                    "FROM weight_detail " +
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

                        oldWorkoutId =
                                resultSet.getInt(
                                        "weight_workout_id"
                                );
                    }
                }
            }


            if (
                    oldWorkoutId == null
            ) {

                connection.rollback();

                return false;
            }


            int newWorkoutId =
                    getOrCreateWorkoutDay(
                            connection,
                            workoutDate
                    );


            String updateSql =
                    "UPDATE weight_detail SET " +
                    "weight_workout_id = ?, " +
                    "exercise = ?, " +
                    "left_weight = ?, " +
                    "right_weight = ?, " +
                    "bar_weight = ?, " +
                    "total_weight = ?, " +
                    "sets = ?, " +
                    "reps = ?, " +
                    "band_resistance = ?, " +
                    "equipment = ?, " +
                    "assistance_weight = ? " +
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
                        newWorkoutId
                );


                statement.setString(
                        2,
                        exercise
                );


                statement.setDouble(
                        3,
                        leftWeight
                );


                statement.setDouble(
                        4,
                        rightWeight
                );


                statement.setDouble(
                        5,
                        barWeight
                );


                statement.setDouble(
                        6,
                        totalWeight
                );


                statement.setInt(
                        7,
                        sets
                );


                statement.setInt(
                        8,
                        reps
                );


                setNullableString(
                        statement,
                        9,
                        bandResistance
                );


                statement.setString(
                        10,
                        equipment
                );


                if (
                        "Assisted Machine".equalsIgnoreCase(
                                equipment
                        )
                ) {

                    statement.setDouble(
                            11,
                            assistanceWeight
                    );

                } else {

                    statement.setNull(
                            11,
                            Types.DECIMAL
                    );
                }


                statement.setInt(
                        12,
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


            if (
                    oldWorkoutId
                            !=
                    newWorkoutId
            ) {

                removeWorkoutDayIfEmpty(
                        connection,
                        oldWorkoutId
                );
            }


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not update strength training:"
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
    // GET TRAINING BY DATE
    // =========================================================

    public List<WeightTraining> getWeightTrainingByDate(
            LocalDate date) {

        List<WeightTraining> workouts =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE ww.workout_date = ? "
                        +
                "ORDER BY wd.detail_id ASC";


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
                            createWeightTraining(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // GET ALL TRAINING
    // =========================================================

    public List<WeightTraining> getAllWeightTraining() {

        List<WeightTraining> workouts =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "ORDER BY ww.workout_date ASC, wd.detail_id ASC";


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
                        createWeightTraining(
                                resultSet
                        )
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // GET DISTINCT EXERCISE NAMES
    // =========================================================

    public List<String> getExerciseNames() {

        List<String> exercises =
                new ArrayList<>();


        String sql =
                "SELECT DISTINCT exercise " +
                "FROM weight_detail " +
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

            e.printStackTrace();
        }


        return exercises;
    }


    // =========================================================
    // GET PROGRESS FOR ONE EXERCISE
    // =========================================================

    public List<WeightTraining> getWeightProgress(
            String exercise) {

        List<WeightTraining> workouts =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE wd.exercise = ? "
                        +
                "ORDER BY ww.workout_date ASC, wd.detail_id ASC";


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
                            createWeightTraining(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return workouts;
    }


    // =========================================================
    // DELETE TRAINING ENTRY
    // =========================================================

    public boolean deleteWeightTraining(
            int detailId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            Integer weightWorkoutId =
                    null;


            String findSql =
                    "SELECT weight_workout_id " +
                    "FROM weight_detail " +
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

                        weightWorkoutId =
                                resultSet.getInt(
                                        "weight_workout_id"
                                );
                    }
                }
            }


            if (
                    weightWorkoutId == null
            ) {

                connection.rollback();

                return false;
            }


            String deleteSql =
                    "DELETE FROM weight_detail " +
                    "WHERE detail_id = ?";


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


                if (
                        statement.executeUpdate()
                                !=
                        1
                ) {

                    connection.rollback();

                    return false;
                }
            }


            removeWorkoutDayIfEmpty(
                    connection,
                    weightWorkoutId
            );


            connection.commit();


            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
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
    // BASE SELECT
    // =========================================================

    private String baseSelect() {

        return
                "SELECT " +
                "wd.detail_id, " +
                "ww.weight_workout_id, " +
                "ww.workout_date, " +
                "wd.exercise, " +
                "wd.left_weight, " +
                "wd.right_weight, " +
                "wd.bar_weight, " +
                "wd.total_weight, " +
                "wd.sets, " +
                "wd.reps, " +
                "wd.band_resistance, " +
                "wd.equipment, " +
                "wd.assistance_weight " +

                "FROM weight_workout ww " +

                "JOIN weight_detail wd " +
                "ON ww.weight_workout_id = " +
                "wd.weight_workout_id ";
    }


    // =========================================================
    // CREATE OBJECT FROM DATABASE ROW
    // =========================================================

    private WeightTraining createWeightTraining(
            ResultSet resultSet)
            throws SQLException {

        return new WeightTraining(

                resultSet.getInt(
                        "detail_id"
                ),

                resultSet.getInt(
                        "weight_workout_id"
                ),

                resultSet
                        .getDate(
                                "workout_date"
                        )
                        .toLocalDate(),

                resultSet.getString(
                        "exercise"
                ),

                resultSet.getDouble(
                        "left_weight"
                ),

                resultSet.getDouble(
                        "right_weight"
                ),

                resultSet.getDouble(
                        "bar_weight"
                ),

                resultSet.getDouble(
                        "total_weight"
                ),

                resultSet.getInt(
                        "sets"
                ),

                resultSet.getInt(
                        "reps"
                ),

                resultSet.getString(
                        "band_resistance"
                ),

                resultSet.getString(
                        "equipment"
                ),

                resultSet.getDouble(
                        "assistance_weight"
                )
        );
    }


    // =========================================================
    // NULL STRING HELPER
    // =========================================================

    private void setNullableString(
            PreparedStatement statement,
            int index,
            String value)
            throws SQLException {

        if (
                value == null
                        ||
                value
                        .trim()
                        .isEmpty()
        ) {

            statement.setNull(
                    index,
                    Types.VARCHAR
            );

        } else {

            statement.setString(
                    index,
                    value
            );
        }
    }


    // =========================================================
    // REMOVE EMPTY WORKOUT DAY
    // =========================================================

    private void removeWorkoutDayIfEmpty(
            Connection connection,
            int weightWorkoutId)
            throws SQLException {

        String countSql =
                "SELECT COUNT(*) " +
                "FROM weight_detail " +
                "WHERE weight_workout_id = ?";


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
                    weightWorkoutId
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

            String deleteSql =
                    "DELETE FROM weight_workout " +
                    "WHERE weight_workout_id = ?";


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteSql
                            )
            ) {

                statement.setInt(
                        1,
                        weightWorkoutId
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
    // CLOSE CONNECTION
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
