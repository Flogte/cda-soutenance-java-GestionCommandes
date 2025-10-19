package fr.cda;

import fr.cda.controllers.SiteController;
import fr.cda.ihm.GUISite;
import fr.cda.models.Site;

import fr.cda.tasks.TaskBackupFTPenAES;
import fr.cda.util.ChiffrementAES;
import fr.cda.util.LoggerUtil;

import java.io.File;


//Classe principale d'éxécution du projet
public class Main {
    public static void main(String[] args) throws Exception {
        LoggerUtil.log.info("Lancement du programme.");
        Site site = new Site();
        SiteController siteController = new SiteController(site);

        GUISite ihm = new GUISite(siteController);

    }
}

