import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;


public class BodyMetricsDAO {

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
    // SAVE BODY METRICS
    // =========================================================

    public boolean saveBodyMetrics(
            BodyMetrics metrics) {

        String sql =
                "INSERT INTO body_metrics (" +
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
                "body_type" +
                ") VALUES (" +
                "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?" +
                ")";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            setBodyMetricsParameters(
                    statement,
                    metrics
            );


            return statement.executeUpdate()
                    ==
                    1;


        } catch (SQLException e) {

            System.err.println(
                    "Could not save body metrics:"
            );


            e.printStackTrace();


            return false;
        }
    }


    // =========================================================
    // UPDATE BODY METRICS
    // =========================================================

    public boolean updateBodyMetrics(
            BodyMetrics metrics) {

        String sql =
                "UPDATE body_metrics SET " +
                "measurement_date = ?, " +
                "scale_source = ?, " +
                "weight = ?, " +
                "bmi = ?, " +
                "body_fat_percent = ?, " +
                "muscle_rate_percent = ?, " +
                "lean_body_mass = ?, " +
                "subcutaneous_fat_percent = ?, " +
                "visceral_fat = ?, " +
                "body_water_percent = ?, " +
                "skeletal_muscle_rate_percent = ?, " +
                "muscle_mass = ?, " +
                "bone_mass = ?, " +
                "protein_percent = ?, " +
                "basal_metabolism = ?, " +
                "body_age = ?, " +
                "body_fat_mass = ?, " +
                "water_content = ?, " +
                "protein_mass = ?, " +
                "standard_weight = ?, " +
                "obesity_level = ?, " +
                "body_type = ? " +
                "WHERE metric_id = ?";


        try (
                Connection connection =
                        getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            setBodyMetricsParameters(
                    statement,
                    metrics
            );


            statement.setInt(
                    23,
                    metrics.getMetricId()
            );


            return statement.executeUpdate()
                    ==
                    1;


        } catch (SQLException e) {

            System.err.println(
                    "Could not update body metrics:"
            );


            e.printStackTrace();


            return false;
        }
    }


    // =========================================================
    // DELETE BODY METRICS
    // =========================================================

    public boolean deleteBodyMetrics(
            int metricId) {

        // =====================================================
        // BACK UP TO TRASH FIRST
        // =====================================================

        boolean backedUp =
                recoveryDAO
                        .backupBodyMetrics(
                                metricId
                        );


        if (
                !backedUp
        ) {

            System.err.println(
                    "Delete cancelled: could not back up " +
                    "Body Metrics record " +
                    metricId +
                    " to Trash."
            );

            return false;
        }


        String sql =
                "DELETE FROM body_metrics " +
                "WHERE metric_id = ?";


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
                    metricId
            );


            boolean deleted =
                    statement.executeUpdate()
                            ==
                    1;


            if (
                    deleted
            ) {

                System.out.println(
                        "Body Metrics record " +
                        metricId +
                        " moved to Trash."
                );
            }


            return deleted;


        } catch (SQLException e) {

            System.err.println(
                    "Could not delete body metrics:"
            );


            e.printStackTrace();


            return false;
        }
    }


    // =========================================================
    // GET BODY METRICS BY DATE + SCALE
    // =========================================================

    public BodyMetrics getBodyMetricsByDateAndScale(
            LocalDate date,
            String scaleSource) {

        String sql =
                baseSelect()
                        +
                "WHERE measurement_date = ? " +
                "AND scale_source = ?";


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


            statement.setString(
                    2,
                    scaleSource
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (
                        resultSet.next()
                ) {

                    return createBodyMetrics(
                            resultSet
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve body metrics for "
                            +
                    date
                            +
                    " / "
                            +
                    scaleSource
            );


            e.printStackTrace();
        }


        return null;
    }


    // =========================================================
    // GET ALL BODY METRICS FOR ONE DATE
    // =========================================================

    public List<BodyMetrics> getBodyMetricsByDate(
            LocalDate date) {

        List<BodyMetrics> metrics =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE measurement_date = ? "
                        +
                "ORDER BY scale_source ASC";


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

                    metrics.add(
                            createBodyMetrics(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve body metrics for "
                            +
                    date
            );


            e.printStackTrace();
        }


        return metrics;
    }


    // =========================================================
    // GET ALL BODY METRICS
    // =========================================================

    public List<BodyMetrics> getAllBodyMetrics() {

        List<BodyMetrics> metrics =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "ORDER BY measurement_date ASC, scale_source ASC";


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

                metrics.add(
                        createBodyMetrics(
                                resultSet
                        )
                );
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve body metrics:"
            );


            e.printStackTrace();
        }


        return metrics;
    }


    // =========================================================
    // GET BODY METRICS BY SCALE
    // =========================================================

    public List<BodyMetrics> getBodyMetricsByScale(
            String scaleSource) {

        List<BodyMetrics> metrics =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE scale_source = ? "
                        +
                "ORDER BY measurement_date ASC";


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
                    scaleSource
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (
                        resultSet.next()
                ) {

                    metrics.add(
                            createBodyMetrics(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve Body Metrics for scale "
                            +
                    scaleSource
            );


            e.printStackTrace();
        }


        return metrics;
    }


    // =========================================================
    // GET BODY METRICS BETWEEN DATES
    // =========================================================

    public List<BodyMetrics> getBodyMetricsBetweenDates(
            LocalDate startDate,
            LocalDate endDate) {

        List<BodyMetrics> metrics =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE measurement_date BETWEEN ? AND ? "
                        +
                "ORDER BY measurement_date ASC, scale_source ASC";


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
                            startDate
                    )
            );


            statement.setDate(
                    2,
                    Date.valueOf(
                            endDate
                    )
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (
                        resultSet.next()
                ) {

                    metrics.add(
                            createBodyMetrics(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve body metrics between dates:"
            );


            e.printStackTrace();
        }


        return metrics;
    }


    // =========================================================
    // GET BODY METRICS BETWEEN DATES FOR ONE SCALE
    // =========================================================

    public List<BodyMetrics> getBodyMetricsBetweenDatesForScale(
            LocalDate startDate,
            LocalDate endDate,
            String scaleSource) {

        List<BodyMetrics> metrics =
                new ArrayList<>();


        String sql =
                baseSelect()
                        +
                "WHERE measurement_date BETWEEN ? AND ? "
                        +
                "AND scale_source = ? "
                        +
                "ORDER BY measurement_date ASC";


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
                            startDate
                    )
            );


            statement.setDate(
                    2,
                    Date.valueOf(
                            endDate
                    )
            );


            statement.setString(
                    3,
                    scaleSource
            );


            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (
                        resultSet.next()
                ) {

                    metrics.add(
                            createBodyMetrics(
                                    resultSet
                            )
                    );
                }
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not retrieve body metrics between dates for "
                            +
                    scaleSource
            );


            e.printStackTrace();
        }


        return metrics;
    }


    // =========================================================
    // COUNT RECORDS
    // =========================================================

    public int getBodyMetricsCount() {

        String sql =
                "SELECT COUNT(*) " +
                "FROM body_metrics";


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

            if (
                    resultSet.next()
            ) {

                return resultSet.getInt(
                        1
                );
            }


        } catch (SQLException e) {

            System.err.println(
                    "Could not count body metric records:"
            );


            e.printStackTrace();
        }


        return 0;
    }


    // =========================================================
    // BASE SELECT
    // =========================================================

    private String baseSelect() {

        return
                "SELECT " +
                "metric_id, " +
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
                "body_type " +
                "FROM body_metrics ";
    }


    // =========================================================
    // CREATE BODY METRICS OBJECT
    // =========================================================

    private BodyMetrics createBodyMetrics(
            ResultSet resultSet)
            throws SQLException {

        return new BodyMetrics(

                resultSet.getInt(
                        "metric_id"
                ),

                resultSet
                        .getDate(
                                "measurement_date"
                        )
                        .toLocalDate(),

                resultSet.getString(
                        "scale_source"
                ),

                resultSet.getDouble(
                        "weight"
                ),

                resultSet.getDouble(
                        "bmi"
                ),

                resultSet.getDouble(
                        "body_fat_percent"
                ),

                resultSet.getDouble(
                        "muscle_rate_percent"
                ),

                resultSet.getDouble(
                        "lean_body_mass"
                ),

                resultSet.getDouble(
                        "subcutaneous_fat_percent"
                ),

                resultSet.getDouble(
                        "visceral_fat"
                ),

                resultSet.getDouble(
                        "body_water_percent"
                ),

                resultSet.getDouble(
                        "skeletal_muscle_rate_percent"
                ),

                resultSet.getDouble(
                        "muscle_mass"
                ),

                resultSet.getDouble(
                        "bone_mass"
                ),

                resultSet.getDouble(
                        "protein_percent"
                ),

                resultSet.getInt(
                        "basal_metabolism"
                ),

                resultSet.getInt(
                        "body_age"
                ),

                resultSet.getDouble(
                        "body_fat_mass"
                ),

                resultSet.getDouble(
                        "water_content"
                ),

                resultSet.getDouble(
                        "protein_mass"
                ),

                resultSet.getDouble(
                        "standard_weight"
                ),

                resultSet.getString(
                        "obesity_level"
                ),

                resultSet.getString(
                        "body_type"
                )
        );
    }


    // =========================================================
    // SET INSERT / UPDATE PARAMETERS
    // =========================================================

    private void setBodyMetricsParameters(
            PreparedStatement statement,
            BodyMetrics metrics)
            throws SQLException {

        statement.setDate(
                1,
                Date.valueOf(
                        metrics.getMeasurementDate()
                )
        );


        statement.setString(
                2,
                metrics.getScaleSource()
        );


        statement.setDouble(
                3,
                metrics.getWeight()
        );


        statement.setDouble(
                4,
                metrics.getBmi()
        );


        statement.setDouble(
                5,
                metrics.getBodyFatPercent()
        );


        statement.setDouble(
                6,
                metrics.getMuscleRatePercent()
        );


        statement.setDouble(
                7,
                metrics.getLeanBodyMass()
        );


        statement.setDouble(
                8,
                metrics.getSubcutaneousFatPercent()
        );


        statement.setDouble(
                9,
                metrics.getVisceralFat()
        );


        statement.setDouble(
                10,
                metrics.getBodyWaterPercent()
        );


        statement.setDouble(
                11,
                metrics.getSkeletalMuscleRatePercent()
        );


        statement.setDouble(
                12,
                metrics.getMuscleMass()
        );


        statement.setDouble(
                13,
                metrics.getBoneMass()
        );


        statement.setDouble(
                14,
                metrics.getProteinPercent()
        );


        statement.setInt(
                15,
                metrics.getBasalMetabolism()
        );


        statement.setInt(
                16,
                metrics.getBodyAge()
        );


        statement.setDouble(
                17,
                metrics.getBodyFatMass()
        );


        statement.setDouble(
                18,
                metrics.getWaterContent()
        );


        statement.setDouble(
                19,
                metrics.getProteinMass()
        );


        statement.setDouble(
                20,
                metrics.getStandardWeight()
        );


        statement.setString(
                21,
                metrics.getObesityLevel()
        );


        statement.setString(
                22,
                metrics.getBodyType()
        );
    }
}
