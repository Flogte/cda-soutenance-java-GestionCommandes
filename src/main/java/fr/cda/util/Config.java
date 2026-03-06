package fr.cda.util;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Classe utilitaire statique pour centraliser l'accès à toutes les variables de configuration.
 * Les valeurs de configuration sont chargées au démarrage à partir d'un fichier d'environnement ".env"
 * en utilisant la librairie Dotenv.
 * Elle permet de récupérer des chemins de fichiers, des identifiants de connexion FTP
 * et des clés secrètes de manière sécurisée et centralisée.
 */

public class Config {
    private static final Dotenv dotenv = Dotenv.load();

    public static String getProduitsFile() {
        return dotenv.get("PRODUITS_FILE");
    }

    public static String getCommandesFile() {
        return dotenv.get("COMMANDES_FILE");
    }

    public static String getCommandesLivreesFile() {
        return dotenv.get("COMMANDESLIVREES_FILE");
    }

    public static String getProduitsAESFile() {
        return dotenv.get("PRODUITS_AESFILE");
    }

    public static String getCommandesAESFile() {
        return dotenv.get("COMMANDESAS_AESFILE");
    }

    public static String getApiKey()
    {
        return dotenv.get("MAIL_API_SECRET_KEY");
    }

    public static String getFtpHost() {
        return dotenv.get("FTP_HOST");
    }

    public static int getFtpPort(){
        return Integer.parseInt(dotenv.get("FTP_PORT"));
    }

    public static String getFtpUser() {
        return dotenv.get("FTP_USER");
    }

    public static String getFtpPassword() {
        return dotenv.get("FTP_PASS");
    }

    public static String getAesPassword() {
        return dotenv.get("AES_PASSWORD");
    }

    public static String getRemoteDir() {
        return dotenv.get("FTP_REMOTE_DIR");
    }

    public static String getMailSender() {
        return dotenv.get("MAIL_SENDER");
    }

    public static String getMailReceiver() {
        return dotenv.get("MAIL_RECEIVER");
    }
}