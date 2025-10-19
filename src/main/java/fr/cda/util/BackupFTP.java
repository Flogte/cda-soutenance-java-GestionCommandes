package fr.cda.util;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public class BackupFTP {


    /**
     * Envoie un fichier texte sur un serveur FTP standard.
     *
     * @param host      adresse du serveur FTP (ex: "greta.bretagne-sud.org")
     * @param port      port FTP (par défaut 21)
     * @param user      identifiant FTP
     * @param pass      mot de passe FTP
     * @param localFile fichier local à envoyer
     * @param remoteDir répertoire distant (ex: "/backups" ou "")
     * @return true si upload réussi
     */

    public static boolean backupFichierVersFtp(String host, int port, String user, String pass,
                                               File localFile, String remoteDir) {

        // 1. Déclaration unique en dehors du try/catch
        FTPClient ftpClient = new FTPClient();
        boolean success = false; // Variable pour suivre le succès

        try {
            LoggerUtil.log.info("Connexion au serveur FTP...");
            ftpClient.connect(host, port);

            // 2. Vérification de l'authentification
            boolean estAuthentifie = ftpClient.login(user, pass);
            if (!estAuthentifie) {
                LoggerUtil.log.error("Erreur de connexion FTP : authentification incorrecte.");
                return false; // Échec immédiat si l'authentification échoue
            }

            // Configurations
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
            ftpClient.setControlEncoding("UTF-8");

            // Changement de répertoire (ajout de la logique manquante de votre code original)
            if (remoteDir != null && !remoteDir.isEmpty()) {
                if (!ftpClient.changeWorkingDirectory(remoteDir)) {
                    LoggerUtil.log.error("Erreur: Impossible de changer de répertoire vers : " + remoteDir);
                    return false;
                }
            }

            LoggerUtil.log.info("Envoi du fichier : " + localFile.getName());

            // 3. Bloc try-with-resources pour l'InputStream
            try (InputStream is = new FileInputStream(localFile)) {
                boolean estSauvegarde = ftpClient.storeFile(localFile.getName(), is);

                if (estSauvegarde) {
                    LoggerUtil.log.info("Sauvegarde sur FTP du fichier : " + localFile.getName() + " Ok !");
                    success = true; // Marque le succès
                } else {
                    LoggerUtil.log.error("Echec de la sauvegarde sur le FTP du fichier " + localFile.getName() +
                            " ! Réponse serveur: " + ftpClient.getReplyString());
                    // Le `success` reste false
                }
            }

        } catch (IOException ex) {
            LoggerUtil.log.error("Erreur d'IO/Réseau lors de l'opération FTP.", ex);
            success = false; // Échec en cas d'exception
        } finally {
            // 4. Bloc FINALLY pour le nettoyage (accessible)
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

        // 5. Retourne le statut final de l'opération
        return success;
    }
}

