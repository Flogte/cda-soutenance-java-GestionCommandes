package fr.cda.tasks;

import fr.cda.util.BackupFTP;
import fr.cda.util.Config;
import fr.cda.util.LoggerUtil;

import java.io.File;

public class TaskBackupFTPenAES extends Thread{

    private File fichierAes;

    public TaskBackupFTPenAES(File fichierAes){
        this.fichierAes = fichierAes;
    }

    public void run(){
        try {
            LoggerUtil.log.info(" === Démarrage du Thread BackupFTP ===");

            boolean ok = BackupFTP.backupFichierVersFtp(Config.getFtpHost(),Config.getFtpPort(),Config.getFtpUser(),Config.getFtpPassword(),fichierAes,Config.getRemoteDir());
            if(ok){
                LoggerUtil.log.info("Sauvegarde FTP réussie.");
            }else {
                LoggerUtil.log.info("Erreur lors de la sauvegarde sur le FTP.");
            }
        }catch (Exception e){
            LoggerUtil.log.error("Erreur dans ThreadBackupFTP : " + e.getMessage(), e);
        }
    }
}
