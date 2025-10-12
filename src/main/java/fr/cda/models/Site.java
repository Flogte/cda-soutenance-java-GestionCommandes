package fr.cda.models;

import java.util.ArrayList;
import java.util.List;

public class Site{
    private List <Commande>listeCommande;
    private List <Produit>listeProduitEnStock;

    public Site() {
        this.listeCommande = new ArrayList<>();
        this.listeProduitEnStock = new ArrayList<>();
    }


    public List<Commande> getListeCommande() {
        return listeCommande;
    }

    public void setListeCommande(List<Commande> listeCommande) {
        this.listeCommande = listeCommande;
    }

    public List<Produit> getListeProduitEnStock() {
        return listeProduitEnStock;
    }

    public void setListeProduitEnStock(List<Produit> listeProduitEnStock) {
        this.listeProduitEnStock = listeProduitEnStock;
    }

    public Produit trouverProduitParId(String ref) {
        for (Produit p : listeProduitEnStock) {
            if (p.getRef().equalsIgnoreCase(ref)) {
                return p;
            }
        }
        return null;
    }

    public Commande trouverCommandeParId(int ref) {
        for (Commande c : listeCommande) {
            if (c.getNumCommande() == ref) {
                return c;
            }
        }
        return null;
    }

}
