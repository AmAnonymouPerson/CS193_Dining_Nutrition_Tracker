import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

public class Item {
    ArrayList<Nutrient> Nutrition;
    String Ingredients;
    String ID;
    String Name;
    ArrayList<Allergen> Allergens;
    boolean isUpdated;
    // Item nutrition info only pulled for from API when needed by the user.
    // Stores info to reuse later for calculations.
    public void updateItem(Gson parser, HttpClient client) throws IOException, InterruptedException {
        // Prevents multiple API requests when unnecessary.
        if (isUpdated) {
            return;
        }
        HttpRequest.Builder builder = HttpRequest.newBuilder();
        String link = "https://api.hfs.purdue.edu/menus/v2/items/" + ID;
        builder.uri(URI.create(link));
        builder.GET();
        HttpRequest request = builder.build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            Item item = parser.fromJson(response.body(), Item.class);
            this.Nutrition = item.Nutrition;
            this.Ingredients = item.Ingredients;
            isUpdated = true;
        } else {
            throw new IOException("Request failed: " + response.statusCode());
        }
    }
    public void printNutritionData() {
        System.out.println("Item: " + Name);
        for (int i = 0; i < Nutrition.size(); i++) {
            if (Nutrition.get(i) != null) {
                System.out.println((i + 1) + ": " + Nutrition.get(i).toString());
            }
        }
    }
    public String getServingSize() {
        if (this.Nutrition != null) {
            for (Nutrient nutrient : Nutrition) {
                if (nutrient.Name.equalsIgnoreCase("Serving Size")) {
                    return nutrient.LabelValue;
                }
            }

        }
        return null;
    }
    public boolean hasNutritionData() {
        return Nutrition != null && !Nutrition.isEmpty();
    }
    public void updateAllergens() {
        if (this.Allergens == null) {
            return;
        }
        for (Allergen allergen : this.Allergens) {
            if (allergen == null || allergen.Name == null) {
                continue;
            }
            // Standardize vegetarian and vegan entries so that true consistently
            // means a violation of the user's dietary restrictions.
            if (allergen.Name.equalsIgnoreCase("Vegetarian") ||
                    allergen.Name.equalsIgnoreCase("Vegan")) {
                allergen.Name = "Not " + allergen.Name;
                if (allergen.Value != null) {
                    allergen.Value = !allergen.Value;
                }
            }
        }
    }
    public ArrayList<Allergen> getAllergenViolations(ArrayList<String> allergens) throws NoAllergenData {
        ArrayList<Allergen> violations = new ArrayList<>();
        if (allergens.isEmpty()) {
            return violations;
        }
        if (this.Allergens == null || this.Allergens.isEmpty()) {
            throw new NoAllergenData();
        }
        for (String userAllergen : allergens) {
            boolean matchFound = false;
            for (Allergen itemAllergen : Allergens) {
                if (itemAllergen != null && itemAllergen.matchesName(userAllergen)) {
                    if (itemAllergen.Value == null || itemAllergen.Value == true) {
                        violations.add(itemAllergen);
                    }
                    matchFound = true;
                    break;
                }
            }
            // Catches items with no specific allergen entry for the user's allergens
            // No data doesn't get treated as confirmation that it's compliant for the user.
            if (!matchFound) {
                violations.add(new Allergen(userAllergen));
            }
        }
        return violations;
    }
}