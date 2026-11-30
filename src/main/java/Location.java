import java.util.ArrayList;

public class Location {
    ArrayList<Meal> Meals;
    public boolean printMenuOneOpenMeal() {
        boolean oneOpenMeal = false;
        if (Meals != null) {
            for (int i = 0; i < Meals.size(); i++) {
                Meal meal = Meals.get(i);
                if (meal.Hours != null) {
                    System.out.println((i + 1) + ": " + meal.Name + " (" + meal.Status + ") " + meal.Hours);
                } else {
                    System.out.println((i + 1) + ": " + meal.Name + " (" + meal.Status + ") " + "No active hours given");
                }
                if (meal.Status.equals("Open")) {
                    oneOpenMeal = true;
                }
            }
        }
        return oneOpenMeal;
    }
}