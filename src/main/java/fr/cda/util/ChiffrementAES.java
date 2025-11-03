package fr.cda.util;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.SecureRandom;
import java.security.spec.KeySpec;


/**
 * Classe utilitaire pour chiffrer et déchiffrer des fichiers en utilisant
 * l'algorithme de chiffrement symétrique AES (Advanced Encryption Standard).
 * <p>
 * Elle utilise PBKDF2 pour dériver une clé forte à partir du mot de passe
 * et stocke le sel (Salt) et le vecteur d'initialisation (IV) au début du fichier
 * chiffré pour garantir la sécurité et la reproductibilité du déchiffrement.
 */
public class ChiffrementAES {

    private static final int KEY_SIZE = 256;
    private static final int SALT_SIZE = 16;
    private static final int IV_SIZE = 16;
    private static final int ITERATIONS = 65536;

    // === CHIFFRER ===
    public static void chiffrerFichier(File inputFile, File outputFile, String password) throws Exception {
        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[SALT_SIZE];
        random.nextBytes(salt);

        byte[] iv = new byte[IV_SIZE];
        random.nextBytes(iv);

        // Dérive la clé à partir du mot de passe et du sel
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secret, new IvParameterSpec(iv));

        try (FileOutputStream fos = new FileOutputStream(outputFile);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {

            // Écrire salt + iv avant le contenu chiffré
            bos.write(salt);
            bos.write(iv);

            try (CipherOutputStream cos = new CipherOutputStream(bos, cipher);
                 FileInputStream fis = new FileInputStream(inputFile)) {

                byte[] buffer = new byte[4096];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, len);
                }
            }
        }
    }

    // === DÉCHIFFRER ===
    public static void dechiffrerFichier(File inputFile, File outputFile, String password) throws Exception {
        try (FileInputStream fis = new FileInputStream(inputFile)) {

            // Lire salt et iv
            byte[] salt = fis.readNBytes(SALT_SIZE);
            byte[] iv = fis.readNBytes(IV_SIZE);

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secret, new IvParameterSpec(iv));

            try (CipherInputStream cis = new CipherInputStream(fis, cipher);
                 FileOutputStream fos = new FileOutputStream(outputFile)) {
                byte[] buffer = new byte[4096];
                int len;
                while ((len = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
            }
        }
    }
}