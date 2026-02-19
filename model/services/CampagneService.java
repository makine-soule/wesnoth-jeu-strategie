package model.services;

import controller.GameController;
import model.dao.CampagneDAO;
import model.entities.Campagne;
import model.entities.Ecran;
import model.entities.Joueur;

import java.util.ArrayList;
import java.util.Set;

public class CampagneService {
    private CampagneDAO campagneDAO;
    private GameController gameController;
    private Ecran ecran;

    /**
     * Constructeur pour initialiser le service de campagne en créant une instance de CampagneDAO.
     */
    public CampagneService(GameController gameController, Ecran ecran) {
        this.campagneDAO = new CampagneDAO(gameController);
        this.gameController = gameController;
        this.ecran = ecran;
    }

    public Campagne chargerCampagne() {
        return campagneDAO.chargerDepuisJson("ressources/data/carte.json", ecran);
    }

    public Campagne genererCampagne(int idTailleMap, String typeMap, ArrayList<Joueur> joueurSet) {
        Campagne c = campagneDAO.genProc(idTailleMap, idTailleMap, typeMap, joueurSet);
        this.ecran = c.getEcran();
        return c;
    }
}