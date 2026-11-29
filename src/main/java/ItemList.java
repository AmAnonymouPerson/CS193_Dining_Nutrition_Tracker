import java.util.ArrayList;

public class ItemList {
    ArrayList<ItemEntry> itemEntries = new ArrayList<>();
    ArrayList<Nutrient> nutrients = new ArrayList<>();
    ArrayList<Integer> nutritionIncompleteEntries = new ArrayList<>();
    public void addItem(Item item, double servings, String servingSize) {
        if (item == null) {
            return;
        }
        ItemEntry itemEntry = new ItemEntry(item, servings, servingSize);
        itemEntries.add(itemEntry);
    }
    public void updateCalculations() {
        nutrients.clear();
        nutritionIncompleteEntries.clear();
        for (int i = 0; i < itemEntries.size(); i++) {
            ItemEntry itemEntry = itemEntries.get(i);
            Item item = itemEntry.item;
            if (item.Nutrition == null) {
                item.NutritionReady = false;
                nutritionIncompleteEntries.add(i + 1);
                continue;
            }
            for (int j = 0; j < item.Nutrition.size(); j++) {
                Nutrient itemNutrient = item.Nutrition.get(j);
                if (!nutrients.contains(itemNutrient)) {
                    nutrients.add(new Nutrient(itemNutrient.Name));
                }
                for (int k = 0; k < nutrients.size(); k++) {
                    Nutrient listNutrient = nutrients.get(k);
                    if (itemNutrient.equals(listNutrient)) {
                        if (itemNutrient.Value != null) {
                            listNutrient.Value += (itemEntry.servings * itemNutrient.Value);
                            break;
                        } else {
                            itemNutrient.nutritionReady = false;
                            itemNutrient.incompleteItemList.add(i + 1);
                        }
                    }
                }
            }
        }
    }
    public void printList() {
        if (itemEntries.isEmpty()) {
            System.out.println("Nothing so far.");
        }
        for (int i = 0; i < itemEntries.size(); i++) {
            ItemEntry itemEntry = itemEntries.get(i);
            String itemDescriptor = (i + 1) + ": " + itemEntry.item.Name;
            String servingDescriptor = (itemEntry.servingSize == null ?
                    " (No Serving size given)" :
                    " (" + itemEntry.servingSize + ") " + String.format("%.2f", itemEntry.servings));
            System.out.println(itemDescriptor + servingDescriptor);
        }
    }
    public void printListNutrition() {
        if (nutrients.isEmpty()) {
            System.out.println("Nothing so far.");
        }
        for (int i = 0; i < nutrients.size(); i++) {
            Nutrient nutrient = nutrients.get(i);
            nutrient.updateLabelValue();
            System.out.println(nutrient.Name + ": " + String.format("%.2f", nutrient.Value) +
                    " (" + nutrient.LabelValue + ")");
            if (!nutrient.nutritionReady) {
                System.out.print("(^) No nutritional value for items: ");
                String line = String.valueOf(nutrient.incompleteItemList.getFirst());
                for (int j = 1; j < nutrient.incompleteItemList.size(); j++) {
                    line += ", " + nutrient.incompleteItemList.get(j);
                }
                System.out.println(line);
            }
        }
        if (!nutritionIncompleteEntries.isEmpty()) {
            System.out.print("These items had no nutritional information at all: ");
            String line = String.valueOf(nutritionIncompleteEntries.getFirst());
            for (int j = 1; j < nutritionIncompleteEntries.size(); j++) {
                line += ", " + nutritionIncompleteEntries.get(j);
            }
            System.out.println(line);
        }
    }

}