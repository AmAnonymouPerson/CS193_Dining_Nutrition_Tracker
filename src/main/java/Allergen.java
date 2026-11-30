public class Allergen {
    String Name;
    Boolean Value;
    public Allergen (String Name) {
        this.Name = Name;
        this.Value = null;
    }
    public String toString() {
        return Name + ", " + Value;
    }
    public boolean matchesName(String name) {
        return name.equalsIgnoreCase(this.Name);
    }
}