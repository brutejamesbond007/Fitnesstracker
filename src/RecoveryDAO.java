import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecoveryDAO {

    private static final String URL =
            "jdbc:mysql://localhost:3306/fitness_tracker";

    private static final String USERNAME =
            "USERNAME";

    private static final String PASSWORD =
            "PASSWORD!";


    // =========================================================
    // DATABASE CONNECTION
    // =========================================================

    private Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }


    // =========================================================
    // MOVE ONE WEIGHT-TRAINING ENTRY TO TRASH
    // =========================================================

    public boolean backupWeightTrainingEntry(
            int detailId) {

        String selectSql =
                """
                SELECT
                    wd.detail_id,
                    wd.weight_workout_id,
                    ww.workout_date,
                    wd.exercise,
                    wd.left_weight,
                    wd.right_weight,
                    wd.bar_weight,
                    wd.total_weight,
                    wd.sets,
                    wd.reps,
                    wd.band_resistance,
                    wd.equipment,
                    wd.assistance_weight,
                    wd.arm_pattern,
                    wd.exercise_order
                FROM weight_detail wd
                JOIN weight_workout ww
                    ON wd.weight_workout_id =
                       ww.weight_workout_id
                WHERE wd.detail_id = ?
                """;


        try (
                Connection connection =
                        getConnection()
        ) {

            connection.setAutoCommit(
                    false
            );


            try (
                    PreparedStatement selectStatement =
                            connection.prepareStatement(
                                    selectSql
                            )
            ) {

                selectStatement.setInt(
                        1,
                        detailId
                );


                try (
                        ResultSet resultSet =
                                selectStatement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    int originalWorkoutId =
                            resultSet.getInt(
                                    "weight_workout_id"
                            );


                    LocalDate workoutDate =
                            resultSet.getDate(
                                    "workout_date"
                            )
                            .toLocalDate();


                    int recoveryId =
                            createRecoveryWorkout(
                                    connection,
                                    originalWorkoutId,
                                    workoutDate
                            );


                    insertRecoveryDetail(
                            connection,
                            recoveryId,
                            resultSet
                    );


                    connection.commit();

                    return true;
                }


            } catch (SQLException e) {

                connection.rollback();

                throw e;
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not back up weight-training entry:"
            );


            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // CREATE RECOVERY WORKOUT
    // =========================================================

    private int createRecoveryWorkout(
            Connection connection,
            int originalWorkoutId,
            LocalDate workoutDate)
            throws SQLException {

        String sql =
                """
                INSERT INTO deleted_weight_workout
                (
                    original_weight_workout_id,
                    workout_date
                )
                VALUES (?, ?)
                """;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql,
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setInt(
                    1,
                    originalWorkoutId
            );


            statement.setDate(
                    2,
                    Date.valueOf(
                            workoutDate
                    )
            );


            statement.executeUpdate();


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
        }


        throw new SQLException(
                "Could not create recovery record."
        );
    }


    // =========================================================
    // INSERT RECOVERY DETAIL
    // =========================================================

    private void insertRecoveryDetail(
            Connection connection,
            int recoveryId,
            ResultSet source)
            throws SQLException {

        String sql =
                """
                INSERT INTO deleted_weight_detail
                (
                    recovery_id,
                    original_detail_id,
                    original_weight_workout_id,
                    exercise,
                    left_weight,
                    right_weight,
                    bar_weight,
                    total_weight,
                    sets,
                    reps,
                    band_resistance,
                    equipment,
                    assistance_weight,
                    arm_pattern,
                    exercise_order
                )
                VALUES
                (
                    ?, ?, ?, ?, ?, ?, ?, ?,
                    ?, ?, ?, ?, ?, ?, ?
                )
                """;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setInt(
                    1,
                    recoveryId
            );


            statement.setInt(
                    2,
                    source.getInt(
                            "detail_id"
                    )
            );


            statement.setInt(
                    3,
                    source.getInt(
                            "weight_workout_id"
                    )
            );


            statement.setString(
                    4,
                    source.getString(
                            "exercise"
                    )
            );


            statement.setBigDecimal(
                    5,
                    source.getBigDecimal(
                            "left_weight"
                    )
            );


            statement.setBigDecimal(
                    6,
                    source.getBigDecimal(
                            "right_weight"
                    )
            );


            statement.setBigDecimal(
                    7,
                    source.getBigDecimal(
                            "bar_weight"
                    )
            );


            statement.setBigDecimal(
                    8,
                    source.getBigDecimal(
                            "total_weight"
                    )
            );


            statement.setInt(
                    9,
                    source.getInt(
                            "sets"
                    )
            );


            statement.setInt(
                    10,
                    source.getInt(
                            "reps"
                    )
            );


            statement.setString(
                    11,
                    source.getString(
                            "band_resistance"
                    )
            );


            statement.setString(
                    12,
                    source.getString(
                            "equipment"
                    )
            );


            statement.setBigDecimal(
                    13,
                    source.getBigDecimal(
                            "assistance_weight"
                    )
            );


            String armPattern =
                    source.getString(
                            "arm_pattern"
                    );


            if (
                    armPattern == null
                            ||
                    armPattern.trim().isEmpty()
            ) {

                armPattern =
                        "Not Applicable";
            }


            statement.setString(
                    14,
                    armPattern
            );


            statement.setInt(
                    15,
                    source.getInt(
                            "exercise_order"
                    )
            );


            statement.executeUpdate();
        }
    }


    // =========================================================
    // GET DELETED WEIGHT WORKOUTS
    // =========================================================

    public List<Object[]> getDeletedWeightWorkouts() {

        List<Object[]> deleted =
                new ArrayList<>();


        String sql =
                """
                SELECT
                    dww.recovery_id,
                    dww.workout_date,
                    dww.deleted_at,
                    COUNT(dwd.recovery_detail_id)
                        AS exercise_count
                FROM deleted_weight_workout dww
                JOIN deleted_weight_detail dwd
                    ON dww.recovery_id =
                       dwd.recovery_id
                GROUP BY
                    dww.recovery_id,
                    dww.workout_date,
                    dww.deleted_at
                ORDER BY
                    dww.deleted_at DESC
                """;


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

                deleted.add(
                        new Object[] {

                                resultSet.getInt(
                                        "recovery_id"
                                ),

                                resultSet.getDate(
                                        "workout_date"
                                )
                                .toLocalDate(),

                                resultSet.getTimestamp(
                                        "deleted_at"
                                ),

                                resultSet.getInt(
                                        "exercise_count"
                                )
                        }
                );
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not load deleted workouts:"
            );


            e.printStackTrace();
        }


        return deleted;
    }


    // =========================================================
    // RESTORE WEIGHT TRAINING FROM TRASH
    // =========================================================

    public boolean restoreWeightTraining(
            int recoveryId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            // =================================================
            // FIND THE DELETED WORKOUT INFORMATION
            // =================================================

            String workoutSql =
                    """
                    SELECT
                        original_weight_workout_id,
                        workout_date
                    FROM deleted_weight_workout
                    WHERE recovery_id = ?
                    """;


            int originalWorkoutId;
            LocalDate workoutDate;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    workoutSql
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    originalWorkoutId =
                            resultSet.getInt(
                                    "original_weight_workout_id"
                            );


                    workoutDate =
                            resultSet.getDate(
                                    "workout_date"
                            )
                            .toLocalDate();
                }
            }


            // =================================================
            // FIND OR RECREATE THE ACTIVE WORKOUT DAY
            // =================================================

            int activeWorkoutId =
                    findWorkoutIdByDate(
                            connection,
                            workoutDate
                    );


            if (
                    activeWorkoutId == -1
            ) {

                activeWorkoutId =
                        createRestoredWorkoutDay(
                                connection,
                                originalWorkoutId,
                                workoutDate
                        );
            }


            // =================================================
            // LOAD ALL DELETED DETAILS FOR THIS RECOVERY RECORD
            // =================================================

            String detailSql =
                    """
                    SELECT
                        original_detail_id,
                        exercise,
                        left_weight,
                        right_weight,
                        bar_weight,
                        total_weight,
                        sets,
                        reps,
                        band_resistance,
                        equipment,
                        assistance_weight,
                        arm_pattern,
                        exercise_order
                    FROM deleted_weight_detail
                    WHERE recovery_id = ?
                    ORDER BY exercise_order ASC, recovery_detail_id ASC
                    """;


            int restoredCount =
                    0;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    detailSql
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    while (
                            resultSet.next()
                    ) {

                        restoreDetail(
                                connection,
                                activeWorkoutId,
                                resultSet
                        );


                        restoredCount++;
                    }
                }
            }


            if (
                    restoredCount == 0
            ) {

                connection.rollback();

                return false;
            }


            // =================================================
            // DELETE THE TRASH RECORD ONLY AFTER RESTORE SUCCEEDS
            //
            // deleted_weight_detail is removed automatically
            // because its foreign key uses ON DELETE CASCADE.
            // =================================================

            String removeTrashSql =
                    """
                    DELETE FROM deleted_weight_workout
                    WHERE recovery_id = ?
                    """;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    removeTrashSql
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
                );


                statement.executeUpdate();
            }


            connection.commit();


            System.out.println(
                    "Recovered "
                            +
                    restoredCount
                            +
                    " weight-training entr"
                            +
                    (
                            restoredCount == 1
                                    ? "y"
                                    : "ies"
                    )
                            +
                    " from Trash."
            );


            return true;


        } catch (SQLException e) {

            if (
                    connection != null
            ) {

                try {

                    connection.rollback();

                } catch (SQLException rollbackError) {

                    rollbackError.printStackTrace();
                }
            }


            System.err.println(
                    "Could not restore weight training:"
            );


            e.printStackTrace();


            return false;


        } finally {

            if (
                    connection != null
            ) {

                try {

                    connection.close();

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // =========================================================
    // FIND ACTIVE WORKOUT BY DATE
    // =========================================================

    private int findWorkoutIdByDate(
            Connection connection,
            LocalDate workoutDate)
            throws SQLException {

        String sql =
                """
                SELECT weight_workout_id
                FROM weight_workout
                WHERE workout_date = ?
                """;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            workoutDate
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


        return -1;
    }


    // =========================================================
    // CREATE RESTORED WORKOUT DAY
    // =========================================================

    private int createRestoredWorkoutDay(
            Connection connection,
            int originalWorkoutId,
            LocalDate workoutDate)
            throws SQLException {

        // =====================================================
        // FIRST SEE IF THE ORIGINAL ID IS STILL AVAILABLE
        // =====================================================

        String checkSql =
                """
                SELECT weight_workout_id
                FROM weight_workout
                WHERE weight_workout_id = ?
                """;


        boolean originalIdAvailable;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                checkSql
                        )
        ) {

            statement.setInt(
                    1,
                    originalWorkoutId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                originalIdAvailable =
                        !resultSet.next();
            }
        }


        if (
                originalIdAvailable
        ) {

            String insertOriginalSql =
                    """
                    INSERT INTO weight_workout
                    (
                        weight_workout_id,
                        workout_date
                    )
                    VALUES (?, ?)
                    """;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    insertOriginalSql
                            )
            ) {

                statement.setInt(
                        1,
                        originalWorkoutId
                );


                statement.setDate(
                        2,
                        Date.valueOf(
                                workoutDate
                        )
                );


                statement.executeUpdate();
            }


            return originalWorkoutId;
        }


        // =====================================================
        // ORIGINAL ID IS ALREADY USED.
        // LET MYSQL GENERATE A NEW WORKOUT ID.
        // =====================================================

        String insertSql =
                """
                INSERT INTO weight_workout
                (
                    workout_date
                )
                VALUES (?)
                """;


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
                            workoutDate
                    )
            );


            statement.executeUpdate();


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
        }


        throw new SQLException(
                "Could not recreate workout day."
        );
    }


    // =========================================================
    // RESTORE ONE WEIGHT DETAIL
    // =========================================================

    private void restoreDetail(
            Connection connection,
            int activeWorkoutId,
            ResultSet source)
            throws SQLException {

        int originalDetailId =
                source.getInt(
                        "original_detail_id"
                );


        boolean originalDetailIdAvailable =
                isDetailIdAvailable(
                        connection,
                        originalDetailId
                );


        String sql;


        if (
                originalDetailIdAvailable
        ) {

            sql =
                    """
                    INSERT INTO weight_detail
                    (
                        detail_id,
                        weight_workout_id,
                        exercise,
                        left_weight,
                        right_weight,
                        bar_weight,
                        total_weight,
                        sets,
                        reps,
                        band_resistance,
                        equipment,
                        assistance_weight,
                        arm_pattern,
                        exercise_order
                    )
                    VALUES
                    (
                        ?, ?, ?, ?, ?, ?, ?,
                        ?, ?, ?, ?, ?, ?, ?
                    )
                    """;

        } else {

            sql =
                    """
                    INSERT INTO weight_detail
                    (
                        weight_workout_id,
                        exercise,
                        left_weight,
                        right_weight,
                        bar_weight,
                        total_weight,
                        sets,
                        reps,
                        band_resistance,
                        equipment,
                        assistance_weight,
                        arm_pattern,
                        exercise_order
                    )
                    VALUES
                    (
                        ?, ?, ?, ?, ?, ?,
                        ?, ?, ?, ?, ?, ?, ?
                    )
                    """;
        }


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            int parameter =
                    1;


            if (
                    originalDetailIdAvailable
            ) {

                statement.setInt(
                        parameter++,
                        originalDetailId
                );
            }


            statement.setInt(
                    parameter++,
                    activeWorkoutId
            );


            statement.setString(
                    parameter++,
                    source.getString(
                            "exercise"
                    )
            );


            statement.setBigDecimal(
                    parameter++,
                    source.getBigDecimal(
                            "left_weight"
                    )
            );


            statement.setBigDecimal(
                    parameter++,
                    source.getBigDecimal(
                            "right_weight"
                    )
            );


            statement.setBigDecimal(
                    parameter++,
                    source.getBigDecimal(
                            "bar_weight"
                    )
            );


            statement.setBigDecimal(
                    parameter++,
                    source.getBigDecimal(
                            "total_weight"
                    )
            );


            statement.setInt(
                    parameter++,
                    source.getInt(
                            "sets"
                    )
            );


            statement.setInt(
                    parameter++,
                    source.getInt(
                            "reps"
                    )
            );


            statement.setString(
                    parameter++,
                    source.getString(
                            "band_resistance"
                    )
            );


            statement.setString(
                    parameter++,
                    source.getString(
                            "equipment"
                    )
            );


            statement.setBigDecimal(
                    parameter++,
                    source.getBigDecimal(
                            "assistance_weight"
                    )
            );


            String armPattern =
                    source.getString(
                            "arm_pattern"
                    );


            if (
                    armPattern == null
                            ||
                    armPattern.trim().isEmpty()
            ) {

                armPattern =
                        "Not Applicable";
            }


            statement.setString(
                    parameter++,
                    armPattern
            );


            statement.setInt(
                    parameter,
                    source.getInt(
                            "exercise_order"
                    )
            );


            statement.executeUpdate();
        }
    }


    // =========================================================
    // CHECK WHETHER ORIGINAL DETAIL ID IS AVAILABLE
    // =========================================================

    private boolean isDetailIdAvailable(
            Connection connection,
            int detailId)
            throws SQLException {

        String sql =
                """
                SELECT detail_id
                FROM weight_detail
                WHERE detail_id = ?
                """;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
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

                return !resultSet.next();
            }
        }
    }


    // =========================================================
    // FIND RECOVERY IDS FOR UNDO / REDO
    // =========================================================

    public int findLatestCardioRecoveryId(
            int originalCardioId) {

        return findLatestRecoveryId(
                "deleted_cardio_detail",
                "original_cardio_id",
                originalCardioId
        );
    }


    public int findLatestWeightRecoveryId(
            int originalDetailId) {

        return findLatestRecoveryId(
                "deleted_weight_detail",
                "original_detail_id",
                originalDetailId
        );
    }


    public int findLatestHoldRecoveryId(
            int originalDetailId) {

        return findLatestRecoveryId(
                "deleted_hold_training",
                "original_detail_id",
                originalDetailId
        );
    }


    private int findLatestRecoveryId(
            String table,
            String idColumn,
            int originalId) {

        String sql =
                "SELECT recovery_id " +
                "FROM " + table + " " +
                "WHERE " + idColumn + " = ? " +
                "ORDER BY recovery_id DESC " +
                "LIMIT 1";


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
                    originalId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (
                        resultSet.next()
                ) {

                    return resultSet.getInt(
                            "recovery_id"
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }


        return -1;
    }


    // =========================================================
    // CARDIO - BACKUP ONE ENTRY
    // =========================================================

    public boolean backupCardioEntry(
            int cardioId) {

        String selectSql =
                """
                SELECT
                    cd.cardio_id,
                    cd.workout_id,
                    cw.workout_date,
                    cw.total_calories,
                    cd.machine,
                    cd.minutes,
                    cd.calories_burned,
                    cd.exercise_order
                FROM cardio_detail cd
                JOIN cardio_workout cw
                    ON cd.workout_id = cw.workout_id
                WHERE cd.cardio_id = ?
                """;


        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            try (
                    PreparedStatement selectStatement =
                            connection.prepareStatement(
                                    selectSql
                            )
            ) {

                selectStatement.setInt(
                        1,
                        cardioId
                );


                try (
                        ResultSet resultSet =
                                selectStatement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    String parentSql =
                            """
                            INSERT INTO deleted_cardio_workout
                            (
                                original_workout_id,
                                workout_date,
                                original_total_calories
                            )
                            VALUES (?, ?, ?)
                            """;


                    int recoveryId;


                    try (
                            PreparedStatement parentStatement =
                                    connection.prepareStatement(
                                            parentSql,
                                            Statement.RETURN_GENERATED_KEYS
                                    )
                    ) {

                        parentStatement.setInt(
                                1,
                                resultSet.getInt(
                                        "workout_id"
                                )
                        );


                        parentStatement.setDate(
                                2,
                                resultSet.getDate(
                                        "workout_date"
                                )
                        );


                        parentStatement.setInt(
                                3,
                                resultSet.getInt(
                                        "total_calories"
                                )
                        );


                        parentStatement.executeUpdate();


                        try (
                                ResultSet keys =
                                        parentStatement.getGeneratedKeys()
                        ) {

                            if (
                                    !keys.next()
                            ) {

                                connection.rollback();

                                return false;
                            }


                            recoveryId =
                                    keys.getInt(
                                            1
                                    );
                        }
                    }


                    String detailSql =
                            """
                            INSERT INTO deleted_cardio_detail
                            (
                                recovery_id,
                                original_cardio_id,
                                original_workout_id,
                                machine,
                                minutes,
                                calories_burned,
                                exercise_order
                            )
                            VALUES (?, ?, ?, ?, ?, ?, ?)
                            """;


                    try (
                            PreparedStatement detailStatement =
                                    connection.prepareStatement(
                                            detailSql
                                    )
                    ) {

                        detailStatement.setInt(
                                1,
                                recoveryId
                        );


                        detailStatement.setInt(
                                2,
                                resultSet.getInt(
                                        "cardio_id"
                                )
                        );


                        detailStatement.setInt(
                                3,
                                resultSet.getInt(
                                        "workout_id"
                                )
                        );


                        detailStatement.setString(
                                4,
                                resultSet.getString(
                                        "machine"
                                )
                        );


                        detailStatement.setInt(
                                5,
                                resultSet.getInt(
                                        "minutes"
                                )
                        );


                        detailStatement.setInt(
                                6,
                                resultSet.getInt(
                                        "calories_burned"
                                )
                        );


                        detailStatement.setInt(
                                7,
                                resultSet.getInt(
                                        "exercise_order"
                                )
                        );


                        detailStatement.executeUpdate();
                    }
                }
            }


            connection.commit();

            return true;


        } catch (SQLException e) {

            rollbackQuietly(
                    connection
            );


            System.err.println(
                    "Could not back up cardio entry:"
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
    // CARDIO - RESTORE FROM TRASH
    // =========================================================

    public boolean restoreCardio(
            int recoveryId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            int originalWorkoutId;
            LocalDate workoutDate;


            String parentSql =
                    """
                    SELECT
                        original_workout_id,
                        workout_date
                    FROM deleted_cardio_workout
                    WHERE recovery_id = ?
                    """;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    parentSql
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    originalWorkoutId =
                            resultSet.getInt(
                                    "original_workout_id"
                            );


                    workoutDate =
                            resultSet.getDate(
                                    "workout_date"
                            )
                            .toLocalDate();
                }
            }


            int activeWorkoutId =
                    findCardioWorkoutIdByDate(
                            connection,
                            workoutDate
                    );


            if (
                    activeWorkoutId == -1
            ) {

                activeWorkoutId =
                        createCardioWorkoutDay(
                                connection,
                                originalWorkoutId,
                                workoutDate
                        );
            }


            String detailSql =
                    """
                    SELECT
                        original_cardio_id,
                        machine,
                        minutes,
                        calories_burned,
                        exercise_order
                    FROM deleted_cardio_detail
                    WHERE recovery_id = ?
                    ORDER BY exercise_order ASC, recovery_detail_id ASC
                    """;


            int restoredCount =
                    0;


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    detailSql
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    while (
                            resultSet.next()
                    ) {

                        restoreCardioDetail(
                                connection,
                                activeWorkoutId,
                                resultSet
                        );


                        restoredCount++;
                    }
                }
            }


            if (
                    restoredCount == 0
            ) {

                connection.rollback();

                return false;
            }


            recalculateCardioTotal(
                    connection,
                    activeWorkoutId
            );


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    "DELETE FROM deleted_cardio_workout " +
                                    "WHERE recovery_id = ?"
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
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
                    "Could not restore cardio:"
            );


            e.printStackTrace();

            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    private int findCardioWorkoutIdByDate(
            Connection connection,
            LocalDate workoutDate)
            throws SQLException {

        String sql =
                "SELECT workout_id " +
                "FROM cardio_workout " +
                "WHERE workout_date = ?";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            workoutDate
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
                            "workout_id"
                    );
                }
            }
        }


        return -1;
    }


    private int createCardioWorkoutDay(
            Connection connection,
            int originalWorkoutId,
            LocalDate workoutDate)
            throws SQLException {

        if (
                idAvailable(
                        connection,
                        "cardio_workout",
                        "workout_id",
                        originalWorkoutId
                )
        ) {

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    "INSERT INTO cardio_workout " +
                                    "(workout_id, workout_date, total_calories) " +
                                    "VALUES (?, ?, 0)"
                            )
            ) {

                statement.setInt(
                        1,
                        originalWorkoutId
                );


                statement.setDate(
                        2,
                        Date.valueOf(
                                workoutDate
                        )
                );


                statement.executeUpdate();
            }


            return originalWorkoutId;
        }


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                "INSERT INTO cardio_workout " +
                                "(workout_date, total_calories) " +
                                "VALUES (?, 0)",
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            workoutDate
                    )
            );


            statement.executeUpdate();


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
        }


        throw new SQLException(
                "Could not recreate cardio workout day."
        );
    }


    private void restoreCardioDetail(
            Connection connection,
            int activeWorkoutId,
            ResultSet source)
            throws SQLException {

        int originalCardioId =
                source.getInt(
                        "original_cardio_id"
                );


        boolean useOriginalId =
                idAvailable(
                        connection,
                        "cardio_detail",
                        "cardio_id",
                        originalCardioId
                );


        String sql =
                useOriginalId
                        ?
                "INSERT INTO cardio_detail " +
                "(cardio_id, workout_id, machine, minutes, calories_burned, exercise_order) " +
                "VALUES (?, ?, ?, ?, ?, ?)"
                        :
                "INSERT INTO cardio_detail " +
                "(workout_id, machine, minutes, calories_burned, exercise_order) " +
                "VALUES (?, ?, ?, ?, ?)";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            int parameter =
                    1;


            if (
                    useOriginalId
            ) {

                statement.setInt(
                        parameter++,
                        originalCardioId
                );
            }


            statement.setInt(
                    parameter++,
                    activeWorkoutId
            );


            statement.setString(
                    parameter++,
                    source.getString(
                            "machine"
                    )
            );


            statement.setInt(
                    parameter++,
                    source.getInt(
                            "minutes"
                    )
            );


            statement.setInt(
                    parameter++,
                    source.getInt(
                            "calories_burned"
                    )
            );


            statement.setInt(
                    parameter,
                    source.getInt(
                            "exercise_order"
                    )
            );


            statement.executeUpdate();
        }
    }


    private void recalculateCardioTotal(
            Connection connection,
            int workoutId)
            throws SQLException {

        int total =
                0;


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                "SELECT COALESCE(SUM(calories_burned), 0) AS total " +
                                "FROM cardio_detail " +
                                "WHERE workout_id = ?"
                        )
        ) {

            statement.setInt(
                    1,
                    workoutId
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (
                        resultSet.next()
                ) {

                    total =
                            resultSet.getInt(
                                    "total"
                            );
                }
            }
        }


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                "UPDATE cardio_workout " +
                                "SET total_calories = ? " +
                                "WHERE workout_id = ?"
                        )
        ) {

            statement.setInt(
                    1,
                    total
            );


            statement.setInt(
                    2,
                    workoutId
            );


            statement.executeUpdate();
        }
    }


    public List<Object[]> getDeletedCardioWorkouts() {

        List<Object[]> deleted =
                new ArrayList<>();


        String sql =
                """
                SELECT
                    dcw.recovery_id,
                    dcw.workout_date,
                    dcw.deleted_at,
                    COUNT(dcd.recovery_detail_id) AS entry_count
                FROM deleted_cardio_workout dcw
                JOIN deleted_cardio_detail dcd
                    ON dcw.recovery_id = dcd.recovery_id
                GROUP BY
                    dcw.recovery_id,
                    dcw.workout_date,
                    dcw.deleted_at
                ORDER BY dcw.deleted_at DESC
                """;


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

                deleted.add(
                        new Object[] {
                                resultSet.getInt(
                                        "recovery_id"
                                ),
                                resultSet.getDate(
                                        "workout_date"
                                ).toLocalDate(),
                                resultSet.getTimestamp(
                                        "deleted_at"
                                ),
                                resultSet.getInt(
                                        "entry_count"
                                )
                        }
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return deleted;
    }


    // =========================================================
    // HOLD TRAINING - BACKUP ONE ENTRY
    // =========================================================

    public boolean backupHoldTrainingEntry(
            int detailId) {

        String sql =
                """
                SELECT
                    hd.detail_id,
                    hw.workout_date,
                    hd.exercise,
                    hd.minutes,
                    hd.seconds,
                    hd.sets,
                    hd.exercise_order
                FROM hold_detail hd
                JOIN hold_workout hw
                    ON hd.hold_workout_id = hw.hold_workout_id
                WHERE hd.detail_id = ?
                """;


        try (
                Connection connection =
                        getConnection();

                PreparedStatement selectStatement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            selectStatement.setInt(
                    1,
                    detailId
            );


            try (
                    ResultSet resultSet =
                            selectStatement.executeQuery()
            ) {

                if (
                        !resultSet.next()
                ) {

                    return false;
                }


                String insertSql =
                        """
                        INSERT INTO deleted_hold_training
                        (
                            original_hold_id,
                            workout_date,
                            exercise,
                            minutes,
                            seconds,
                            sets,
                            exercise_order
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;


                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        insertSql
                                )
                ) {

                    statement.setInt(
                            1,
                            resultSet.getInt(
                                    "detail_id"
                            )
                    );


                    statement.setDate(
                            2,
                            resultSet.getDate(
                                    "workout_date"
                            )
                    );


                    statement.setString(
                            3,
                            resultSet.getString(
                                    "exercise"
                            )
                    );


                    statement.setInt(
                            4,
                            resultSet.getInt(
                                    "minutes"
                            )
                    );


                    statement.setInt(
                            5,
                            resultSet.getInt(
                                    "seconds"
                            )
                    );


                    statement.setInt(
                            6,
                            resultSet.getInt(
                                    "sets"
                            )
                    );


                    statement.setInt(
                            7,
                            resultSet.getInt(
                                    "exercise_order"
                            )
                    );


                    return statement.executeUpdate() == 1;
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not back up hold-training entry:"
            );


            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // HOLD TRAINING - RESTORE
    // =========================================================

    public boolean restoreHoldTraining(
            int recoveryId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            String sql =
                    """
                    SELECT
                        original_hold_id,
                        workout_date,
                        exercise,
                        minutes,
                        seconds,
                        sets,
                        exercise_order
                    FROM deleted_hold_training
                    WHERE recovery_id = ?
                    """;


            try (
                    PreparedStatement selectStatement =
                            connection.prepareStatement(
                                    sql
                            )
            ) {

                selectStatement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                selectStatement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    LocalDate workoutDate =
                            resultSet.getDate(
                                    "workout_date"
                            ).toLocalDate();


                    int holdWorkoutId =
                            findOrCreateHoldWorkoutDay(
                                    connection,
                                    workoutDate
                            );


                    int originalDetailId =
                            resultSet.getInt(
                                    "original_hold_id"
                            );


                    boolean useOriginalId =
                            idAvailable(
                                    connection,
                                    "hold_detail",
                                    "detail_id",
                                    originalDetailId
                            );


                    int minutes =
                            resultSet.getInt(
                                    "minutes"
                            );


                    int seconds =
                            resultSet.getInt(
                                    "seconds"
                            );


                    int sets =
                            resultSet.getInt(
                                    "sets"
                            );


                    int totalSeconds =
                            (
                                    minutes * 60
                                            +
                                    seconds
                            )
                                    *
                            sets;


                    String insertSql =
                            useOriginalId
                                    ?
                            "INSERT INTO hold_detail " +
                            "(detail_id, hold_workout_id, exercise, minutes, seconds, sets, total_seconds, exercise_order) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
                                    :
                            "INSERT INTO hold_detail " +
                            "(hold_workout_id, exercise, minutes, seconds, sets, total_seconds, exercise_order) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)";


                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            insertSql
                                    )
                    ) {

                        int parameter =
                                1;


                        if (
                                useOriginalId
                        ) {

                            statement.setInt(
                                    parameter++,
                                    originalDetailId
                            );
                        }


                        statement.setInt(
                                parameter++,
                                holdWorkoutId
                        );


                        statement.setString(
                                parameter++,
                                resultSet.getString(
                                        "exercise"
                                )
                        );


                        statement.setInt(
                                parameter++,
                                minutes
                        );


                        statement.setInt(
                                parameter++,
                                seconds
                        );


                        statement.setInt(
                                parameter++,
                                sets
                        );


                        statement.setInt(
                                parameter++,
                                totalSeconds
                        );


                        statement.setInt(
                                parameter,
                                resultSet.getInt(
                                        "exercise_order"
                                )
                        );


                        statement.executeUpdate();
                    }
                }
            }


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    "DELETE FROM deleted_hold_training " +
                                    "WHERE recovery_id = ?"
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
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
                    "Could not restore hold training:"
            );


            e.printStackTrace();

            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    private int findOrCreateHoldWorkoutDay(
            Connection connection,
            LocalDate workoutDate)
            throws SQLException {

        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                "SELECT hold_workout_id " +
                                "FROM hold_workout " +
                                "WHERE workout_date = ?"
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            workoutDate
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


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                "INSERT INTO hold_workout " +
                                "(workout_date) VALUES (?)",
                                Statement.RETURN_GENERATED_KEYS
                        )
        ) {

            statement.setDate(
                    1,
                    Date.valueOf(
                            workoutDate
                    )
            );


            statement.executeUpdate();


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
        }


        throw new SQLException(
                "Could not create hold workout day."
        );
    }


    public List<Object[]> getDeletedHoldTraining() {

        List<Object[]> deleted =
                new ArrayList<>();


        String sql =
                """
                SELECT
                    recovery_id,
                    workout_date,
                    deleted_at,
                    exercise
                FROM deleted_hold_training
                ORDER BY deleted_at DESC
                """;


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

                deleted.add(
                        new Object[] {
                                resultSet.getInt(
                                        "recovery_id"
                                ),
                                resultSet.getDate(
                                        "workout_date"
                                ).toLocalDate(),
                                resultSet.getTimestamp(
                                        "deleted_at"
                                ),
                                resultSet.getString(
                                        "exercise"
                                )
                        }
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return deleted;
    }


    // =========================================================
    // GYM SESSION - BACKUP
    // =========================================================

    public boolean backupGymSession(
            int sessionId) {

        String selectSql =
                """
                SELECT
                    session_id,
                    session_date,
                    check_in,
                    check_out,
                    duration_minutes
                FROM gym_session
                WHERE session_id = ?
                """;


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


            try (
                    ResultSet resultSet =
                            selectStatement.executeQuery()
            ) {

                if (
                        !resultSet.next()
                ) {

                    return false;
                }


                String insertSql =
                        """
                        INSERT INTO deleted_gym_session
                        (
                            original_session_id,
                            session_date,
                            check_in,
                            check_out,
                            duration_minutes
                        )
                        VALUES (?, ?, ?, ?, ?)
                        """;


                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        insertSql
                                )
                ) {

                    statement.setInt(
                            1,
                            resultSet.getInt(
                                    "session_id"
                            )
                    );


                    statement.setDate(
                            2,
                            resultSet.getDate(
                                    "session_date"
                            )
                    );


                    statement.setTime(
                            3,
                            resultSet.getTime(
                                    "check_in"
                            )
                    );


                    statement.setTime(
                            4,
                            resultSet.getTime(
                                    "check_out"
                            )
                    );


                    Object duration =
                            resultSet.getObject(
                                    "duration_minutes"
                            );


                    if (
                            duration == null
                    ) {

                        statement.setNull(
                                5,
                                Types.INTEGER
                        );

                    } else {

                        statement.setInt(
                                5,
                                resultSet.getInt(
                                        "duration_minutes"
                                )
                        );
                    }


                    return statement.executeUpdate() == 1;
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not back up gym session:"
            );


            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // GYM SESSION - RESTORE
    // =========================================================

    public boolean restoreGymSession(
            int recoveryId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            String selectSql =
                    """
                    SELECT
                        original_session_id,
                        session_date,
                        check_in,
                        check_out,
                        duration_minutes
                    FROM deleted_gym_session
                    WHERE recovery_id = ?
                    """;


            try (
                    PreparedStatement selectStatement =
                            connection.prepareStatement(
                                    selectSql
                            )
            ) {

                selectStatement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                selectStatement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    int originalId =
                            resultSet.getInt(
                                    "original_session_id"
                            );


                    boolean useOriginalId =
                            idAvailable(
                                    connection,
                                    "gym_session",
                                    "session_id",
                                    originalId
                            );


                    String insertSql =
                            useOriginalId
                                    ?
                            "INSERT INTO gym_session " +
                            "(session_id, session_date, check_in, check_out, duration_minutes) " +
                            "VALUES (?, ?, ?, ?, ?)"
                                    :
                            "INSERT INTO gym_session " +
                            "(session_date, check_in, check_out, duration_minutes) " +
                            "VALUES (?, ?, ?, ?)";


                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            insertSql
                                    )
                    ) {

                        int parameter =
                                1;


                        if (
                                useOriginalId
                        ) {

                            statement.setInt(
                                    parameter++,
                                    originalId
                            );
                        }


                        statement.setDate(
                                parameter++,
                                resultSet.getDate(
                                        "session_date"
                                )
                        );


                        statement.setTime(
                                parameter++,
                                resultSet.getTime(
                                        "check_in"
                                )
                        );


                        statement.setTime(
                                parameter++,
                                resultSet.getTime(
                                        "check_out"
                                )
                        );


                        Object duration =
                                resultSet.getObject(
                                        "duration_minutes"
                                );


                        if (
                                duration == null
                        ) {

                            statement.setNull(
                                    parameter,
                                    Types.INTEGER
                            );

                        } else {

                            statement.setInt(
                                    parameter,
                                    resultSet.getInt(
                                            "duration_minutes"
                                    )
                            );
                        }


                        statement.executeUpdate();
                    }
                }
            }


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    "DELETE FROM deleted_gym_session " +
                                    "WHERE recovery_id = ?"
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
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
                    "Could not restore gym session:"
            );


            e.printStackTrace();

            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    public List<Object[]> getDeletedGymSessions() {

        List<Object[]> deleted =
                new ArrayList<>();


        String sql =
                """
                SELECT
                    recovery_id,
                    session_date,
                    deleted_at
                FROM deleted_gym_session
                ORDER BY deleted_at DESC
                """;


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

                deleted.add(
                        new Object[] {
                                resultSet.getInt(
                                        "recovery_id"
                                ),
                                resultSet.getDate(
                                        "session_date"
                                ).toLocalDate(),
                                resultSet.getTimestamp(
                                        "deleted_at"
                                )
                        }
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return deleted;
    }


    // =========================================================
    // BODY METRICS - BACKUP
    // =========================================================

    public boolean backupBodyMetrics(
            int metricId) {

        String selectSql =
                "SELECT * FROM body_metrics " +
                "WHERE metric_id = ?";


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
                    metricId
            );


            try (
                    ResultSet resultSet =
                            selectStatement.executeQuery()
            ) {

                if (
                        !resultSet.next()
                ) {

                    return false;
                }


                String insertSql =
                        """
                        INSERT INTO deleted_body_metrics
                        (
                            original_metric_id,
                            measurement_date,
                            scale_source,
                            weight,
                            bmi,
                            body_fat_percent,
                            muscle_rate_percent,
                            lean_body_mass,
                            subcutaneous_fat_percent,
                            visceral_fat,
                            body_water_percent,
                            skeletal_muscle_rate_percent,
                            muscle_mass,
                            bone_mass,
                            protein_percent,
                            basal_metabolism,
                            body_age,
                            body_fat_mass,
                            water_content,
                            protein_mass,
                            standard_weight,
                            obesity_level,
                            body_type
                        )
                        VALUES
                        (
                            ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                            ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?
                        )
                        """;


                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        insertSql
                                )
                ) {

                    copyBodyMetricsToStatement(
                            statement,
                            resultSet,
                            true
                    );


                    return statement.executeUpdate() == 1;
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not back up Body Metrics:"
            );


            e.printStackTrace();

            return false;
        }
    }


    // =========================================================
    // BODY METRICS - RESTORE
    // =========================================================

    public boolean restoreBodyMetrics(
            int recoveryId) {

        Connection connection =
                null;


        try {

            connection =
                    getConnection();


            connection.setAutoCommit(
                    false
            );


            String selectSql =
                    "SELECT * FROM deleted_body_metrics " +
                    "WHERE recovery_id = ?";


            try (
                    PreparedStatement selectStatement =
                            connection.prepareStatement(
                                    selectSql
                            )
            ) {

                selectStatement.setInt(
                        1,
                        recoveryId
                );


                try (
                        ResultSet resultSet =
                                selectStatement.executeQuery()
                ) {

                    if (
                            !resultSet.next()
                    ) {

                        connection.rollback();

                        return false;
                    }


                    int originalId =
                            resultSet.getInt(
                                    "original_metric_id"
                            );


                    boolean useOriginalId =
                            idAvailable(
                                    connection,
                                    "body_metrics",
                                    "metric_id",
                                    originalId
                            );


                    String columns =
                            "measurement_date, " +
                            "scale_source, " +
                            "weight, " +
                            "bmi, " +
                            "body_fat_percent, " +
                            "muscle_rate_percent, " +
                            "lean_body_mass, " +
                            "subcutaneous_fat_percent, " +
                            "visceral_fat, " +
                            "body_water_percent, " +
                            "skeletal_muscle_rate_percent, " +
                            "muscle_mass, " +
                            "bone_mass, " +
                            "protein_percent, " +
                            "basal_metabolism, " +
                            "body_age, " +
                            "body_fat_mass, " +
                            "water_content, " +
                            "protein_mass, " +
                            "standard_weight, " +
                            "obesity_level, " +
                            "body_type";


                    String placeholders =
                            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, " +
                            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";


                    String insertSql =
                            useOriginalId
                                    ?
                            "INSERT INTO body_metrics " +
                            "(metric_id, " + columns + ") " +
                            "VALUES (?, " + placeholders + ")"
                                    :
                            "INSERT INTO body_metrics " +
                            "(" + columns + ") " +
                            "VALUES (" + placeholders + ")";


                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            insertSql
                                    )
                    ) {

                        int parameter =
                                1;


                        if (
                                useOriginalId
                        ) {

                            statement.setInt(
                                    parameter++,
                                    originalId
                            );
                        }


                        setBodyMetricsValues(
                                statement,
                                parameter,
                                resultSet
                        );


                        statement.executeUpdate();
                    }
                }
            }


            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    "DELETE FROM deleted_body_metrics " +
                                    "WHERE recovery_id = ?"
                            )
            ) {

                statement.setInt(
                        1,
                        recoveryId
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
                    "Could not restore Body Metrics:"
            );


            e.printStackTrace();

            return false;


        } finally {

            closeQuietly(
                    connection
            );
        }
    }


    private void copyBodyMetricsToStatement(
            PreparedStatement statement,
            ResultSet source,
            boolean includeOriginalId)
            throws SQLException {

        int parameter =
                1;


        if (
                includeOriginalId
        ) {

            statement.setInt(
                    parameter++,
                    source.getInt(
                            "metric_id"
                    )
            );
        }


        setBodyMetricsValues(
                statement,
                parameter,
                source
        );
    }


    private void setBodyMetricsValues(
            PreparedStatement statement,
            int parameter,
            ResultSet source)
            throws SQLException {

        statement.setDate(
                parameter++,
                source.getDate(
                        "measurement_date"
                )
        );

        statement.setString(
                parameter++,
                source.getString(
                        "scale_source"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "weight"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "bmi"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "body_fat_percent"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "muscle_rate_percent"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "lean_body_mass"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "subcutaneous_fat_percent"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "visceral_fat"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "body_water_percent"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "skeletal_muscle_rate_percent"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "muscle_mass"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "bone_mass"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "protein_percent"
                )
        );

        statement.setInt(
                parameter++,
                source.getInt(
                        "basal_metabolism"
                )
        );

        statement.setInt(
                parameter++,
                source.getInt(
                        "body_age"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "body_fat_mass"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "water_content"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "protein_mass"
                )
        );

        statement.setBigDecimal(
                parameter++,
                source.getBigDecimal(
                        "standard_weight"
                )
        );

        statement.setString(
                parameter++,
                source.getString(
                        "obesity_level"
                )
        );

        statement.setString(
                parameter,
                source.getString(
                        "body_type"
                )
        );
    }


    public List<Object[]> getDeletedBodyMetrics() {

        List<Object[]> deleted =
                new ArrayList<>();


        String sql =
                """
                SELECT
                    recovery_id,
                    measurement_date,
                    deleted_at
                FROM deleted_body_metrics
                ORDER BY deleted_at DESC
                """;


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

                deleted.add(
                        new Object[] {
                                resultSet.getInt(
                                        "recovery_id"
                                ),
                                resultSet.getDate(
                                        "measurement_date"
                                ).toLocalDate(),
                                resultSet.getTimestamp(
                                        "deleted_at"
                                )
                        }
                );
            }


        } catch (SQLException e) {

            e.printStackTrace();
        }


        return deleted;
    }


    // =========================================================
    // SHARED HELPERS
    // =========================================================

    private boolean idAvailable(
            Connection connection,
            String tableName,
            String idColumn,
            int id)
            throws SQLException {

        String sql =
                "SELECT " + idColumn + " " +
                "FROM " + tableName + " " +
                "WHERE " + idColumn + " = ?";


        try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setInt(
                    1,
                    id
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                return !resultSet.next();
            }
        }
    }


    private void rollbackQuietly(
            Connection connection) {

        if (
                connection == null
        ) {

            return;
        }


        try {

            connection.rollback();

        } catch (SQLException ignored) {

        }
    }


    private void closeQuietly(
            Connection connection) {

        if (
                connection == null
        ) {

            return;
        }


        try {

            connection.close();

        } catch (SQLException ignored) {

        }
    }

}
