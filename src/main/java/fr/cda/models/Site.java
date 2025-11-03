package fr.cda.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Conteneur de données central et modèle principal de l'application.
 * <p>
 * L'objet {@code Site} conserve :
 * <ul>
 *     <li>La liste complète des produits disponibles en stock</li>
 *     <li>La liste de toutes les commandes, livrées ou non</li>
 * </ul>
 * Il constitue la source de vérité de l’application en regroupant toutes les données manipulées.
 * <br><br>
 * Cette classe fournit également des méthodes de recherche et de modification
 * pour gérer le cycle de vie des commandes et des produits.
 * </p>
 *
 * @author <PRIVATE_PERSON>
 * @version 1.0
 */
public class Site {

    /** Liste de toutes les commandes du site (livrées ou non). */
    private List<Commande> listeCommande;

    /** Liste de tous les produits actuellement disponibles en stock. */
    private List<Produit> listeProduitEnStock;

    /**
     * Construit un site vide avec des listes initialisées mais sans contenu.
     * <p>
     * Les listes de commandes et de produits sont prêtes à être alimentées par
     * les méthodes de chargement ou par le contrôleur principal.
     * </p>
     */
    public Site() {
        this.listeCommande = new ArrayList<>();
        this.listeProduitEnStock = new ArrayList<>();
    }

    /**
     * Retourne la liste complète des commandes enregistrées sur le site.
     *
     * @return la liste des objets {@link Commande}
     */
    public List<Commande> getListeCommande() {
        return listeCommande;
    }

    /**
     * Met à jour la liste complète des commandes du site.
     *
     * @param listeCommande nouvelle liste de commandes à définir
     */
    public void setListeCommande(List<Commande> listeCommande) {
        this.listeCommande = listeCommande;
    }

    /**
     * Retourne la liste des produits actuellement en stock.
     *
     * @return la liste des objets {@link Produit}
     */
    public List<Produit> getListeProduitEnStock() {
        return listeProduitEnStock;
    }

    /**
     * Met à jour la liste des produits en stock.
     *
     * @param listeProduitEnStock nouvelle liste de produits
     */
    public void setListeProduitEnStock(List<Produit> listeProduitEnStock) {
        this.listeProduitEnStock = listeProduitEnStock;
    }

    /**
     * Recherche un produit en stock à partir de sa référence unique.
     *
     * @param ref référence du produit à rechercher (insensible à la casse)
     * @return le produit correspondant à la référence, ou {@code null} s’il n’existe pas
     */
    public Produit trouverProduitParId(String ref) {
        for (Produit p : listeProduitEnStock) {
            if (p.getRef().equalsIgnoreCase(ref)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Recherche une commande existante à partir de son identifiant numérique.
     *
     * @param ref numéro unique de la commande à rechercher
     * @return la commande correspondante, ou {@code null} si aucune commande ne correspond
     */
    public Commande trouverCommandeParId(int ref) {
        for (Commande c : listeCommande) {
            if (c.getNumCommande() == ref) {
                return c;
            }
        }
        return null;
    }
}
