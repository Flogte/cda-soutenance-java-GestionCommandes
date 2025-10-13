package fr.cda.models;

public class LigneCommande {
    private Produit produitCommande;
    private int quantiteCommande;

    public LigneCommande(Produit produitCommande, int quantiteCommande) {
        this.produitCommande = produitCommande;
        this.quantiteCommande = quantiteCommande;
    }

    public Produit getProduitCommande() {
        return produitCommande;
    }

    public void setProduitCommande(Produit produitCommande) {
        this.produitCommande = produitCommande;
    }

    public int getQuantiteCommande() {
        return quantiteCommande;
    }

    public void setQuantiteCommande(int quantiteCommande) {
        this.quantiteCommande = quantiteCommande;
    }

    @Override
    public String toString() {
        return "LigneCommande{" +
                "produitCommande=" + produitCommande +
                ", quantiteCommande=" + quantiteCommande +
                '}';
    }
}
