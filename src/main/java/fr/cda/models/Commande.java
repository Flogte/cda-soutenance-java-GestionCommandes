package fr.cda.models;

import fr.cda.util.Utils;
import java.util.List;
import java.util.Locale;

/**
 * Représente un bon de commande client du site.
 * Une commande contient les informations suivantes :
 * <ul>
 *   <li>Numéro unique de commande</li>
 *   <li>Date de création</li>
 *   <li>Nom du client</li>
 *   <li>Liste des lignes de commande (produits et quantités)</li>
 *   <li>État de livraison (livrée ou non)</li>
 *   <li>Commentaire expliquant les éventuelles raisons d’échec de livraison</li>
 * </ul>
 *
 * @author <PRIVATE_PERSON>
 * @version 1.0
 */
public class Commande {

    private int numCommande;
    private String dateCreation;
    private String nomClient;
    private List<LigneCommande> lignesCommandes;
    private Boolean estLivree;
    private String commentaireSiLivraisonImpossible;

    /**
     * Constructeur complet d'une commande.
     *
     * @param numCommande numéro unique de la commande
     * @param dateCreation date de création de la commande au format JJ/MM/AAAA
     * @param nomClient nom du client ayant passé la commande
     * @param lignesCommandes liste des lignes de commande associées
     * @param livre indique si la commande est livrée
     * @param commentaireSiLivraisonImpossible texte libre expliquant les raisons d’un échec de livraison
     */
    public Commande(int numCommande, String dateCreation, String nomClient,
                    List<LigneCommande> lignesCommandes, Boolean livre,
                    String commentaireSiLivraisonImpossible) {
        this.numCommande = numCommande;
        this.dateCreation = dateCreation;
        this.nomClient = nomClient;
        this.lignesCommandes = lignesCommandes;
        this.estLivree = livre;
        this.commentaireSiLivraisonImpossible = commentaireSiLivraisonImpossible;
    }

    /** @return le numéro de la commande */
    public int getNumCommande() { return numCommande; }

    /** @param numCommande le nouveau numéro de commande */
    public void setNumCommande(int numCommande) { this.numCommande = numCommande; }

    /** @return vrai si la commande est livrée, faux sinon */
    public Boolean getEstLivree() { return estLivree; }

    /** @param estLivree définit si la commande est livrée */
    public void setEstLivree(Boolean estLivree) { this.estLivree = estLivree; }

    /** @return la date de création de la commande */
    public String getDateCreation() { return dateCreation; }

    /** @param dateCreation nouvelle date de création de la commande */
    public void setDateCreation(String dateCreation) { this.dateCreation = dateCreation; }

    /** @return le nom du client ayant passé la commande */
    public String getNomClient() { return nomClient; }

    /** @param nomClient nouveau nom du client */
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    /** @return la liste des lignes de commande associées */
    public List<LigneCommande> getLignesCommandes() { return lignesCommandes; }

    /** @param lignesCommandes nouvelle liste des lignes de commande */
    public void setLignesCommandes(List<LigneCommande> lignesCommandes) {
        this.lignesCommandes = lignesCommandes;
    }

    /** @return vrai si la commande est livrée, faux sinon */
    public Boolean getLivre() { return estLivree; }

    /** @param livre définit si la commande est livrée */
    public void setLivre(Boolean livre) { this.estLivree = livre; }

    /** @return commentaire précisant pourquoi la commande n’a pas pu être livrée */
    public String getCommentaireSiLivraisonImpossible() {
        return commentaireSiLivraisonImpossible;
    }

    /** @param commentaireSiLivraisonImpossible texte expliquant un échec de livraison */
    public void setCommentaireSiLivraisonImpossible(String commentaireSiLivraisonImpossible) {
        this.commentaireSiLivraisonImpossible = commentaireSiLivraisonImpossible;
    }

    /**
     * Retourne une représentation textuelle de la commande sous forme de tableau,
     * contenant les produits, leurs prix, quantités et le total.
     *
     * @return chaîne de caractères formatée représentant la commande
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        String statusLivraison = getLivre() ? "Livrée" : "Non livrée";

        sb.append("=".repeat(112)).append("\n");
        sb.append(String.format(
                "COMMANDE N° %-6d | DATE : %-12s | CLIENT : %-30s| STATUS : %s%n",
                getNumCommande(), getDateCreation(), getNomClient(), statusLivraison));
        sb.append("=".repeat(112)).append("\n");

        int largeurRef = 12, largeurNom = 50, largeurPrix = 10, largeurQte = 12, largeurTotal = 12;
        String formatEntete = "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" +
                largeurPrix + "s | %" + largeurQte + "s | %" + largeurTotal + "s |%n";

        String separateur = "+" + "-".repeat(largeurRef + 2)
                + "+" + "-".repeat(largeurNom + 2)
                + "+" + "-".repeat(largeurPrix + 2)
                + "+" + "-".repeat(largeurQte + 2)
                + "+" + "-".repeat(largeurTotal + 2) + "+\n";

        sb.append(separateur);
        sb.append(String.format(formatEntete, "Réf", "Produit", "Prix (€)", "Quantité", "Total (€)"));
        sb.append(separateur);

        double totalCommande = 0.0;

        if (getLignesCommandes() == null || getLignesCommandes().isEmpty()) {
            sb.append(String.format("| %-" +
                    (largeurRef + largeurNom + largeurPrix + largeurQte + largeurTotal + 13) +
                    "s |%n", "(aucun produit dans cette commande)"));
        } else {
            for (LigneCommande lc : getLignesCommandes()) {
                Produit p = lc.getProduitCommande();
                double totalLigne = p.getPrix() * lc.getQuantiteCommande();
                totalCommande += totalLigne;

                sb.append(String.format(Locale.US,
                        "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" + largeurPrix + ".2f | %" +
                                largeurQte + "d | %" + largeurTotal + ".2f |%n",
                        p.getRef(), p.getNom(), p.getPrix(),
                        lc.getQuantiteCommande(), totalLigne));
            }

            sb.append(separateur);
            sb.append(String.format(Locale.US,
                    "%" + (largeurRef + largeurNom + largeurPrix + largeurQte + 15) +
                            "s %.2f €%n", "TOTAL COMMANDE :", totalCommande));
        }

        return sb.toString();
    }
}
