import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("=== FITNESS TRACKER ===");

        System.out.print("Enter cardio machine: ");
        String machine = input.nextLine();

        System.out.print("Enter minutes: ");
        int minutes = input.nextInt();

        System.out.print("Enter calories burned: ");
        int caloriesBurned = input.nextInt();

        System.out.print("Enter workout date (YYYY-MM-DD): ");
        String dateInput = input.next();
        LocalDate workoutDate = LocalDate.parse(dateInput);

        Workout workout = new Workout(
                workoutDate,
                machine,
                minutes,
                caloriesBurned
        );

        WorkoutDAO workoutDAO = new WorkoutDAO();

          workoutDAO.saveWorkout(workout);
          int totalCalories =
        workoutDAO.getTotalCaloriesForDate(workoutDate);

        System.out.println(
        "Total calories burned on " +
        workoutDate + ": " + totalCalories
);

        input.close();
    }
}
