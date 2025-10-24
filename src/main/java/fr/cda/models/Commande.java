package fr.cda.models;

import fr.cda.util.Utils;

import java.util.List;
import java.util.Locale;

public class Commande {
    private int numCommande;
    private String dateCreation;
    private String nomClient;
    private List<LigneCommande> lignesCommandes;
    private Boolean estLivree;
    private String commentaireSiLivraisonImpossible;

    public Commande(int numCommande, String dateCreation, String nomClient, List<LigneCommande> lignesCommandes, Boolean livre, String commentaireSiLivraisonImpossible) {
        this.numCommande = numCommande;
        this.dateCreation = dateCreation;
        this.nomClient = nomClient;
        this.lignesCommandes = lignesCommandes;
        this.estLivree = livre;
        this.commentaireSiLivraisonImpossible = commentaireSiLivraisonImpossible;
    }

    public int getNumCommande() {
        return numCommande;
    }

    public Boolean getEstLivree() {
        return estLivree;
    }

    public void setEstLivree(Boolean estLivree) {
        this.estLivree = estLivree;
    }

    public void setNumCommande(int numCommande) {
        this.numCommande = numCommande;
    }

    public String getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(String dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public List<LigneCommande> getLignesCommandes() {
        return lignesCommandes;
    }

    public void setLignesCommandes(List<LigneCommande> lignesCommandes) {
        this.lignesCommandes = lignesCommandes;
    }

    public Boolean getLivre() {
        return estLivree;
    }

    public void setLivre(Boolean livre) {
        this.estLivree = livre;
    }

    public String getCommentaireSiLivraisonImpossible() {
        return commentaireSiLivraisonImpossible;
    }

    public void setCommentaireSiLivraisonImpossible(String commentaireSiLivraisonImpossible) {
        this.commentaireSiLivraisonImpossible = commentaireSiLivraisonImpossible;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        String statusLivraison = getLivre() ? "Livrée" : "Non livrée";

        // En-tête de la commande
        sb.append("=".repeat(112)).append("\n");
        sb.append(String.format("COMMANDE N° %-6d | DATE : %-12s | CLIENT : %-30s| STATUS : %s%n",
                getNumCommande(), getDateCreation(), getNomClient(), statusLivraison));
        sb.append("=".repeat(112)).append("\n");

        // Largeurs des colonnes
        int largeurRef = 12;
        int largeurNom = 50;
        int largeurPrix = 10;
        int largeurQte = 12;
        int largeurTotal = 12;

        String formatEntete = "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" + largeurPrix + "s | %" + largeurQte + "s | %" + largeurTotal + "s |%n";
        String formatLigne = "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" + largeurPrix + ".2f | %" + largeurQte + "d | %" + largeurTotal + ".2f |%n";

        String separateur = "+" + "-".repeat(largeurRef + 2)
                + "+" + "-".repeat(largeurNom + 2)
                + "+" + "-".repeat(largeurPrix + 2)
                + "+" + "-".repeat(largeurQte + 2)
                + "+" + "-".repeat(largeurTotal + 2)
                + "+\n";

        sb.append(separateur);
        sb.append(String.format(formatEntete, "Réf", "Produit", "Prix (€)", "Quantité", "Total (€)"));
        sb.append(separateur);

        double totalCommande = 0.0;

        if (getLignesCommandes() == null || getLignesCommandes().isEmpty()) {
            sb.append(String.format("| %-" + (largeurRef + largeurNom + largeurPrix + largeurQte + largeurTotal + 13) + "s |%n",
                    "(aucun produit dans cette commande)"));
        } else {
            for (LigneCommande lc : getLignesCommandes()) {
                Produit p = lc.getProduitCommande();
                double totalLigne = p.getPrix() * lc.getQuantiteCommande();
                totalCommande += totalLigne;

                sb.append(String.format(Locale.US,
                        "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" + largeurPrix + ".2f | %" + largeurQte + "d | %" + largeurTotal + ".2f |%n",
                        p.getRef(),
                        p.getNom(),
                        p.getPrix(),
                        lc.getQuantiteCommande(),
                        totalLigne));
                if(!getLivre()){

                }

            }

            sb.append(separateur);

            // Total commande avec point décimal
            sb.append(String.format(Locale.US, "%" + (largeurRef + largeurNom + largeurPrix + largeurQte + 15) + "s %.2f €%n",
                    "TOTAL COMMANDE :", totalCommande));
            //TODO afficher produits manquants SI etat commande NON livree

        }

        return sb.toString();
    }

}


