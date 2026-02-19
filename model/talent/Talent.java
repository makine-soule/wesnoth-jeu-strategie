package model.talent;

/**
 * Représente un bonus que le joueur peut débloquer pour ses unités d'une race spécifique
 */
public class Talent {
    private final String name;
    private final String description;
    private final int cost;
    private final String race;
    private final int atkBonus;
    private final int PvBonus;
    private final int movBonus;

    public Talent(String name, String description, int cost, String race, 
                 int atkBonus, int PvBonus, int movBonus) {
        this.name = name;
        this.description = description;
        this.cost = cost;
        this.race = race;
        this.atkBonus = atkBonus;
        this.PvBonus = PvBonus;
        this.movBonus = movBonus;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getCost() { return cost; }
    public String getRace() { return race; }
    public int getAtkBonus() { return atkBonus; }
    public int getPvBonus() { return PvBonus; }
    public int getMovBonus() { return movBonus; }
}