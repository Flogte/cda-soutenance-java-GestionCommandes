package fr.cda.models;

import fr.cda.util.Utils;

import java.util.Locale;

public class Produit {
    private String ref;
    private String nom;
    private double prix;
    private int qteStock;

    public Produit(String ref, String nom, double prix, int qteStock) {
        this.ref = ref;
        this.nom = nom;
        this.prix = prix;
        this.qteStock = qteStock;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPrix() {
        return prix;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }

    public int getQteStock() {
        return qteStock;
    }

    public void setQteStock(int qteStock) {
        this.qteStock = qteStock;
    }

    @Override
    public String toString() {
        int largeurRef = 12;
        int largeurNom = 55;
        int largeurPrix = 10;
        int largeurQte = 10;

        // format unique pour une ligne produit
        String formatLigne = "| %-" + largeurRef + "s | %-" + largeurNom + "s | %" + largeurPrix + ".2f | %" + largeurQte + "d |%n";
        return String.format(Locale.US,formatLigne, getRef(), getNom(), getPrix(), getQteStock());
    }
}

