package fr.cda.util;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Classe utilitaire regroupant les méthodes de validation et d'assistance
 * pour le projet de gestion de produits et commandes.
 *
 * Les commentaires expliquent le rôle et la logique attendue.
 */
public class Utils {


    /**
     * Vérifie si une chaîne est vide ou nulle.
     * @param s la chaîne à tester
     * @return true si la chaîne est vide ou nulle, false sinon
     */
    public static boolean estVide(String s) {
        boolean vide = s == null || s.isBlank();
        if (vide) {
            LoggerUtil.log.info("La chaîne est vide ou null : " + s);
        }
        return vide;
    }

    /**
     * Vérifie si la saisie est un entier positif.
     * @param s la chaîne à tester
     * @return true si s représente un entier >= 0
     */
    public static boolean estPositifEntier(String s) {
        if (Utils.estVide(s)) {
            return false;
        }

        try {
            int i = Integer.parseInt(s);
            return i >= 0;
        } catch (NumberFormatException e) {
            LoggerUtil.log.warn("Erreur lors de la conversion en entier : " + e.getMessage());
            return false;
        }
    }

    /**
     * Vérifie si la saisie est un double positif (nombre décimal >= 0).
     * @param s la chaîne à tester
     * @return true si s représente un double >= 0
     */
    public static boolean estPositifDouble(String s) {
        double d;

        if (Utils.estVide(s)) {
            return false;
        }
        try {
            d = Double.parseDouble(s);
            return d >= 0;
        } catch (NumberFormatException e) {
            LoggerUtil.log.warn("Erreur lors de la conversion en entier " + e.getMessage());
            return false;
        }

    }

    // ------------------------------------------------------------
    // 2. Chaînes et formats
    // ------------------------------------------------------------

    /**
     * Vérifie que la chaîne contient uniquement des lettres et/ou chiffres.
     * @param s la chaîne à tester
     * @return true si la chaîne est alphanumérique
     */
    public static boolean estChaineAlphanumerique(String s) {
        boolean alphanumerique = (!Utils.estVide(s)) && s.chars().allMatch(Character::isLetterOrDigit);

        if (alphanumerique) {
            LoggerUtil.log.info("La chaîne est alphanumérique : " + s);
        } else {
            LoggerUtil.log.warn("La chaîne n'est pas alphanumérique : " + s);
        }

        return alphanumerique;
    }


    // ------------------------------------------------------------
    // 4. Dates
    // ------------------------------------------------------------

    /**
     * Convertit une chaîne JJ/MM/AAAA en LocalDate.
     * @param s chaîne à convertir
     * @return un objet LocalDate ou null si erreur
     */
    public static LocalDate convertirStringEnDate(String s) {
        if (Utils.estVide(s)) {
            return null;
        }

        try {
            return LocalDate.parse(s, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            LoggerUtil.log.warn("Erreur lors de la conversion en date : " + e.getMessage());
            return null;
        }
    }

    public static String convertirDateEnString(LocalDate date) {
        String dateFormatee;
        if (date == null) {
            LoggerUtil.log.warn("La date fournie est null");
            return null;
        }
        return dateFormatee = String.valueOf(DateTimeFormatter.ofPattern("dd/MM/yyyy"));}


    /**
     * Vérifie si une chaîne de caractères correspond au format de date attendu "dd/MM/yyyy".
     *
     * @param s La chaîne représentant la date à vérifier.
     * @return true si la date est valide et respecte le format "dd/MM/yyyy", false sinon.
     *
     * @implNote Utilise la classe {@link java.time.LocalDate} et {@link java.time.format.DateTimeFormatter}
     * pour valider à la fois le format et la validité de la date (ex. 31/02/2025 sera refusé).
     */
    public static boolean estCorrectFormatDate(String s) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            LocalDate date = LocalDate.parse(s, formatter);
            // La date est correcte
            return true;
        } catch (DateTimeParseException e) {
            //TODO gérer l'erreur : format invalide ou date impossible
            return false;
        }
    }


    // ------------------------------------------------------------
    // 6. Données métier (produits / commandes)
    // ------------------------------------------------------------

    /**
     * Vérifie que la référence produit existe dans le stock.
     * @param ref référence à vérifier
     * @param stock liste des produits
     * @return true si la référence est présente
     */
    public static boolean estReferenceProduitValide(String ref, List<?> stock) {
        return false;
    }

    /**
     * Vérifie la disponibilité d’un produit dans le stock.
     * @param ref référence du produit
     * @param qte quantité demandée
     * @param stock liste des produits
     * @return true si le stock est suffisant
     */
    public static boolean produitDisponible(String ref, int qte, List<?> stock) {
        return false;
    }

    /**
     * Vérifie si une commande existe dans la liste.
     * @param num numéro de commande
     * @param commandes liste des commandes
     * @return true si la commande existe
     */
    public static boolean commandeExiste(int num, List<?> commandes) {
        return false;
    }

}