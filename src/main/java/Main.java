import com.google.gson.Gson;
import java.time.LocalDate;
import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String[] locations = {"Earhart", "Ford", "Hillenbrand", "Wiley", "Windsor"};

        ArrayList<String> allergensList = new ArrayList<>(Arrays.asList("Coconut", "Eggs", "Fish", "Gluten", "Milk",
                "Peanuts", "Sesame", "Shellfish", "Soy", "Tree Nuts", "Not Vegetarian", "Not Vegan", "Wheat"));
        ArrayList<String> userAllergens = new ArrayList<>();

        ArrayList<NutritionGoal> nutritionGoals =
                new ArrayList<>(List.of(
                        new NutritionGoal("Calories"),
                        new NutritionGoal("Protein"),
                        new NutritionGoal("Total Carbohydrate"),
                        new NutritionGoal("Total fat")
                ));

        String locationName = selectLocation(scanner, locations);

        LocalDate date = selectDate(scanner);

        Gson parser = new Gson();
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest.Builder builder = HttpRequest.newBuilder();
        String link = "https://api.hfs.purdue.edu/menus/v2/locations/" + locationName + "/" + date;
        builder.uri(URI.create(link));
        builder.GET();
        HttpRequest request = builder.build();
        HttpResponse<String> response;
        try {
             response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            System.out.println("There was a connection issue." +
                    " Double check your internet connection or try again later.");
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("The thread running this application was requested to stop.");
            return;
        }

        if (response.statusCode() == 200) {
            Location location = parser.fromJson(response.body(), Location.class);
            if (!location.printMenuOneOpenMeal()) {
                System.out.println("No Open Meals");
            } else {
                Meal meal = selectMeal(scanner, location);
                meal.updateAllItemAllergens();
                meal.printMenu(userAllergens);
                ItemList itemList = new ItemList();
                while (true) {
                    System.out.println("Type 'options' to see options.");
                    String userInput = scanner.nextLine();
                    switch (userInput.toLowerCase()) {
                        case "options" -> {
                            System.out.println("Type 'view' to view an item's nutritional information.");
                            System.out.println("Type 'add' to add an item to your planned meal.");
                            System.out.println("Type 'print' to print the menu.");
                            System.out.println("Type 'exit' to close the application.");
                            System.out.println("Type 'meal' to see your meal so far.");
                            System.out.println("Type 'nutrition' to show your meal's nutrition.");
                            System.out.println("Type 'remove' to remove an item from your meal.");
                            System.out.println("Type 'servings' to change the servings of an item in your meal.");
                            System.out.println("Type 'add allergen' to add an allergen to the filter.");
                            System.out.println("Type 'remove allergen' to remove an allergen from the filter.");
                            System.out.println("Type 'allergens' to see list of current allergens filtered for.");
                            System.out.println("Type 'set goal' to set or update a nutritional goal.");
                            System.out.println("Type 'remove goal' to remove a nutritional goal.");
                            System.out.println("Type 'goals' to view your current nutritional goals.");
                            System.out.println("Type 'compare' to compare your meal's nutrition against your goals.");
                        }
                        case "print" -> {
                            meal.printMenu(userAllergens);
                        }
                        case "view" -> {
                            Item item = selectItem(scanner, meal);
                            try {
                                item.updateItem(parser, client);
                                if (!item.hasNutritionData()) {
                                    System.out.println("No nutrition data.");
                                } else {
                                    item.printNutritionData();
                                }
                            } catch (IOException e) {
                                System.out.println("IO exception. There was a network issue this time.");
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                System.out.println("Interrupted");
                            }
                        }
                        case "add" -> {
                            Item item = selectItem(scanner, meal);
                            ArrayList<Allergen> allergenViolations = new ArrayList<>();
                            boolean noAllergenInfo = false;
                            try {
                                allergenViolations = item.getAllergenViolations(userAllergens);
                            } catch (NoAllergenData e) {
                                noAllergenInfo = true;
                            }
                            if (noAllergenInfo || !allergenViolations.isEmpty()) {
                                try {
                                    verifyUserDecisionAllergicItem(scanner, allergenViolations);
                                } catch (UserChangesDecision e) {
                                    continue;
                                }
                            }
                            try {
                                item.updateItem(parser, client);
                                if (!item.hasNutritionData()) {
                                    System.out.println("No nutrition data. It will still be added to your meal.");
                                }
                                if (item.getServingSize() != null) {
                                    double servings = selectServings(scanner, item);
                                    itemList.addItem(item, servings, item.getServingSize());
                                } else {
                                    System.out.println("This item has incomplete serving size information");
                                    itemList.addItem(item, 1, item.getServingSize());
                                }
                            } catch (IOException e) {
                                System.out.println("IO exception. There was a network issue this time.");
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                System.out.println("Interrupted");
                            }
                        }
                        case "remove" -> {
                            if (itemList.itemEntries.isEmpty()) {
                                System.out.println("No items added yet.");
                                continue;
                            }
                            int i = selectItemEntryIndex(scanner, itemList);
                            itemList.itemEntries.remove(i);
                        }
                        case "servings" -> {
                            if (itemList.itemEntries.isEmpty()) {
                                System.out.println("No items added yet.");
                                continue;
                            }
                            int i = selectItemEntryIndex(scanner, itemList);
                            ItemEntry itemEntry = itemList.itemEntries.get(i);
                            itemEntry.servings = selectServings(scanner, itemEntry.item);
                        }
                        case "nutrition" -> {
                            itemList.updateCalculations();
                            itemList.printListNutrition();
                        }
                        case "meal" -> {
                            itemList.printList();
                        }
                        case "allergens" -> {
                            if (userAllergens.isEmpty()) {
                                System.out.println("Nothing added yet");
                                continue;
                            }
                            for (int i = 0; i < userAllergens.size(); i++) {
                                System.out.println((i + 1) + ": " + userAllergens.get(i));
                            }
                        }
                        case "add allergen" -> {
                            int i = selectAllergenIndex(scanner, allergensList);
                            if (userAllergens.contains(allergensList.get(i))) {
                                System.out.println("Allergen already added.");
                            } else {
                                userAllergens.add(allergensList.get(i));
                            }
                        }
                        case "remove allergen" -> {
                            if (userAllergens.isEmpty()) {
                                System.out.println("No allergens available to choose from.");
                                continue;
                            }
                            int i = selectAllergenIndex(scanner, userAllergens);
                            userAllergens.remove(i);
                            System.out.println("Allergen removed.");
                        }
                        case "set goal" -> {
                            NutritionGoal goal = selectGoal(scanner, nutritionGoals);
                            goal.setValue(selectValue(scanner, goal));
                        }
                        case "remove goal" -> {
                            NutritionGoal goal = selectGoal(scanner, nutritionGoals);
                            goal.setValue(null);
                        }
                        case "goals" -> {
                            printNutritionGoals(nutritionGoals);
                        }
                        case "compare" -> {
                            itemList.updateCalculations();
                            ArrayList<AggregateNutrient> aggregateNutrients = itemList.aggregateNutrients;
                            for (int i = 0; i < nutritionGoals.size(); i++) {
                                NutritionGoal goal = nutritionGoals.get(i);
                                for (int j = 0; j < aggregateNutrients.size(); j++) {
                                    AggregateNutrient aggregateNutrient = aggregateNutrients.get(j);
                                    if (aggregateNutrient.Name.equalsIgnoreCase(goal.Name)) {
                                        goal.compareGoals(aggregateNutrient);
                                    }
                                }
                            }
                            itemList.printNoNutritionItemList();
                        }
                        case "exit" -> {
                            return;
                        }
                        default -> {
                            System.out.println("Unrecognized command");
                        }
                    }
                }
            }
        } else {
            System.out.println(response.statusCode());
        }
        scanner.close();
    }
    public static String selectLocation(Scanner scanner, String[] locations) {
        for (int i = 0; i < locations.length; i++) {
            System.out.println((i + 1) + ": " + locations[i]);
        }
        String locationName;
        System.out.println("Enter the number for the location you want to choose");
        while (true) {
            String userInput = scanner.nextLine();
            try {
                locationName = locations[Integer.parseInt(userInput) - 1];
                return locationName;
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
            } catch (NullPointerException f) {
                System.out.println("Enter a number");
            } catch (ArrayIndexOutOfBoundsException g) {
                System.out.println("Invalid Index");
            }
        }
    }
    public static LocalDate selectDate(Scanner scanner) {
        while (true) {
            System.out.println("Enter a date in the format yyyy-MM-dd");
            String response = scanner.nextLine();
            try {
                return LocalDate.parse(response);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid Date");
            }
        }
    }
    public static Meal selectMeal(Scanner scanner, Location location) {
        while (true) {
            System.out.println("Type a number corresponding to the chosen meal");
            String userInput = scanner.nextLine();
            try {
                Meal meal = location.Meals.get(Integer.parseInt(userInput) - 1);
                if (meal == null || !meal.Status.equals("Open")) {
                    System.out.println("This meal session is closed. Pick another one");
                    continue;
                }
                return meal;
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
            } catch (NullPointerException f) {
                System.out.println("Enter a number");
            } catch (IndexOutOfBoundsException g) {
                System.out.println("Invalid Index");
            }
        }
    }
    public static Item selectItem(Scanner scanner, Meal meal) {
        while (true) {
            System.out.println("Type the station number followed by the item number. Example: a2");
            String userInput = scanner.nextLine();
            try {
                int stationNumber = userInput.charAt(0) - 'a';
                int itemNumber = Integer.parseInt(userInput.substring(1)) - 1;
                return meal.Stations.get(stationNumber).Items.get(itemNumber);
            } catch (NumberFormatException | NullPointerException | IndexOutOfBoundsException e) {
                System.out.println("Invalid Input");
            }

        }
    }
    public static double selectServings(Scanner scanner, Item item) {
        while (true) {
            String servingSize = item.getServingSize();
            System.out.println("This item has a serving size of '" + servingSize +"'.");
            System.out.println("Type the amount of servings you'd want.");
            String userInput = scanner.nextLine();
            try {
                double servings = Double.parseDouble(userInput);
                if (servings <= 0 || !Double.isFinite(servings)) {
                    throw new IllegalArgumentException();
                }
                return servings;
            } catch (NumberFormatException e) {
                System.out.println("Not a number.");
            } catch (NullPointerException e) {
                System.out.println("Enter a number.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid number.");
            }
        }
    }
    public static double selectValue(Scanner scanner, NutritionGoal goal) {
        while (true) {
            System.out.println("Enter your target value for " + goal.Name + ".");
            String userInput = scanner.nextLine();
            try {
                double value = Double.parseDouble(userInput);
                if (value <= 0 || !Double.isFinite(value)) {
                    throw new IllegalArgumentException();
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Not a number.");
            } catch (NullPointerException e) {
                System.out.println("Enter a number.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid number.");
            }
        }
    }
    public static NutritionGoal selectGoal(Scanner scanner, ArrayList<NutritionGoal> nutritionGoals) {
        printNutritionGoals(nutritionGoals);
        while (true) {
            System.out.println("Enter the number corresponding to the nutrient.");
            String userInput = scanner.nextLine();
            try {
                return nutritionGoals.get(Integer.parseInt(userInput) - 1);
            } catch (NumberFormatException e) {
                System.out.println("Not a number.");
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Invalid Index.");
            }
        }
    }
    private static void printNutritionGoals(ArrayList<NutritionGoal> nutritionGoals) {
        for (int i = 0; i < nutritionGoals.size(); i++) {
            NutritionGoal goal = nutritionGoals.get(i);
            System.out.println((i + 1) + ": " + goal.Name + ": " + (goal.Value == null ? "Not set" : goal.Value));
        }
    }
    public static int selectItemEntryIndex(Scanner scanner, ItemList itemList) {
        ArrayList<ItemEntry> itemEntries = itemList.itemEntries;
        while (true) {
            itemList.printList();
            System.out.println("Type a number corresponding to the item you want to select");
            String userInput = scanner.nextLine();
            try {
                int i = Integer.parseInt(userInput) - 1;
                ItemEntry itemEntry = itemEntries.get(i);
                return i;
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
            } catch (NullPointerException f) {
                System.out.println("Enter a number");
            } catch (IndexOutOfBoundsException g) {
                System.out.println("Invalid Index");
            }
        }
    }
    public static int selectAllergenIndex(Scanner scanner, ArrayList<String> allergens) {
        while (true) {
            for (int i = 0; i < allergens.size(); i++) {
                System.out.println((i + 1) + ": " + allergens.get(i));
            }
            String userInput = scanner.nextLine();
            try {
                int i = Integer.parseInt(userInput) - 1;
                String allergen = allergens.get(i);
                return i;
            } catch (NumberFormatException e) {
                System.out.println("Not a number");
            } catch (NullPointerException f) {
                System.out.println("Enter a number");
            } catch (IndexOutOfBoundsException g) {
                System.out.println("Invalid Index");
            }
        }
    }
    public static void verifyUserDecisionAllergicItem(Scanner scanner, ArrayList<Allergen> allergenViolations) throws UserChangesDecision {
        ArrayList<String> incompleteInfo = new ArrayList<>();
        ArrayList<String> completeInfo = new ArrayList<>();
        if (allergenViolations.isEmpty()) {
            System.out.println("This item has no allergen information.");
        } else {
            for (int i = 0; i < allergenViolations.size(); i++) {
                Allergen allergen = allergenViolations.get(i);
                if (allergen.Value == null) {
                    incompleteInfo.add(allergen.Name);
                } else {
                    completeInfo.add(allergen.Name);
                }
            }
            if (!incompleteInfo.isEmpty()) {
                System.out.print("Incomplete allergen info information for: ");
                String line = incompleteInfo.getFirst();
                for (int i = 1; i < incompleteInfo.size(); i++) {
                    line += ", " + incompleteInfo.get(i);
                }
                System.out.println(line);
            }
            if (!completeInfo.isEmpty()) {
                System.out.print("This Item has the allergens: ");
                String line = completeInfo.getFirst();
                for (int i = 1; i < completeInfo.size(); i++) {
                    line += ", " + completeInfo.get(i);
                }
                System.out.println(line);
            }
        }
        while (true) {
            System.out.println("Are you sure you want to add this item? [y,n]");
            String userInput = scanner.nextLine();
            if (userInput.equalsIgnoreCase("y")) {
                return;
            } else if (userInput.equalsIgnoreCase("n")) {
                throw new UserChangesDecision();
            }
        }
    }
}