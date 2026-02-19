package model.entities;
import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Terrain {
    private String type;
    private Color couleur;
    private BufferedImage image;

    public Terrain(){
        this.type = "Herbe";
        this.image = loadImage(type.toLowerCase() + ".png");
        this.couleur = Color.GRAY;
    }

    /**
     * Charge l'image d'un type de terrain 
     * @param filename Le nom du fichier image
     * @return BufferedImage la texture chargée ou null si échec
     * @warning Logge l'erreur mais ne la propage pas
     */
    private BufferedImage loadImage(String filename) {
        try (var inputStream = getClass().getResourceAsStream("../../ressources/data/images/sols/" + filename)) {
            if (inputStream == null) {
                System.err.println("Fichier non trouvé : " + filename);
                return null;
            }
            return ImageIO.read(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Ajoutez un getter pour l'image
    public BufferedImage getImage() {
        return image;
    }
    
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
        this.image = loadImage(this.type.toLowerCase() + ".png");
    }

    public Color getCouleur() {
        return couleur;
    }
}
