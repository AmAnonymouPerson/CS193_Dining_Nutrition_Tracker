import java.util.ArrayList;
import java.util.List;

public class ItemList {
    ArrayList<ItemEntry> itemEntries = new ArrayList<>();
    // Pre-written list of nutrients based on previously examined API requests for items.
    // This is to better catch items without entries for nutrients and flag them as incomplete.
    ArrayList<AggregateNutrient> aggregateNutrients = new ArrayList<>(List.of(
            new AggregateNutrient("Calories"),
            new AggregateNutrient("Total fat"),
            new AggregateNutrient("Saturated fat"),
            new AggregateNutrient("Cholesterol"),
            new AggregateNutrient("Sodium"),
            new AggregateNutrient("Total Carbohydrate"),
            new AggregateNutrient("Sugar"),
            new AggregateNutrient("Added Sugar"),
            new AggregateNutrient("Dietary Fiber"),
            new AggregateNutrient("Protein"),
            new AggregateNutrient("Calcium"),
            new AggregateNutrient("Iron")
    ));
    ArrayList<Integer> noNutritionEntries = new ArrayList<>();
    public void addItem(Item item, double servings, String servingSize) {
        if (item == null) {
            return;
        }
        ItemEntry itemEntry = new ItemEntry(item, servings, servingSize);
        itemEntries.add(itemEntry);
    }
    public void updateCalculations() {
        noNutritionEntries.clear();
        for (AggregateNutrient aggregateNutrient : aggregateNutrients) {
            aggregateNutrient.reset();
        }
        for (int i = 0; i < itemEntries.size(); i++) {
            ItemEntry itemEntry = itemEntries.get(i);
            Item item = itemEntry.item;
            if (!item.hasNutritionData()) {
                noNutritionEntries.add(i + 1);
                continue;
            }
            for (int j = 0; j < aggregateNutrients.size(); j++) {
                AggregateNutrient aggregateNutrient = aggregateNutrients.get(j);
                int index = item.Nutrition.indexOf(aggregateNutrient);
                if (index == -1) {
                    aggregateNutrient.markIncomplete(i + 1);
                } else {
                    Nutrient itemNutrient = item.Nutrition.get(index);
                    if (itemNutrient.Value != null) {
                        aggregateNutrient.Value += (itemEntry.servings * itemNutrient.Value);
                    } else {
                        aggregateNutrient.markIncomplete(i + 1);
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
        if (itemEntries.isEmpty()) {
            System.out.println("Nothing so far.");
            return;
        }
        for (int i = 0; i < aggregateNutrients.size(); i++) {
            AggregateNutrient aggregateNutrient = aggregateNutrients.get(i);
            System.out.println(aggregateNutrient.Name + ": " + String.format("%.2f", aggregateNutrient.Value) +
                    " (" + aggregateNutrient.LabelValue + ")");
            if (!aggregateNutrient.nutritionReady) {
                System.out.print("(^) No nutritional value for items: ");
                String line = String.valueOf(aggregateNutrient.incompleteItemList.getFirst());
                for (int j = 1; j < aggregateNutrient.incompleteItemList.size(); j++) {
                    line += ", " + aggregateNutrient.incompleteItemList.get(j);
                }
                System.out.println(line);
            }
        }
        printNoNutritionItemList();
    }
    public void printNoNutritionItemList() {
        if (!noNutritionEntries.isEmpty()) {
            System.out.print("These items had no nutritional information at all: ");
            String line = String.valueOf(noNutritionEntries.getFirst());
            for (int j = 1; j < noNutritionEntries.size(); j++) {
                line += ", " + noNutritionEntries.get(j);
            }
            System.out.println(line);
        }
    }

}