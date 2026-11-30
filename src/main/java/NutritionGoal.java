public class NutritionGoal {
    String Name;
    Double Value;

    public NutritionGoal(String Name) {
        this.Name = Name;
        this.Value = null;
    }

    public void setValue(Double Value) {
        this.Value = Value;
    }

    public void compareGoals(AggregateNutrient aggregateNutrient) {
        if (this.Value == null) {
            return;
        }
        System.out.println(this.Name + ": " +
                String.format("%.2f", this.Value) + " " + aggregateNutrient.LabelValue);
        System.out.println("Meal total amount: " +
                String.format("%.2f", aggregateNutrient.Value) + " " + aggregateNutrient.LabelValue);
        double percentage = aggregateNutrient.Value / this.Value * 100;
        System.out.println("Percentage of target: " + String.format("%.2f%%", percentage) +
                (percentage >= 100 ? " (Target reached)" : " (Below target)"));
        if (!aggregateNutrient.incompleteItemList.isEmpty()) {
            System.out.print("Items with incomplete information: ");

            String line = String.valueOf(aggregateNutrient.incompleteItemList.getFirst());
            for (int i = 1; i < aggregateNutrient.incompleteItemList.size(); i++) {
                line += ", " + aggregateNutrient.incompleteItemList.get(i);
            }
            System.out.println(line);
        }
    }
}