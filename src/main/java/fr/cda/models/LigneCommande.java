package fr.cda.models;

/**
 * Représente un article spécifique dans une commande client.
 * Cette classe associe un {@link Produit} à une quantité commandée.
 * <p>
 * Elle constitue une des lignes du bon de commande et permet de
 * calculer le total associé à chaque produit commandé.
 * </p>
 *
 * @author <PRIVATE_PERSON>
 * @version 1.0
 */
public class LigneCommande {

    /** Produit concerné par la commande. */
    private Produit produitCommande;

    /** Quantité commandée du produit. */
    private int quantiteCommande;

    /**
     * Construit une ligne de commande à partir d’un produit et de la quantité souhaitée.
     *
     * @param produitCommande le produit commandé
     * @param quantiteCommande la quantité demandée pour ce produit
     */
    public LigneCommande(Produit produitCommande, int quantiteCommande) {
        this.produitCommande = produitCommande;
        this.quantiteCommande = quantiteCommande;
    }

    /**
     * Retourne le produit associé à cette ligne de commande.
     *
     * @return le produit commandé
     */
    public Produit getProduitCommande() {
        return produitCommande;
    }

    /**
     * Définit le produit associé à cette ligne de commande.
     *
     * @param produitCommande le nouveau produit commandé
     */
    public void setProduitCommande(Produit produitCommande) {
        this.produitCommande = produitCommande;
    }

    /**
     * Retourne la quantité commandée pour le produit.
     *
     * @return la quantité commandée
     */
    public int getQuantiteCommande() {
        return quantiteCommande;
    }

    /**
     * Modifie la quantité commandée pour le produit.
     *
     * @param quantiteCommande la nouvelle quantité à définir
     */
    public void setQuantiteCommande(int quantiteCommande) {
        this.quantiteCommande = quantiteCommande;
    }

    /**
     * Retourne une représentation textuelle simple de la ligne de commande,
     * incluant le produit et la quantité commandée.
     *
     * @return chaîne de caractères décrivant la ligne de commande
     */
    @Override
    public String toString() {
        return "LigneCommande{" +
                "produitCommande=" + produitCommande +
                ", quantiteCommande=" + quantiteCommande +
                '}';
    }
}
