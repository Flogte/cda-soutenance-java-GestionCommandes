package fr.cda.util;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Classe utilitaire pour gérer l'envoi (upload) de fichiers vers un serveur FTP.
 * Utilise la librairie Apache Commons Net pour les opérations de connexion et de transfert.
 */
public class BackupFTP {

    public static boolean backupFichierVersFtp(String host, int port, String user, String pass,
                                               File localFile, String remoteDir) {

        FTPClient ftpClient = new FTPClient();
        boolean success = false;

        try {
            LoggerUtil.log.info("Connexion au serveur FTP...");
            ftpClient.connect(host, port);

            //vérification de l'authentification
            boolean estAuthentifie = ftpClient.login(user, pass);
            if (!estAuthentifie) {
                LoggerUtil.log.error("Erreur de connexion FTP : authentification incorrecte.");
                return false; // Échec immédiat si l'authentification échoue
            }

            //configurations
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
            ftpClient.setControlEncoding("UTF-8");

            LoggerUtil.log.info("Envoi du fichier : " + localFile.getName());

            try (InputStream is = new FileInputStream(localFile)) {
                boolean estSauvegarde = ftpClient.storeFile(localFile.getName(), is);

                if (estSauvegarde) {
                    LoggerUtil.log.info("Sauvegarde sur FTP du fichier : " + localFile.getName() + " Ok !");
                    success = true;
                } else {
                    LoggerUtil.log.error("Echec de la sauvegarde sur le FTP du fichier " + localFile.getName() +
                            " ! Réponse serveur: " + ftpClient.getReplyString());

                }
            }

        } catch (IOException ex) {
            LoggerUtil.log.error("Erreur d'IO/Réseau lors de l'opération FTP.", ex);
            success = false; // Échec en cas d'exception
        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                    LoggerUtil.log.info("Déconnexion FTP réussie.");
                }
            } catch (IOException ex) {
                LoggerUtil.log.error("Erreur lors de la déconnexion FTP.", ex);
            }
        }

        return success;
    }
}

