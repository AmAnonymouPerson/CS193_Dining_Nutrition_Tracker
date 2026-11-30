// Separate class for items the user adds to their meal.
// This makes it easier to track servings and separates the distinct responsibilities.
public class ItemEntry {
    Item item;
    double servings;
    String servingSize;
    public ItemEntry(Item item, double servings, String servingSize) {
        this.item = item;
        this.servings = servings;
        this.servingSize = servingSize;
    }
}