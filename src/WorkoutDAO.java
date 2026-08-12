import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

public class WorkoutDAO {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fitness_tracker";

    private static final String USER = "USERNAME";
    private static final String PASSWORD = "PASSWORD";


    // =========================================================
    // SAVE WORKOUT
    //
    // If the same machine already exists for this date,
    // add the new minutes and calories to the existing row.
    // Otherwise create a new cardio_detail row.
    // =========================================================

    public void saveWorkout(Workout workout) {

        int workoutId =
                getOrCreateWorkoutDay(
                        workout.getWorkoutDate()
                );

        if (workoutId == -1) {

            System.out.println(
                    "Could not create or find workout day."
            );

            return;
        }

        String findSql =
                "SELECT cardio_id " +
                "FROM cardio_detail " +
                "WHERE workout_id = ? " +
                "AND LOWER(TRIM(machine)) = LOWER(TRIM(?)) " +
                "ORDER BY cardio_id " +
                "LIMIT 1";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement findStatement =
                    connection.prepareStatement(
                            findSql
                    )
        ) {

            findStatement.setInt(
                    1,
                    workoutId
            );

            findStatement.setString(
                    2,
                    workout.getMachine()
            );

            int existingCardioId = -1;

            try (
                ResultSet result =
                        findStatement.executeQuery()
            ) {

                if (result.next()) {

                    existingCardioId =
                            result.getInt(
                                    "cardio_id"
                            );
                }
            }

            // -------------------------------------------------
            // MACHINE ALREADY EXISTS FOR THIS DAY
            // -------------------------------------------------

            if (existingCardioId != -1) {

                String updateSql =
                        "UPDATE cardio_detail " +
                        "SET minutes = minutes + ?, " +
                        "calories_burned = calories_burned + ? " +
                        "WHERE cardio_id = ?";

                try (
                    PreparedStatement updateStatement =
                            connection.prepareStatement(
                                    updateSql
                            )
                ) {

                    updateStatement.setInt(
                            1,
                            workout.getMinutes()
                    );

                    updateStatement.setInt(
                            2,
                            workout.getCaloriesBurned()
                    );

                    updateStatement.setInt(
                            3,
                            existingCardioId
                    );

                    updateStatement.executeUpdate();
                }

                System.out.println(
                        "Existing workout updated!"
                );

            }

            // -------------------------------------------------
            // MACHINE DOES NOT EXIST YET
            // -------------------------------------------------

            else {

                String insertSql =
                        "INSERT INTO cardio_detail " +
                        "(workout_id, machine, minutes, calories_burned) " +
                        "VALUES (?, ?, ?, ?)";

                try (
                    PreparedStatement insertStatement =
                            connection.prepareStatement(
                                    insertSql
                            )
                ) {

                    insertStatement.setInt(
                            1,
                            workoutId
                    );

                    insertStatement.setString(
                            2,
                            workout.getMachine().trim()
                    );

                    insertStatement.setInt(
                            3,
                            workout.getMinutes()
                    );

                    insertStatement.setInt(
                            4,
                            workout.getCaloriesBurned()
                    );

                    insertStatement.executeUpdate();
                }

                System.out.println(
                        "New workout saved!"
                );
            }

            // Recalculate total calories for the day
            updateTotalCalories(
                    workoutId
            );

        } catch (SQLException e) {

            System.out.println(
                    "Failed to save workout."
            );

            e.printStackTrace();
        }
    }


    // =========================================================
    // FIND OR CREATE WORKOUT DAY
    // =========================================================

    private int getOrCreateWorkoutDay(
            java.time.LocalDate workoutDate) {

        String findSql =
                "SELECT workout_id " +
                "FROM cardio_workout " +
                "WHERE workout_date = ?";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement findStatement =
                    connection.prepareStatement(
                            findSql
                    )
        ) {

            findStatement.setDate(
                    1,
                    java.sql.Date.valueOf(
                            workoutDate
                    )
            );

            try (
                ResultSet result =
                        findStatement.executeQuery()
            ) {

                if (result.next()) {

                    return result.getInt(
                            "workout_id"
                    );
                }
            }

            String insertSql =
                    "INSERT INTO cardio_workout " +
                    "(workout_date, total_calories) " +
                    "VALUES (?, 0)";

            try (
                PreparedStatement insertStatement =
                        connection.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS
                        )
            ) {

                insertStatement.setDate(
                        1,
                        java.sql.Date.valueOf(
                                workoutDate
                        )
                );

                insertStatement.executeUpdate();

                try (
                    ResultSet keys =
                            insertStatement.getGeneratedKeys()
                ) {

                    if (keys.next()) {

                        return keys.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to find or create workout day."
            );

            e.printStackTrace();
        }

        return -1;
    }


    // =========================================================
    // RECALCULATE DAILY TOTAL CALORIES
    // =========================================================

    private void updateTotalCalories(
            int workoutId) {

        String totalSql =
                "SELECT SUM(calories_burned) AS total " +
                "FROM cardio_detail " +
                "WHERE workout_id = ?";

        String updateSql =
                "UPDATE cardio_workout " +
                "SET total_calories = ? " +
                "WHERE workout_id = ?";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement totalStatement =
                    connection.prepareStatement(
                            totalSql
                    );

            PreparedStatement updateStatement =
                    connection.prepareStatement(
                            updateSql
                    )
        ) {

            totalStatement.setInt(
                    1,
                    workoutId
            );

            int totalCalories = 0;

            try (
                ResultSet result =
                        totalStatement.executeQuery()
            ) {

                if (result.next()) {

                    totalCalories =
                            result.getInt(
                                    "total"
                            );
                }
            }

            updateStatement.setInt(
                    1,
                    totalCalories
            );

            updateStatement.setInt(
                    2,
                    workoutId
            );

            updateStatement.executeUpdate();

        } catch (SQLException e) {

            System.out.println(
                    "Failed to update total calories."
            );

            e.printStackTrace();
        }
    }


    // =========================================================
    // GET TOTAL CALORIES FOR DATE
    // =========================================================

    public int getTotalCaloriesForDate(
            java.time.LocalDate workoutDate) {

        String sql =
                "SELECT total_calories " +
                "FROM cardio_workout " +
                "WHERE workout_date = ?";

        int totalCalories = 0;

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    )
        ) {

            statement.setDate(
                    1,
                    java.sql.Date.valueOf(
                            workoutDate
                    )
            );

            try (
                ResultSet result =
                        statement.executeQuery()
            ) {

                if (result.next()) {

                    totalCalories =
                            result.getInt(
                                    "total_calories"
                            );
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to get total calories."
            );

            e.printStackTrace();
        }

        return totalCalories;
    }


    // =========================================================
    // GET WORKOUT DETAILS FOR DATE
    // =========================================================

    public List<String[]> getWorkoutDetailsForDate(
            java.time.LocalDate workoutDate) {

        List<String[]> details =
                new ArrayList<>();

        String sql =
                "SELECT " +
                "cd.cardio_id, " +
                "cw.workout_id, " +
                "cw.workout_date, " +
                "cd.machine, " +
                "cd.minutes, " +
                "cd.calories_burned " +
                "FROM cardio_workout cw " +
                "JOIN cardio_detail cd " +
                "ON cw.workout_id = cd.workout_id " +
                "WHERE cw.workout_date = ? " +
                "ORDER BY cd.cardio_id";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    )
        ) {

            statement.setDate(
                    1,
                    java.sql.Date.valueOf(
                            workoutDate
                    )
            );

            try (
                ResultSet result =
                        statement.executeQuery()
            ) {

                while (result.next()) {

                    String[] row = {

                            String.valueOf(
                                    result.getInt(
                                            "cardio_id"
                                    )
                            ),

                            String.valueOf(
                                    result.getInt(
                                            "workout_id"
                                    )
                            ),

                            result.getDate(
                                    "workout_date"
                            ).toString(),

                            result.getString(
                                    "machine"
                            ),

                            String.valueOf(
                                    result.getInt(
                                            "minutes"
                                    )
                            ),

                            String.valueOf(
                                    result.getInt(
                                            "calories_burned"
                                    )
                            )
                    };

                    details.add(row);
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to retrieve workout details."
            );

            e.printStackTrace();
        }

        return details;
    }


    // =========================================================
    // DAILY SUMMARY
    // =========================================================

    public String[] getDailySummary(
            java.time.LocalDate workoutDate) {

        String sql =
                "SELECT " +
                "cw.total_calories, " +
                "COALESCE(SUM(cd.minutes), 0) AS total_minutes, " +
                "COUNT(cd.cardio_id) AS exercise_count " +
                "FROM cardio_workout cw " +
                "LEFT JOIN cardio_detail cd " +
                "ON cw.workout_id = cd.workout_id " +
                "WHERE cw.workout_date = ? " +
                "GROUP BY cw.workout_id, cw.total_calories";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    )
        ) {

            statement.setDate(
                    1,
                    java.sql.Date.valueOf(
                            workoutDate
                    )
            );

            try (
                ResultSet result =
                        statement.executeQuery()
            ) {

                if (result.next()) {

                    return new String[] {

                            String.valueOf(
                                    result.getInt(
                                            "total_calories"
                                    )
                            ),

                            String.valueOf(
                                    result.getInt(
                                            "total_minutes"
                                    )
                            ),

                            String.valueOf(
                                    result.getInt(
                                            "exercise_count"
                                    )
                            )
                    };
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to retrieve daily summary."
            );

            e.printStackTrace();
        }

        return new String[] {
                "0",
                "0",
                "0"
        };
    }


    // =========================================================
    // UPDATE SELECTED CARDIO WORKOUT
    // =========================================================

    public boolean updateCardioDetail(
            int cardioId,
            String machine,
            int minutes,
            int caloriesBurned) {

        String updateSql =
                "UPDATE cardio_detail " +
                "SET machine = ?, " +
                "minutes = ?, " +
                "calories_burned = ? " +
                "WHERE cardio_id = ?";

        String workoutIdSql =
                "SELECT workout_id " +
                "FROM cardio_detail " +
                "WHERE cardio_id = ?";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    )
        ) {

            int workoutId = -1;

            try (
                PreparedStatement findStatement =
                        connection.prepareStatement(
                                workoutIdSql
                        )
            ) {

                findStatement.setInt(
                        1,
                        cardioId
                );

                try (
                    ResultSet result =
                            findStatement.executeQuery()
                ) {

                    if (result.next()) {

                        workoutId =
                                result.getInt(
                                        "workout_id"
                                );
                    }
                }
            }

            if (workoutId == -1) {

                return false;
            }

            try (
                PreparedStatement updateStatement =
                        connection.prepareStatement(
                                updateSql
                        )
            ) {

                updateStatement.setString(
                        1,
                        machine.trim()
                );

                updateStatement.setInt(
                        2,
                        minutes
                );

                updateStatement.setInt(
                        3,
                        caloriesBurned
                );

                updateStatement.setInt(
                        4,
                        cardioId
                );

                int rows =
                        updateStatement.executeUpdate();

                if (rows > 0) {

                    updateTotalCalories(
                            workoutId
                    );

                    return true;
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to update cardio detail."
            );

            e.printStackTrace();
        }

        return false;
    }


    // =========================================================
    // DELETE SELECTED CARDIO WORKOUT
    // =========================================================

    public boolean deleteCardioDetail(
            int cardioId) {

        String findSql =
                "SELECT workout_id " +
                "FROM cardio_detail " +
                "WHERE cardio_id = ?";

        String deleteSql =
                "DELETE FROM cardio_detail " +
                "WHERE cardio_id = ?";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    )
        ) {

            int workoutId = -1;

            try (
                PreparedStatement findStatement =
                        connection.prepareStatement(
                                findSql
                        )
            ) {

                findStatement.setInt(
                        1,
                        cardioId
                );

                try (
                    ResultSet result =
                            findStatement.executeQuery()
                ) {

                    if (result.next()) {

                        workoutId =
                                result.getInt(
                                        "workout_id"
                                );
                    }
                }
            }

            if (workoutId == -1) {

                return false;
            }

            try (
                PreparedStatement deleteStatement =
                        connection.prepareStatement(
                                deleteSql
                        )
            ) {

                deleteStatement.setInt(
                        1,
                        cardioId
                );

                int rows =
                        deleteStatement.executeUpdate();

                if (rows == 0) {

                    return false;
                }
            }

            String countSql =
                    "SELECT COUNT(*) AS count " +
                    "FROM cardio_detail " +
                    "WHERE workout_id = ?";

            int remainingExercises = 0;

            try (
                PreparedStatement countStatement =
                        connection.prepareStatement(
                                countSql
                        )
            ) {

                countStatement.setInt(
                        1,
                        workoutId
                );

                try (
                    ResultSet result =
                            countStatement.executeQuery()
                ) {

                    if (result.next()) {

                        remainingExercises =
                                result.getInt(
                                        "count"
                                );
                    }
                }
            }

            if (remainingExercises == 0) {

                String deleteDaySql =
                        "DELETE FROM cardio_workout " +
                        "WHERE workout_id = ?";

                try (
                    PreparedStatement deleteDayStatement =
                            connection.prepareStatement(
                                    deleteDaySql
                            )
                ) {

                    deleteDayStatement.setInt(
                            1,
                            workoutId
                    );

                    deleteDayStatement.executeUpdate();
                }

            } else {

                updateTotalCalories(
                        workoutId
                );
            }

            return true;

        } catch (SQLException e) {

            System.out.println(
                    "Failed to delete cardio workout."
            );

            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // CLEAR ALL WORKOUTS
    // =========================================================

    public boolean clearAllWorkouts() {

        String sql =
                "DELETE FROM cardio_workout";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    )
        ) {

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            System.out.println(
                    "Failed to clear workout database."
            );

            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // GRAPH DATA
    // =========================================================

    public List<String[]> getDailyTotals() {

        List<String[]> totals =
                new ArrayList<>();

        String sql =
                "SELECT workout_date, total_calories " +
                "FROM cardio_workout " +
                "ORDER BY workout_date";

        try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    );

            ResultSet result =
                    statement.executeQuery()
        ) {

            while (result.next()) {

                String[] row = {

                        result.getDate(
                                "workout_date"
                        ).toString(),

                        String.valueOf(
                                result.getInt(
                                        "total_calories"
                                )
                        )
                };

                totals.add(row);
            }

        } catch (SQLException e) {

            System.out.println(
                    "Failed to retrieve graph data."
            );

            e.printStackTrace();
        }

        return totals;
    }
public void mergeDuplicateExercises() {

    String findDuplicatesSql =
            "SELECT workout_id, LOWER(TRIM(machine)) AS machine_key, " +
            "MIN(cardio_id) AS keep_id, " +
            "SUM(minutes) AS total_minutes, " +
            "SUM(calories_burned) AS total_calories, " +
            "COUNT(*) AS duplicate_count " +
            "FROM cardio_detail " +
            "GROUP BY workout_id, LOWER(TRIM(machine)) " +
            "HAVING COUNT(*) > 1";

    try (
        Connection connection =
                DriverManager.getConnection(
                        URL,
                        USER,
                        PASSWORD
                );

        PreparedStatement duplicateStatement =
                connection.prepareStatement(
                        findDuplicatesSql
                );

        ResultSet result =
                duplicateStatement.executeQuery()
    ) {

        while (result.next()) {

            int workoutId =
                    result.getInt(
                            "workout_id"
                    );

            String machineKey =
                    result.getString(
                            "machine_key"
                    );

            int keepId =
                    result.getInt(
                            "keep_id"
                    );

            int totalMinutes =
                    result.getInt(
                            "total_minutes"
                    );

            int totalCalories =
                    result.getInt(
                            "total_calories"
                    );

            // ---------------------------------------------
            // UPDATE THE ROW WE ARE KEEPING
            // ---------------------------------------------

            String updateSql =
                    "UPDATE cardio_detail " +
                    "SET minutes = ?, calories_burned = ? " +
                    "WHERE cardio_id = ?";

            try (
                PreparedStatement updateStatement =
                        connection.prepareStatement(
                                updateSql
                        )
            ) {

                updateStatement.setInt(
                        1,
                        totalMinutes
                );

                updateStatement.setInt(
                        2,
                        totalCalories
                );

                updateStatement.setInt(
                        3,
                        keepId
                );

                updateStatement.executeUpdate();
            }

            // ---------------------------------------------
            // DELETE THE EXTRA DUPLICATE ROWS
            // ---------------------------------------------

            String deleteSql =
                    "DELETE FROM cardio_detail " +
                    "WHERE workout_id = ? " +
                    "AND LOWER(TRIM(machine)) = ? " +
                    "AND cardio_id <> ?";

            try (
                PreparedStatement deleteStatement =
                        connection.prepareStatement(
                                deleteSql
                        )
            ) {

                deleteStatement.setInt(
                        1,
                        workoutId
                );

                deleteStatement.setString(
                        2,
                        machineKey
                );

                deleteStatement.setInt(
                        3,
                        keepId
                );

                deleteStatement.executeUpdate();
            }

            // Recalculate parent total
            updateTotalCalories(
                    workoutId
            );
        }

        System.out.println(
                "Duplicate exercises merged."
        );

    } catch (SQLException e) {

        System.out.println(
                "Failed to merge duplicate exercises."
        );

        e.printStackTrace();
    }
}
// =========================================================
// GET ALL CARDIO MACHINE NAMES
// =========================================================

public List<String> getAllMachines() {

    List<String> machines =
            new ArrayList<>();

    String sql =
            "SELECT DISTINCT machine " +
            "FROM cardio_detail " +
            "WHERE machine IS NOT NULL " +
            "AND TRIM(machine) <> '' " +
            "ORDER BY machine ASC";

    try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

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

            machines.add(
                    resultSet.getString(
                            "machine"
                    )
            );
        }

    } catch (SQLException e) {

        e.printStackTrace();
    }

    return machines;
}


// =========================================================
// GET MACHINE COMPARISON DATA
//
// row[0] = workout date
// row[1] = calories
// row[2] = minutes
// =========================================================

public List<String[]> getMachineComparisonData(
        String machine) {

    List<String[]> data =
            new ArrayList<>();

    String sql =
            "SELECT " +
            "cw.workout_date, " +
            "SUM(cd.calories_burned) AS total_calories, " +
            "SUM(cd.minutes) AS total_minutes " +
            "FROM cardio_detail cd " +
            "JOIN cardio_workout cw " +
            "ON cd.workout_id = cw.workout_id " +
            "WHERE LOWER(cd.machine) = LOWER(?) " +
            "GROUP BY cw.workout_date " +
            "ORDER BY cw.workout_date ASC";

    try (
            Connection connection =
                    DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            PreparedStatement statement =
                    connection.prepareStatement(
                            sql
                    )
    ) {

        statement.setString(
                1,
                machine
        );

        try (
                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (
                    resultSet.next()
            ) {

                data.add(
                        new String[] {

                                resultSet
                                        .getDate(
                                                "workout_date"
                                        )
                                        .toLocalDate()
                                        .toString(),

                                String.valueOf(
                                        resultSet.getInt(
                                                "total_calories"
                                        )
                                ),

                               String.valueOf(
                                        resultSet.getInt(
                                                "total_minutes"
                                        )
                                )
                        }
                );
            }
        }

    } catch (SQLException e) {

        e.printStackTrace();
    }

    return data;
}
}
