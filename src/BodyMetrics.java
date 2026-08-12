import java.time.LocalDate;

public class BodyMetrics {

    // =========================================================
    // FIELDS
    // =========================================================

    private int metricId;

    private LocalDate measurementDate;

    // NEW - identifies which scale produced the measurement
    private String scaleSource;

    private double weight;
    private double bmi;

    private double bodyFatPercent;
    private double muscleRatePercent;

    private double leanBodyMass;

    private double subcutaneousFatPercent;
    private double visceralFat;

    private double bodyWaterPercent;
    private double skeletalMuscleRatePercent;

    private double muscleMass;
    private double boneMass;

    private double proteinPercent;

    private int basalMetabolism;
    private int bodyAge;

    private double bodyFatMass;
    private double waterContent;
    private double proteinMass;

    private double standardWeight;

    private String obesityLevel;
    private String bodyType;


    // =========================================================
    // CONSTRUCTOR - NEW RECORD
    // =========================================================

    public BodyMetrics(

            LocalDate measurementDate,
            String scaleSource,

            double weight,
            double bmi,

            double bodyFatPercent,
            double muscleRatePercent,

            double leanBodyMass,

            double subcutaneousFatPercent,
            double visceralFat,

            double bodyWaterPercent,
            double skeletalMuscleRatePercent,

            double muscleMass,
            double boneMass,

            double proteinPercent,

            int basalMetabolism,
            int bodyAge,

            double bodyFatMass,
            double waterContent,
            double proteinMass,

            double standardWeight,

            String obesityLevel,
            String bodyType) {

        this.measurementDate =
                measurementDate;

        this.scaleSource =
                scaleSource;

        this.weight =
                weight;

        this.bmi =
                bmi;

        this.bodyFatPercent =
                bodyFatPercent;

        this.muscleRatePercent =
                muscleRatePercent;

        this.leanBodyMass =
                leanBodyMass;

        this.subcutaneousFatPercent =
                subcutaneousFatPercent;

        this.visceralFat =
                visceralFat;

        this.bodyWaterPercent =
                bodyWaterPercent;

        this.skeletalMuscleRatePercent =
                skeletalMuscleRatePercent;

        this.muscleMass =
                muscleMass;

        this.boneMass =
                boneMass;

        this.proteinPercent =
                proteinPercent;

        this.basalMetabolism =
                basalMetabolism;

        this.bodyAge =
                bodyAge;

        this.bodyFatMass =
                bodyFatMass;

        this.waterContent =
                waterContent;

        this.proteinMass =
                proteinMass;

        this.standardWeight =
                standardWeight;

        this.obesityLevel =
                obesityLevel;

        this.bodyType =
                bodyType;
    }


    // =========================================================
    // CONSTRUCTOR - EXISTING DATABASE RECORD
    // =========================================================

    public BodyMetrics(

            int metricId,

            LocalDate measurementDate,
            String scaleSource,

            double weight,
            double bmi,

            double bodyFatPercent,
            double muscleRatePercent,

            double leanBodyMass,

            double subcutaneousFatPercent,
            double visceralFat,

            double bodyWaterPercent,
            double skeletalMuscleRatePercent,

            double muscleMass,
            double boneMass,

            double proteinPercent,

            int basalMetabolism,
            int bodyAge,

            double bodyFatMass,
            double waterContent,
            double proteinMass,

            double standardWeight,

            String obesityLevel,
            String bodyType) {

        this.metricId =
                metricId;

        this.measurementDate =
                measurementDate;

        this.scaleSource =
                scaleSource;

        this.weight =
                weight;

        this.bmi =
                bmi;

        this.bodyFatPercent =
                bodyFatPercent;

        this.muscleRatePercent =
                muscleRatePercent;

        this.leanBodyMass =
                leanBodyMass;

        this.subcutaneousFatPercent =
                subcutaneousFatPercent;

        this.visceralFat =
                visceralFat;

        this.bodyWaterPercent =
                bodyWaterPercent;

        this.skeletalMuscleRatePercent =
                skeletalMuscleRatePercent;

        this.muscleMass =
                muscleMass;

        this.boneMass =
                boneMass;

        this.proteinPercent =
                proteinPercent;

        this.basalMetabolism =
                basalMetabolism;

        this.bodyAge =
                bodyAge;

        this.bodyFatMass =
                bodyFatMass;

        this.waterContent =
                waterContent;

        this.proteinMass =
                proteinMass;

        this.standardWeight =
                standardWeight;

        this.obesityLevel =
                obesityLevel;

        this.bodyType =
                bodyType;
    }


    // =========================================================
    // GETTERS
    // =========================================================

    public int getMetricId() {

        return metricId;
    }


    public LocalDate getMeasurementDate() {

        return measurementDate;
    }


    public String getScaleSource() {

        return scaleSource;
    }


    public double getWeight() {

        return weight;
    }


    public double getBmi() {

        return bmi;
    }


    public double getBodyFatPercent() {

        return bodyFatPercent;
    }


    public double getMuscleRatePercent() {

        return muscleRatePercent;
    }


    public double getLeanBodyMass() {

        return leanBodyMass;
    }


    public double getSubcutaneousFatPercent() {

        return subcutaneousFatPercent;
    }


    public double getVisceralFat() {

        return visceralFat;
    }


    public double getBodyWaterPercent() {

        return bodyWaterPercent;
    }


    public double getSkeletalMuscleRatePercent() {

        return skeletalMuscleRatePercent;
    }


    public double getMuscleMass() {

        return muscleMass;
    }


    public double getBoneMass() {

        return boneMass;
    }


    public double getProteinPercent() {

        return proteinPercent;
    }


    public int getBasalMetabolism() {

        return basalMetabolism;
    }


    public int getBodyAge() {

        return bodyAge;
    }


    public double getBodyFatMass() {

        return bodyFatMass;
    }


    public double getWaterContent() {

        return waterContent;
    }


    public double getProteinMass() {

        return proteinMass;
    }


    public double getStandardWeight() {

        return standardWeight;
    }


    public String getObesityLevel() {

        return obesityLevel;
    }


    public String getBodyType() {

        return bodyType;
    }


    // =========================================================
    // SETTERS
    // =========================================================

    public void setMetricId(
            int metricId) {

        this.metricId =
                metricId;
    }


    public void setMeasurementDate(
            LocalDate measurementDate) {

        this.measurementDate =
                measurementDate;
    }


    public void setScaleSource(
            String scaleSource) {

        this.scaleSource =
                scaleSource;
    }


    public void setWeight(
            double weight) {

        this.weight =
                weight;
    }


    public void setBmi(
            double bmi) {

        this.bmi =
                bmi;
    }


    public void setBodyFatPercent(
            double bodyFatPercent) {

        this.bodyFatPercent =
                bodyFatPercent;
    }


    public void setMuscleRatePercent(
            double muscleRatePercent) {

        this.muscleRatePercent =
                muscleRatePercent;
    }


    public void setLeanBodyMass(
            double leanBodyMass) {

        this.leanBodyMass =
                leanBodyMass;
    }


    public void setSubcutaneousFatPercent(
            double subcutaneousFatPercent) {

        this.subcutaneousFatPercent =
                subcutaneousFatPercent;
    }


    public void setVisceralFat(
            double visceralFat) {

        this.visceralFat =
                visceralFat;
    }


    public void setBodyWaterPercent(
            double bodyWaterPercent) {

        this.bodyWaterPercent =
                bodyWaterPercent;
    }


    public void setSkeletalMuscleRatePercent(
            double skeletalMuscleRatePercent) {

        this.skeletalMuscleRatePercent =
                skeletalMuscleRatePercent;
    }


    public void setMuscleMass(
            double muscleMass) {

        this.muscleMass =
                muscleMass;
    }


    public void setBoneMass(
            double boneMass) {

        this.boneMass =
                boneMass;
    }


    public void setProteinPercent(
            double proteinPercent) {

        this.proteinPercent =
                proteinPercent;
    }


    public void setBasalMetabolism(
            int basalMetabolism) {

        this.basalMetabolism =
                basalMetabolism;
    }


    public void setBodyAge(
            int bodyAge) {

        this.bodyAge =
                bodyAge;
    }


    public void setBodyFatMass(
            double bodyFatMass) {

        this.bodyFatMass =
                bodyFatMass;
    }


    public void setWaterContent(
            double waterContent) {

        this.waterContent =
                waterContent;
    }


    public void setProteinMass(
            double proteinMass) {

        this.proteinMass =
                proteinMass;
    }


    public void setStandardWeight(
            double standardWeight) {

        this.standardWeight =
                standardWeight;
    }


    public void setObesityLevel(
            String obesityLevel) {

        this.obesityLevel =
                obesityLevel;
    }


    public void setBodyType(
            String bodyType) {

        this.bodyType =
                bodyType;
    }
}
