package fr.cda;

import fr.cda.controllers.SiteController;
import fr.cda.ihm.GUISite;
import fr.cda.models.Site;
import fr.cda.util.LoggerUtil;


//Classe principale d'éxécution du projet
public class Main {
    public static void main(String[] args) {
        LoggerUtil.log.info("Lancement du programme.");
        Site site = new Site();
        SiteController siteController = new SiteController(site);

        GUISite ihm = new GUISite(siteController);

    }
}


//TODO Modifier Stock
