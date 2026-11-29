import java.util.ArrayList;

public class Meal {
    String ID;
    String Name;
    Integer Order;
    String Status;
    String Type;
    Hours Hours;
    String Notes;
    ArrayList<Station> Stations;
    public void printMenu(ArrayList<String> allergens) {
        System.out.println("Menu: ");
        for (int i = 0; i < Stations.size(); i++) {
            Station station = Stations.get(i);
            if (station == null) {
                continue;
            }
            char label = (char) ('a' + i);
            System.out.println("Station '" + label + "': " + station.Name);
            for (int j = 0; j < station.Items.size(); j++) {
                Item item = station.Items.get(j);
                if (item == null) {
                    continue;
                }
                try {
                    ArrayList<Allergen> allergenViolations = item.getAllergenViolations(allergens);
                    if (!allergenViolations.isEmpty()) {
                        boolean clearViolation = false;
                        for (Allergen allergen : allergenViolations) {
                            if (allergen.Value != null && allergen.Value == true) {
                                clearViolation = true;
                                break;
                            }
                        }
                        if (!clearViolation) {
                            String line = allergenViolations.getFirst().Name;
                            for (int k = 1; k < allergenViolations.size(); k++) {
                                line +=  ", " + allergenViolations.get(k).Name;
                            }
                            System.out.println("Item " + (j + 1) + ": " + item.Name);
                            System.out.println("(^) Incomplete allergen information for: " + line);
                        }
                    } else {
                        System.out.println("Item " + (j + 1) + ": " + item.Name);
                    }
                } catch (NoAllergenData e) {
                    System.out.println("Item " + (j + 1) + ": " + item.Name);
                    System.out.println("(^) This item does not have reliable allergen information");
                }
            }
        }
    }
    public void updateAllItemAllergens() {
        for (Station station : Stations) {
            for (Item item : station.Items) {
                item.updateAllergens();
            }
        }
    }
}