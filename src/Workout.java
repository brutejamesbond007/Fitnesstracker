import java.time.LocalDate;

public class Workout {

    private LocalDate workoutDate;
    private String machine;
    private int minutes;
    private int caloriesBurned;

    public Workout(LocalDate workoutDate, String machine,
                   int minutes, int caloriesBurned) {

        this.workoutDate = workoutDate;
        this.machine = machine;
        this.minutes = minutes;
        this.caloriesBurned = caloriesBurned;
    }

    public LocalDate getWorkoutDate() {
        return workoutDate;
    }

    public String getMachine() {
        return machine;
    }

    public int getMinutes() {
        return minutes;
    }

    public int getCaloriesBurned() {
        return caloriesBurned;
    }
}
