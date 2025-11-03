package fr.cda.models;

import fr.cda.util.Utils;
import java.util.Locale;

/**
 * Représente un article unique géré dans le stock du site.
 * <p>
 * Un produit est défini par :
 * <ul>
 *   <li>Une référence unique (String)</li>
 *   <li>Un nom (String)</li>
 *   <li>Un prix de vente unitaire (double)</li>
 *   <li>Une quantité disponible en stock (int)</li>
 * </ul>
 * Cette classe est utilisée à la fois pour l'affichage du stock et
 * pour la composition des lignes de commandes clients.
 * </p>
 *
 * @author <PRIVATE_PERSON>
 * @version 1.0
 */
public class Produit {

    /** Référence unique du produit (ex : LIVRE-1, VETEMENT-2, etc.). */
    private String ref;

    /** Nom ou description du produit. */
    private String nom;

    /** Prix unitaire du produit en euros. */
    private double prix;

    /** Quantité disponible du produit dans le stock. */
    private int qteStock;

    /**
     * Construit un nouveau produit à partir de ses attributs principaux.
     *
     * @param ref référence unique du produit
     * @param nom nom ou description du produit
     * @param prix prix unitaire en euros
     * @param qteStock quantité disponible en stock
     */
    public Produit(String ref, String nom, double prix, int qteStock) {
        this.ref = ref;
        this.nom = nom;
        this.prix = prix;
        this.qteStock = qteStock;
    }

    /**
     * Retourne la référence du produit.
     *
     * @return la référence unique du produit
     */
    public String getRef() {
        return ref;
    }

    /**
     * Modifie la référence du produit.
     *
     * @param ref nouvelle référence du produit
     */
    public void setRef(String ref) {
        this.ref = ref;
    }

    /**
     * Retourne le nom ou la description du produit.
     *
     * @return le nom du produit
     */
    public String getNom() {
        return nom;
    }

    /**
     * Modifie le nom du produit.
     *
     * @param nom nouveau nom ou description du produit
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     * Retourne le prix unitaire du produit.
     *
     * @return le prix en euros
     */
    public double getPrix() {
        return prix;
    }

    /**
     * Met à jour le prix du produit.
     *
     * @param prix nouveau prix unitaire en euros
     */
    public void setPrix(double prix) {
        this.prix = prix;
    }

    /**
     * Retourne la quantité disponible en stock.
     *
     * @return la quantité actuelle en stock
     */
    public int getQteStock() {
        return qteStock;
    }

    /**
     * Met à jour la quantité disponible en stock.
     *
     * @param qteStock nouvelle quantité en stock
     */
    public void setQteStock(int qteStock) {
        this.qteStock = qteStock;
    }

    /**
     * Retourne une représentation textuelle formatée du produit,
     * alignée en colonnes (référence, nom, prix, quantité).
     *
     * @return chaîne de caractères représentant le produit
     */
    @Override
    public String toString() {
        int largeurRef = 12;
        int largeurNom = 55;
        int largeurPrix = 10;
        int largeurQte = 10;

        String formatLigne = "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" +
                largeurPrix + ".2f | %" + largeurQte + "d |%n";
        return String.format(Locale.US, formatLigne, getRef(), getNom(), getPrix(), getQteStock());
    }
}
