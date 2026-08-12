import java.time.LocalDate;

public class WeightTraining {

    private int detailId;
    private int weightWorkoutId;

    private LocalDate workoutDate;
    private String exercise;

    private double leftWeight;
    private double rightWeight;
    private double barWeight;
    private double totalWeight;

    private int sets;
    private int reps;

    private String bandResistance;
    private String equipment;

    private double assistanceWeight;


    // =========================================================
    // STANDARD WEIGHTS
    // =========================================================

    public WeightTraining(
            LocalDate workoutDate,
            String exercise,
            double leftWeight,
            double rightWeight,
            double barWeight,
            int sets,
            int reps) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                leftWeight;

        this.rightWeight =
                rightWeight;

        this.barWeight =
                barWeight;

        this.totalWeight =
                leftWeight
                        +
                rightWeight
                        +
                barWeight;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                null;

        this.equipment =
                "Weights";

        this.assistanceWeight =
                0.0;
    }


    // =========================================================
    // RESISTANCE BAND
    // =========================================================

    public WeightTraining(
            LocalDate workoutDate,
            String exercise,
            String bandResistance,
            int sets,
            int reps) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                0.0;

        this.rightWeight =
                0.0;

        this.barWeight =
                0.0;

        this.totalWeight =
                0.0;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                bandResistance;

        this.equipment =
                "Resistance Band";

        this.assistanceWeight =
                0.0;
    }


    // =========================================================
    // BODY WEIGHT
    // =========================================================

    public WeightTraining(
            LocalDate workoutDate,
            String exercise,
            int sets,
            int reps) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                0.0;

        this.rightWeight =
                0.0;

        this.barWeight =
                0.0;

        this.totalWeight =
                0.0;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                null;

        this.equipment =
                "Body Weight";

        this.assistanceWeight =
                0.0;
    }


    // =========================================================
    // CABLE MACHINE
    // =========================================================

    public WeightTraining(
            LocalDate workoutDate,
            String exercise,
            double leftWeight,
            double rightWeight,
            int sets,
            int reps,
            boolean cableMachine) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                leftWeight;

        this.rightWeight =
                rightWeight;

        this.barWeight =
                0.0;

        this.totalWeight =
                leftWeight
                        +
                rightWeight;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                null;

        this.equipment =
                "Cable Machine";

        this.assistanceWeight =
                0.0;
    }


    // =========================================================
    // ASSISTED MACHINE
    // =========================================================

    public WeightTraining(
            LocalDate workoutDate,
            String exercise,
            double assistanceWeight,
            int sets,
            int reps,
            boolean assistedMachine,
            boolean assistedMarker) {

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                0.0;

        this.rightWeight =
                0.0;

        this.barWeight =
                0.0;

        this.totalWeight =
                0.0;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                null;

        this.equipment =
                "Assisted Machine";

        this.assistanceWeight =
                assistanceWeight;
    }


    // =========================================================
    // DATABASE ENTRY
    // =========================================================

    public WeightTraining(
            int detailId,
            int weightWorkoutId,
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

        this.detailId =
                detailId;

        this.weightWorkoutId =
                weightWorkoutId;

        this.workoutDate =
                workoutDate;

        this.exercise =
                exercise;

        this.leftWeight =
                leftWeight;

        this.rightWeight =
                rightWeight;

        this.barWeight =
                barWeight;

        this.totalWeight =
                totalWeight;

        this.sets =
                sets;

        this.reps =
                reps;

        this.bandResistance =
                bandResistance;


        if (
                equipment == null
                        ||
                equipment
                        .trim()
                        .isEmpty()
        ) {

            this.equipment =
                    "Weights";

        } else {

            this.equipment =
                    equipment;
        }


        this.assistanceWeight =
                assistanceWeight;
    }


    // =========================================================
    // GETTERS
    // =========================================================

    public int getDetailId() {

        return detailId;
    }


    public int getWeightId() {

        return detailId;
    }


    public int getWeightWorkoutId() {

        return weightWorkoutId;
    }


    public LocalDate getWorkoutDate() {

        return workoutDate;
    }


    public String getExercise() {

        return exercise;
    }


    public double getLeftWeight() {

        return leftWeight;
    }


    public double getRightWeight() {

        return rightWeight;
    }


    public double getBarWeight() {

        return barWeight;
    }


    public double getPlateWeight() {

        return leftWeight
                +
                rightWeight;
    }


    public double getTotalWeight() {

        return totalWeight;
    }


    public int getSets() {

        return sets;
    }


    public int getReps() {

        return reps;
    }


    public String getBandResistance() {

        return bandResistance;
    }


    public String getEquipment() {

        return equipment;
    }


    public double getAssistanceWeight() {

        return assistanceWeight;
    }


    // =========================================================
    // EQUIPMENT HELPERS
    // =========================================================

    public boolean isResistanceBand() {

        return "Resistance Band"
                .equalsIgnoreCase(
                        equipment
                );
    }


    public boolean isBodyWeight() {

        return "Body Weight"
                .equalsIgnoreCase(
                        equipment
                );
    }


    public boolean isWeights() {

        return "Weights"
                .equalsIgnoreCase(
                        equipment
                );
    }


    public boolean isCableMachine() {

        return "Cable Machine"
                .equalsIgnoreCase(
                        equipment
                );
    }


    public boolean isAssistedMachine() {

        return "Assisted Machine"
                .equalsIgnoreCase(
                        equipment
                );
    }
}
