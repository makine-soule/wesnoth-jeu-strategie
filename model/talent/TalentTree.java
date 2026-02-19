package model.talent;

import java.util.*;

/**
 * Contient tous les talents disponibles classés par race
 */
public class TalentTree {
    private final Map<String, List<Talent>> raceTalents;

    public TalentTree() {
        this.raceTalents = new HashMap<>();
        initializeTalents();
    }

    private void initializeTalents() {
        // Talents Hommes
        raceTalents.put("Homme", Arrays.asList(
            new Talent("Stratégie Militaire", 
                "Bonus de +2 en attaque pour toutes les unités humaines grâce à une meilleure coordination tactique.", 
                10, "Homme", 2, 0, 0),
            new Talent("Logistique Avancée", 
                "Bonus de +1 en mouvement pour toutes les unités humaines grâce à une meilleure organisation.", 
                12, "Homme", 0, 0, 1)
        ));
    
        // Talents Elfes
        raceTalents.put("Elfe", Arrays.asList(
            new Talent("Affinité avec la Nature", 
                "Bonus de +2 en attaque pour toutes les unités elfiques grâce à leur connexion avec la nature.", 
                15, "Elfe", 2, 0, 0),
            new Talent("Agilité Légendaire", 
                "Bonus de +2 en mouvement pour toutes les unités elfiques grâce à leur grâce naturelle.", 
                18, "Elfe", 0, 0, 2)
        ));
    
        // Talents Orcs
        raceTalents.put("Orcs", Arrays.asList(
            new Talent("Rage Berserker", 
                "Bonus de +4 en attaque pour toutes les unités orcs grâce à leur furie au combat.", 
                15, "Orcs", 4, 0, 0),
            new Talent("Endurance Inébranlable", 
                "Bonus +1 en mouvement pour toutes les unités orcs grâce à leur résistance légendaire.", 
                10, "Orcs", 0, 0, 1)
        ));
    
        // Talents Nains
        raceTalents.put("Nain", Arrays.asList(
            new Talent("Coup de Marteau", 
                "Bonus de +3 en attaque pour toutes les unités naines grâce à leur force prodigieuse.", 
                10, "Nain", 3, 0, 0)
        ));

        // Talents Kragmors
        raceTalents.put("Kragmors", Arrays.asList(
            new Talent("Briseur Rampart", 
                "Bonus de +3 en attaque pour toutes les unités Shorguls grâce à leur force prodigieuse.", 
                10, "Kragmors", 3, 0, 0)
        ));

        // Talents Shorguls
        raceTalents.put("Shorguls", Arrays.asList(
            new Talent("Maitre Poison", 
                "Bonus de +3 en attaque pour toutes les unités Shorguls grâce à leur force prodigieuse.", 
                10, "Shorguls", 3, 0, 0)
        ));
    }
    public List<Talent> getTalentsForRace(String race) {
        return raceTalents.getOrDefault(race, new ArrayList<>());
    }

    public List<String> getAvailableRaces() {
        return new ArrayList<>(raceTalents.keySet());

    }
}