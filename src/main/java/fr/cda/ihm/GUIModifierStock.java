package fr.cda.ihm;


import fr.cda.controllers.SiteController;
import fr.cda.models.Produit;


/**
 * Classe de l'Interface Homme-Machine (IHM) dédiée à la modification manuelle des quantités
 * de produits dans le stock.
 * Cette fenêtre présente un champ de saisie pour chaque produit existant,
 * permettant à l'utilisateur de mettre à jour directement l'inventaire.
 */
public class GUIModifierStock implements FormulaireInt {

    private SiteController siteController;  // la mediatheque


    public GUIModifierStock(SiteController siteController)
    {
        this.siteController = siteController;

        // Creation du formulaire
        Formulaire form = new Formulaire("Modifier Stock",this,400,1000);
        form.setPosition(20,10);
        for (Produit produitEnStock : siteController.getSite().getListeProduitEnStock()){
            form.addLabel(produitEnStock.getNom());
            form.addText("Qté en stock","Qté en stock",false,String.valueOf(produitEnStock.getQteStock()));
            form.addText(produitEnStock.getRef(),produitEnStock.getRef(),true,String.valueOf(produitEnStock.getQteStock()));
            form.addPosition(0, 10);
        }
        form.addButton("VALIDER_MODIFS","Enregistrer");
        form.addButton("FERMER","Fermer");
        // Affichage du formulaire
        form.afficher();
    }


    // Methode appellee quand on clique dans un bouton
    public void submit(Formulaire form,String nomSubmit) {
        if (nomSubmit.equals("VALIDER_MODIFS")) {
            for (Produit produitStock : siteController.getSite().getListeProduitEnStock()) {
                // On retrouve la valeur saisie dans le formulaire grâce à la référence produit
                String saisie = form.getValeurChamp(produitStock.getRef());

                // Vérifier que la saisie n'est pas vide
                if (saisie == null || saisie.isBlank()) {
                    form.setValeurChamp("RESULTATS", "La quantité du produit " + produitStock.getRef() + " est vide.");
                    return;
                }

                // Vérifier que la saisie est bien un entier
                int nouvelleQuantite;
                try {
                    nouvelleQuantite = Integer.parseInt(saisie);
                    if (nouvelleQuantite < 0) {
                        form.setValeurChamp("RESULTATS", "La quantité du produit " + produitStock.getRef() + " doit être supérieure ou égale à 0");
                        break;
                    }
                } catch (NumberFormatException e) {
                    form.setValeurChamp("RESULTATS", "La quantité du produit " + produitStock.getRef() + " doit être un entier.");
                    return;
                }

                // Mettre à jour la quantité de la ligne de commande
                produitStock.setQteStock(nouvelleQuantite);
            }
            siteController.sauvegarderProduitsDansFichier();
        }

        if(nomSubmit.equals("FERMER")){
            form.fermer();
        }


    }


    }
