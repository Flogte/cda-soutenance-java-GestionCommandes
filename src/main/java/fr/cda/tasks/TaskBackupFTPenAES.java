package fr.cda.tasks;

import fr.cda.util.BackupFTP;
import fr.cda.util.Config;
import fr.cda.util.LoggerUtil;

import java.io.File;

/**
 * Classe Thread dédiée au backup (sauvegarde) asynchrone d'un fichier chiffré (AES)
 * vers un serveur FTP distant.
 * Cette tâche utilise les informations de connexion (hôte, port, utilisateur, mot de passe)
 * fournies par la classe Config et la logique d'upload
 * de la classe BackupFTP.

 */

public class TaskBackupFTPenAES extends Thread{

    private File fichierAes;

    public TaskBackupFTPenAES(File fichierAes){
        this.fichierAes = fichierAes;
    }

    public void run(){
        try {
            LoggerUtil.log.info(" === Démarrage du thread backupFTP ===");

            boolean ok = BackupFTP.backupFichierVersFtp(Config.getFtpHost(),Config.getFtpPort(),Config.getFtpUser(),Config.getFtpPassword(),fichierAes,Config.getRemoteDir());
            if(ok){
                LoggerUtil.log.info("Sauvegarde FTP réussie.");
            }else {
                LoggerUtil.log.info("Erreur lors de la sauvegarde sur le FTP.");
            }
        }catch (Exception e){
            LoggerUtil.log.error("Erreur dans thread backup FTP : " + e.getMessage(), e);
        }
    }
}
