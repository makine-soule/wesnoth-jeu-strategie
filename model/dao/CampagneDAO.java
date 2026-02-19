package model.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import controller.GameController;
import model.entities.*;
import model.entities.unites.Unite;
import model.entities.unites.classes.Classe;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.awt.Color; // Importez la classe Color


public class CampagneDAO {

    private GameController controller;

    public CampagneDAO(GameController controller){
        this.controller = controller;
    }

    // Méthode pour charger une campagne à partir d'un fichier JSON
    public Campagne chargerDepuisJson(String cheminFichier, Ecran ecran) {
        try {
            // Lecture du fichier JSON à partir du chemin fourni
            FileReader reader = new FileReader(cheminFichier);
            // Parsing du contenu du fichier JSON dans un objet JsonObject
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();

            // Chargement des terrains
            JsonArray terrains = json.getAsJsonArray("terrains");
            // Itération sur la liste des terrains
            for (int i = 0; i < terrains.size(); i++) {
                JsonObject t = terrains.get(i).getAsJsonObject();
                // Extraction du type de terrain
                String type = t.get("type").getAsString();
                // Extraction des positions des terrains
                JsonArray positions = t.getAsJsonArray("positions");

                // Itération sur chaque position de terrain
                for (int j = 0; j < positions.size(); j++) {
                    JsonArray pos = positions.get(j).getAsJsonArray();
                    // Extraction des coordonnées x et y
                    int x = pos.get(0).getAsInt();
                    int y = pos.get(1).getAsInt();
                    // Ajout du terrain à l'écran aux coordonnées x, y
                    //ecran.setCase(x, y, new Case(new Terrain(type)));
                }
            }

            // Chargement des joueurs
            JsonArray joueurs = json.getAsJsonArray("joueurs");
            ArrayList<Joueur> setJoueurs = new ArrayList<>();
            for (int i = 0; i < joueurs.size(); i++) {
                JsonObject j = joueurs.get(i).getAsJsonObject();
                String nom = j.get("nom").getAsString();

                // Parsing de la couleur en RGB
                JsonArray couleurArray = j.getAsJsonArray("couleur");
                int red = couleurArray.get(0).getAsInt();
                int green = couleurArray.get(1).getAsInt();
                int blue = couleurArray.get(2).getAsInt();
                Color couleur = new Color(red, green, blue); // Création de l'objet Color

                Joueur joueur = new Joueur(nom, couleur, controller); // Création du joueur avec la couleur

                // Chargement des unités du joueur
                JsonArray unites = j.getAsJsonArray("unites");
                for (int k = 0; k < unites.size(); k++) {
                    JsonObject u = unites.get(k).getAsJsonObject();
                    String race = u.get("race").getAsString();
                    String classe = u.get("classe").getAsString();
                    JsonArray position = u.getAsJsonArray("position");
                    int x = position.get(0).getAsInt();
                    int y = position.get(1).getAsInt();
                    Coordonnees coord = new Coordonnees(x, y);
                    joueur.recruitUnit(race, classe, coord, 0);
                }
                controller.addPlayerList(joueur);
                setJoueurs.add(joueur);
            }

            // Chargement des villages
            JsonArray villages = json.getAsJsonArray("villages");
            for (int i = 0; i < villages.size(); i++) {
                JsonObject v = villages.get(i).getAsJsonObject();
                JsonArray position = v.getAsJsonArray("position");
                int x = position.get(0).getAsInt();
                int y = position.get(1).getAsInt();
                Coordonnees coords_village = new Coordonnees(x, y);
                Village village = new Village(coords_village);
                ecran.getCase(x, y).setObjet(village);
            }

            return new Campagne(ecran, setJoueurs);

        } catch (IOException e) {
            // Affichage de l'exception en cas d'erreur de lecture du fichier
            e.printStackTrace();
            return null;
        }

    }

    /**
     * fonction principale pour la génération procédurale de la carte
     * @param largeur largeur de la carte
     * @param hauteur hauteur de la carte
     * @param biome String pour preciser le type de carte attendu (lacs, continents, archipel, default: desertique)
     * @return nouvel ecran généré en parametre de la création de la camapgne
     */
    public Campagne genProc(int largeur, int hauteur, String biome, ArrayList<Joueur> joueurSet){
        Ecran ecran = new Ecran(largeur, hauteur);
        Random rand = new Random();
        int surface = largeur*hauteur;
        switch(biome){
            case "Lacs":
                int nbLacs = Math.max(1, largeur/4);
                calculAmas(nbLacs,"Eau", ecran);
                break;

            case "Archipel":
                for (int i=0;i<hauteur;i++){
                    for (int j=0; j<largeur;j++){
                        ecran.getCase(i,j).getTerrain().setType("Eau");
                    }
                }
                int nbIles = Math.max(1, largeur%10);
                calculAmas(nbIles, "Herbe", ecran);
                break;

            case "Continents":
                int nbRivieres = Math.max(1, largeur%10 *2/3);
                int width = Math.max(1, (int) Math.sqrt(surface)%6);
                calculRivieres(nbRivieres, width, ecran);
                break;

            default:break;
        }
        int nbVillages = Math.max(1, largeur%10);
        genVillages(nbVillages, ecran, joueurSet);



        return new Campagne(ecran, joueurSet);
    }

    /**
     * fonction chargée de selectionner et verifier les cases autour desquelles un amas va etre créé
     * @param nbAmas le nombre d'amas a placer
     * @param typeAmas le type de l'amas a placer
     * @param ecran l'ecran sur lequel placer les amas
     */
    public void calculAmas(int nbAmas, String typeAmas, Ecran ecran) {
        Random rand = new Random();
        int largeur = ecran.getLargeur();
        int hauteur = ecran.getHauteur();

        int maxX = hauteur - 1 - hauteur * 2 / 10;
        int maxY = largeur - 1 - largeur * 2 / 10;
        int minX = hauteur * 2 / 10;
        int minY = largeur * 2 / 10;

        int amasplaces = 0;
        int tentatives = 0;
        int tentativesMax = nbAmas * 10; // sécurité pour éviter une boucle infinie

        while (amasplaces < nbAmas && tentatives < tentativesMax) {
            int caseX = rand.nextInt(maxX + 1 - minX) + minX;
            int caseY = rand.nextInt(maxY + 1 - minY) + minY;

            int rayon = 3;

            if (tentatives > tentativesMax*2/5){
                rayon = 2;
            }

            // Vérification avec nbMaxProx pour éviter les amas trop proches
            if (nbMaxProx(caseX, caseY, rayon, 0, ecran, Terrain.class, typeAmas)) {
                setAmas(caseX, caseY, typeAmas, ecran);
                amasplaces++;
            } else {
                tentatives++;
            }
        }
    }


    /**
     *  fonction chargée de générer un amas autour d'une case (x,y) selectionnée
     * @param x coordonnee x
     * @param y coordonnee y
     * @param typeAmas le type de terrain dont on veut faire l'amas
     * @param ecran l'ecran sur lequel on pose les amas
     */
    public void setAmas(int x, int y, String typeAmas, Ecran ecran) {
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = y - 1; j <= y + 1; j++) {
                ecran.getCase(i, j).getTerrain().setType(typeAmas);
            }
        }

        Random rand = new Random();
        int[][] coordsAdd = {
                {-2,0},{-2,-1},{-1,-1},{-1,-2},{0,-2}
        };

        for (int i=0 ;i<1 ;i++){
            int xCoordsModif = rand.nextBoolean() ? 1: -1;
            int yCoordsModif = rand.nextBoolean() ? 1: -1;

            for (int[] coords : coordsAdd){
                int newCoordX = x + coords[0]*xCoordsModif;
                int newCoordY = y + coords[1]*yCoordsModif;
                ecran.getCase(newCoordX,newCoordY).getTerrain().setType(typeAmas);
            }
        }
    }

    public void calculRivieres(int nbRivieres, int width, Ecran ecran) {
        Random rand = new Random();
        int largeur = ecran.getLargeur();
        int hauteur = ecran.getHauteur();

        int max = (hauteur - 1) * 6/7;
        int min = (hauteur - 1) * 2/7;

        int x1, y1, x2, y2;

        for (int i = 0; i < nbRivieres; i++) {
            if (rand.nextBoolean()) {
                x1 = rand.nextBoolean() ? 0 : hauteur - 1;
                y1 = rand.nextInt(max + 1 - min) + min;
            } else {
                x1 = rand.nextInt(max + 1 - min) + min;
                y1 = rand.nextBoolean() ? 0 : largeur - 1;
            }
            x2 = (x1 == 0 || x1 == hauteur - 1) ? rand.nextInt(max+1 + 1 - min-1) + min-1 : (rand.nextBoolean() ? 0 : hauteur - 1);
            y2 = (x1 == 0 || x1 == hauteur - 1) ? (rand.nextBoolean() ? 0 : largeur - 1) : rand.nextInt(max+1 + 1 - min-1) + min-1;

            setRiviere(new Coordonnees(x1, y1), new Coordonnees(x2, y2), width, ecran);
        }
    }

    /**
     * fonction chargée de placer une riviere sur la carte
     * @param p0 le point de départ de la riviere
     * @param p1 le point d'arrivee de la riviere
     * @param ecran l'ecran sur lequel placer la riviere
     */
    public void setRiviere(Coordonnees p0, Coordonnees p1, int width, Ecran ecran) {
        int pcX = (p0.getCordX() + p1.getCordX() + ecran.getHauteur() / 2) / 3;
        int pcY = (p0.getCordY() + p1.getCordY() + ecran.getLargeur() / 2) / 3;
        Coordonnees pc = new Coordonnees(pcX, pcY);
        ArrayList<Coordonnees> coordsList = quadraticBezier(p0, p1, pc, ecran.getHauteur() * 2);

        for (Coordonnees c : coordsList) {
            for (int i = 0; i < width; i++) {
                int offsetX = c.getCordX() + i;
                int offsetY = c.getCordY();
                if (offsetX >= 0 && offsetX < ecran.getHauteur() && offsetY >= 0 && offsetY < ecran.getLargeur()) {
                    ecran.getCase(offsetX, offsetY).getTerrain().setType("Eau");
                }
            }
        }
    }

    /**
     * fonction chargée de calculer les coordonnées d'une courbe de bezier quadratique
     * @param p0 le premier point de la courbe
     * @param p1 le second point de la courbe
     * @param pc le point de controle de la courbe
     * @param step le pas pour le nombre de coordonnées à calculer
     * @return un array de coordonnées qui representent la courbe de bezier
     */
    public ArrayList<Coordonnees> quadraticBezier(Coordonnees p0, Coordonnees p1, Coordonnees pc, int step) {
        ArrayList<Coordonnees> coordsList= new ArrayList<>();
        for (int i = 0; i <= step; i++) {
            double t = (double) i / step;
            int ax = (int) (Math.pow((1-t),2) * p0.getCordX() + 2 * (1-t) * t * pc.getCordX() + Math.pow(t,2) * p1.getCordX());
            int ay = (int) (Math.pow((1-t),2) * p0.getCordY() + 2 * (1-t) * t * pc.getCordY() + Math.pow(t,2) * p1.getCordY());
            Coordonnees c = new Coordonnees(ax, ay);
            coordsList.add(c);
        }
        return coordsList;
    }

    public void genVillages(int nbVillages, Ecran ecran, ArrayList<Joueur> joueurSet) {
        Random rand = new Random();
        int largeur = ecran.getLargeur();
        int hauteur = ecran.getHauteur();
        int villagesPlaces = 0;
        int tentatives = 0;
        int tentativesMax = nbVillages * 100; // sécurité pour éviter une boucle infinie

        while (villagesPlaces < nbVillages && tentatives < tentativesMax) {
            int caseX = rand.nextInt(hauteur - 3) + 1;
            int caseY = rand.nextInt(largeur - 3) + 1;
            Case c_cible = ecran.getCase(caseX, caseY);

            int rayon = 3;

            if (tentatives > tentativesMax*2/5){
                rayon = 2;
            }

            if (c_cible != null && !Objects.equals(c_cible.getTerrain().getType(), "Eau")) {
                // Vérification avec nbMaxProx pour éviter les villages trop proches
                if (nbMaxProx(caseX, caseY, rayon, 0, ecran, Village.class, null)) {
                    c_cible.setObjet(new Village(new Coordonnees(caseX, caseY)));
                    villagesPlaces++;
                    if (villagesPlaces < joueurSet.size() + 1) {
                        setSpawnJoueur(ecran, caseX, caseY, joueurSet.get(villagesPlaces - 1));
                    }
                }
            }
            tentatives++;
        }
    }


    private void setSpawnJoueur(Ecran e, int x, int y, Joueur joueur){
        for (int i = x-1; i <= x+1; i++) {
            for (int j =y-1; j<=y+1; j++) {
                if (i!=x && j!=y){
                    if (e.getCase(i, j)!=null
                            && !Objects.equals(e.getCase(i,j).getTerrain().getType(), "Eau")
                            && nbMaxProx(i, j, 1, 0, e, Unite.class, null)) {
                        e.getCase(i,j).setObjet(joueur.getUnites().getFirst());
                        joueur.getUnites().getFirst().move(new Coordonnees(i,j));
                        joueur.getUnites().getFirst().resetMov();
                        return;
                    }
                }
            }
        }
    }

    private boolean nbMaxProx(int x, int y, int rayon, int max, Ecran e, Class<?> classe, String type) {
        for (int i = x - rayon; i <= x + rayon; i++) {
            for (int j = y - rayon; j <= y + rayon; j++) {
                if (e.getCase(i, j) != null) {
                    Case c = e.getCase(i, j);
                    if (c.getObjet() != null && c.getObjet().getClass() == classe) {
                        max--;
                    } else if (classe == Terrain.class && type.equals(c.getTerrain().getType())) {
                        max--;
                    }
                }
            }
        }
        return max >= 0;
    }
    

    /**
     * fonction de test pour afficher la carte
     * @param cote pour obtenir la taille de la carte
     * @param ecran l'ecran sur lequel s'affiche la carte
     */
    public void printCampagne(int cote, Ecran ecran) {
        for (int i = 0; i < cote; i++) {
            for (int j = 0; j < cote; j++) {
                if (ecran.getCase(j, i).getObjet().getClass() == Village.class) {
                    System.out.print(" V ");
                } else if (ecran.getCase(j, i).getObjet().getClass() == Unite.class) {
                    System.out.print(" U ");
                } else {
                    if (Objects.equals(ecran.getCase(j, i).getTerrain().getType(), "Herbe")) {
                        System.out.print(" H ");
                    } else {
                        System.out.print(" ~ ");
                    }
                }
            }
            System.out.println();
        }
    }

}
