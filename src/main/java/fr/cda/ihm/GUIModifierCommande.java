package fr.cda.ihm;


import fr.cda.controllers.SiteController;
import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.util.LoggerUtil;

import java.util.ArrayList;
import java.util.List;
/**
 * Classe de l'Interface Homme-Machine (IHM) dédiée à la modification des quantités
 * de produits pour une commande spécifique.
 * <p>
 * Cette fenêtre permet à l'utilisateur de changer les quantités commandées de chaque
 * ligne, tant que la commande n'est pas encore livrée.
 */

public class GUIModifierCommande implements FormulaireInt {

    private SiteController siteController;  // la mediatheque
    private int numCommande;

    public GUIModifierCommande(SiteController siteController, int numCommande)
    {
        this.siteController = siteController;
        this.numCommande = numCommande;


        Commande c = siteController.getSite().trouverCommandeParId(numCommande);

        // Creation du formulaire
        Formulaire form = new Formulaire("Modifier Commande",this,400,300);
        form.setPosition(20,10);
        List<LigneCommande> listeLigneCommande;
        listeLigneCommande = c.getLignesCommandes();
        for (LigneCommande l : listeLigneCommande){
            //pour chaque ligne de commande on affiche le stock disponible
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

            // on écupèrere la commande
            Commande commande = siteController.getSite().trouverCommandeParId(numCommande);

            for (LigneCommande ligne : commande.getLignesCommandes()) {

                // on retrouve la valeur saisie dans le formulaire grâce à la référence produit
                String refProduit = ligne.getProduitCommande().getRef();
                String saisie = form.getValeurChamp(refProduit);

                if (saisie == null || saisie.isBlank()) {
                    form.setValeurChamp("RESULTATS", "La quantité du produit " + refProduit + " est vide.");
                    return;
                }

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
