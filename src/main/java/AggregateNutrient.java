import java.util.ArrayList;
// New class for the aggregate nutrients since they represent something different: totals over items.
// Separates the responsibility of tracking completion and incomplete items from the item's nutrient class.
public class AggregateNutrient extends Nutrient{
    boolean nutritionReady = true;
    ArrayList<Integer> incompleteItemList = new ArrayList<>();
    public AggregateNutrient (String Name) {
        super();
        super.Name = Name;
        super.Value = 0.0;
        super.updateLabelValue();
    }
    public void reset() {
        this.Value = 0.0;
        this.nutritionReady = true;
        this.incompleteItemList.clear();
    }
    public void markIncomplete(int itemIndex) {
        this.nutritionReady = false;
        this.incompleteItemList.add(itemIndex);
    }
}
