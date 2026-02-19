package view;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe de charger en avance des images pour afficher pendant la partie
 */
public class ImageManager {

    private Map<String, BufferedImage> sprites;
    private Map<String, BufferedImage> terrain;

    public ImageManager() {
        sprites = new HashMap<String, BufferedImage>();
        terrain = new HashMap<String, BufferedImage>();
        preloadSprite();
        preloadTerrain();
    }

    /**
     * Charger en avance les images de terrain dans un HashMap
     * HashMap terrain contient un clé String representant le type et un BufferedImage associé avec ce type
     */
    public void preloadTerrain(){
        try{
            terrain.put("Eau", ImageIO.read(new File("ressources/data/images/sols/eau.png")));
            terrain.put("Terre", ImageIO.read(new File("ressources/data/images/sols/terre.png")));
            terrain.put("Herbe", ImageIO.read(new File("ressources/data/images/sols/herbe.png")));
        } catch (IOException e){
            System.out.println("Error preloading terrain");
        }
    }

    /**
     * Charger en avance les images de sprites dans HashMap
     * HashMap sprites contient un clé String representant le type et un BufferedImage associé avec ce type
     */
    public void preloadSprite() {
        try{
            sprites.put("Archer Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Archer Elfe.png")));
            sprites.put("Cavalier Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Cavalier Elfe.png")));
            sprites.put("Chasseur Fantome Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Chasseur Fantome Elfe.png")));
            sprites.put("Chevalier Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Chevalier Elfe.png")));
            sprites.put("Paladin Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Paladin Elfe.png")));
            sprites.put("Super Archer Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Super Archer Elfe.png")));
            sprites.put("Super Cavalier Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Super Cavalier Elfe.png")));
            sprites.put("Super Chevalier Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Super Chevalier Elfe.png")));
            sprites.put("Super Paladin Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Super Paladin Elfe.png")));
            sprites.put("Tireurdelite Elfe", ImageIO.read(new File("ressources/data/images/sprites/Elfe/Tireurdelite Elfe.png")));
            sprites.put("Archer Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Archer Homme.png")));
            sprites.put("Cavalier Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Cavalier Homme.png")));
            sprites.put("Chevalier Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Chevalier Homme.png")));
            sprites.put("Croisé Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Croisé Homme.png")));
            sprites.put("Paladin Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Paladin Homme.png")));
            sprites.put("Super Archer Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Super Archer Homme.png")));
            sprites.put("Super Cavalier Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Super Cavalier Homme.png")));
            sprites.put("Super Chevalier Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Super Chevalier Homme.png")));
            sprites.put("Super Paladin Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Super Paladin Homme.png")));
            sprites.put("Super Croise Homme", ImageIO.read(new File("ressources/data/images/sprites/Homme/Super Croise Homme.png")));

            sprites.put("Briseur Rampart Kragmors", ImageIO.read(new File("ressources/data/images/sprites/Kragmors/Briseur Rampart Kragmors.png")));
            sprites.put("Titan Explosif Kragmors", ImageIO.read(new File("ressources/data/images/sprites/Kragmors/Titan Explosif Kragmors.png")));

            sprites.put("Brise Fer Nain", ImageIO.read(new File("ressources/data/images/sprites/Nain/Brise Fer Nain.png")));
            sprites.put("Cavalier Nain", ImageIO.read(new File("ressources/data/images/sprites/Nain/Cavalier Nain.png")));
            sprites.put("Ingénieur Guerre Nain", ImageIO.read(new File("ressources/data/images/sprites/Nain/Ingénieur Guerre Nain.png")));
            sprites.put("Super Cavalier Nain", ImageIO.read(new File("ressources/data/images/sprites/Nain/Super Cavalier Nain.png")));

            sprites.put("Berserker Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Berserker Orcs.png")));
            sprites.put("Cavalier Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Cavalier Orcs.png")));
            sprites.put("Destructeur Sauvage Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Destructeur Sauvage Orcs.png")));
            sprites.put("Guerrier Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Guerrier Orcs.png")));
            sprites.put("Seigneur Guerre Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Seigneur Guerre Orcs.png")));
            sprites.put("Super Cavalier Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Super Cavalier Orcs.png")));
            sprites.put("Super Guerrier Orcs", ImageIO.read(new File("ressources/data/images/sprites/Orcs/Super Guerrier Orcs.png")));

            sprites.put("Ecorcheur Shorguls", ImageIO.read(new File("ressources/data/images/sprites/Shorguls/Ecorcheur Shorguls.png")));
            sprites.put("Maitre Poison Shorguls", ImageIO.read(new File("ressources/data/images/sprites/Shorguls/Maitre Poison Shorguls.png")));
            sprites.put("Tourmenteur Sanguinaire Shorguls", ImageIO.read(new File("ressources/data/images/sprites/Shorguls/Tourmenteur Sanguinaire Shorguls.png")));

        } catch (IOException e){
            System.out.println("IOException in SpriteManager.preloadSprite()");
        }
    }

    public BufferedImage getSprite(String name) {
        return sprites.get(name);
    }

    public BufferedImage getTerrain(String name) {
        return terrain.get(name);
    }
}
