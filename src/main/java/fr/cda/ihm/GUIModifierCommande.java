package fr.cda.ihm;


import fr.cda.controllers.SiteController;
import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.util.LoggerUtil;

import java.util.ArrayList;
import java.util.List;


public class GUIModifierCommande implements FormulaireInt {

    private SiteController siteController;  // la mediatheque
    private int numCommande;

    public GUIModifierCommande(SiteController siteController, int numCommande)
    {
        this.siteController = siteController;
        this.numCommande = numCommande;


        Commande c = siteController.getSite().trouverCommandeParId(numCommande);

        // Creation du formulaire
        Formulaire form = new Formulaire("Site de vente",this,400,300);
        form.setPosition(20,10);
        List<LigneCommande> listeLigneCommande = new ArrayList<>();
        listeLigneCommande = c.getLignesCommandes();
        for (LigneCommande l : listeLigneCommande){
            int stockDisponible = l.getProduitCommande().getQteStock();
            form.addText(l.getProduitCommande().getRef() + "_STOCK", "Stock disponnible :", false, String.valueOf(stockDisponible));
            form.addText(l.getProduitCommande().getRef(),l.getProduitCommande().getNom(),true,String.valueOf(l.getQuantiteCommande()));


            form.addPosition(0, 10);
        }
        form.addButton("VALIDER_MODIFS","Enregistrer");
        form.setPosition(20,260);
        form.addButton("FERMER","FERMER");


        String commande = siteController.afficherUneCommande(numCommande);
        form.setValeurChamp("RESULTATS",commande);

        // Affichage du formulaire
        form.afficher();
    }

    // Methode appellee quand on clique dans un bouton
    public void submit(Formulaire form,String nomSubmit) {
        if (nomSubmit.equals("VALIDER_MODIFS")) {

            // Récupérer la commande actuelle
            Commande commande = siteController.getSite().trouverCommandeParId(numCommande);

            // Parcourir toutes les lignes de la commande
            for (LigneCommande ligne : commande.getLignesCommandes()) {

                // On retrouve la valeur saisie dans le formulaire grâce à la référence produit
                String refProduit = ligne.getProduitCommande().getRef();
                String saisie = form.getValeurChamp(refProduit);

                // Vérifier que la saisie n'est pas vide
                if (saisie == null || saisie.isBlank()) {
                    form.setValeurChamp("RESULTATS", "La quantité du produit " + refProduit + " est vide.");
                    return;
                }

                // Vérifier que la saisie est bien un entier
                int nouvelleQuantite;
                try {
                    nouvelleQuantite = Integer.parseInt(saisie);
                    if (nouvelleQuantite < 0) {
                        form.setValeurChamp("RESULTATS", "La quantité du produit " + refProduit + " doit être supérieure ou égale à 0");
                        break;
                    }
                } catch (NumberFormatException e) {
                    form.setValeurChamp("RESULTATS", "La quantité du produit " + refProduit + " doit être un entier.");
                    return;
                }

                // Mettre à jour la quantité de la ligne de commande
                ligne.setQuantiteCommande(nouvelleQuantite);
            }

            // Si tout s'est bien passé : message de confirmation
            form.setValeurChamp("RESULTATS", "Les modifications ont été enregistrées avec succès.");
            siteController.sauvegarderCommandesDansFichier();
        }

    if(nomSubmit.equals("FERMER")){
        form.fermer();
    }

    }
}
