package fr.cda.ihm;


import fr.cda.controllers.SiteController;
import fr.cda.util.LoggerUtil;

import javax.swing.*;
import java.io.IOException;



/**
 * Classe de définition de l'Interface Homme-Machine (IHM) principale de l'application de gestion de site de vente.

 * Elle initialise l'interface graphique (basée sur la classe Formulaire)
 * et gère les événements des boutons pour déclencher les actions de la logique métier
 * via le SiteController.
 */
public class GUISite implements FormulaireInt
{
    private SiteController siteController;  // la mediatheque


    public GUISite(SiteController siteController)
    {
        this.siteController = siteController;

        // charger les produits
        siteController.chargerProduitsDepuisFichier();
        siteController.chargerBonsDeCommandeDepuisFichier();

        // Creation du formulaire
        Formulaire form = new Formulaire("StockPilot",this,1400,730);

        //  Creation des elements de l'IHM
        //
        form.setPosition(20,10);
        form.addLabel("Afficher/modifier les produits du stock");
        form.addButton("AFF_STOCK","Afficher stock");
        form.addButton("MODIF_STOCK","Modifier stock");
        form.addLabel("");
        form.addLabel("Afficher tous les bons de commande");
        form.addButton("AFF_COMMANDES","Afficher commandes");
        form.addLabel("");
        form.addLabel("Rechercher/modifier une commande par numéro :");
        form.addText("NUM_COMMANDE", "", true, "");
        form.addButton("AFF_UNE_COMMANDE","Afficher");
        form.addButton("MODIFIER_COMMANDE","Modifier");
        form.addLabel("");
        form.addButton("LIVRER","Livrer");
        form.addLabel("");
        form.addButton("AFFICHER_TOTALVENTES","Afficher total ventes livrées");
        form.addLabel("");
        form.addLabel("Envoi du rapport des commandes livrées");
        form.addButton("ENVOYER_MAIL","Envoyer Mail");
        form.addLabel("Sauvegarde du stock et des commandes sur le FTP.");
        form.addButton("SAUVEGARDE_FTP","Sauvegarde FTP");
        form.setPosition(20,650);
        form.addButton("FERMER","FERMER");
        form.setPosition(350,0);
        form.addZoneText("RESULTATS","Resultats",
                            true,
                            "********** Bienvenue sur StockPilot ! **********",
                            1000,700);

        // Affichage du formulaire
        form.afficher();
    }

    // Methode appellee quand on clique dans un bouton
    public void submit(Formulaire form,String nomSubmit) throws Exception {

        if (nomSubmit.equals("AFF_STOCK"))
            {
                LoggerUtil.log.info("Afficher tous les produits du stock.");
                String res = siteController.afficherStockProduits();;
            form.setValeurChamp("RESULTATS",res);

          }

         //TODOModifier Stock
        if (nomSubmit.equals("MODIF_STOCK"))
        {
            GUIModifierStock guiModifierStock = new GUIModifierStock(siteController);
            form.setValeurChamp("RESULTATS","");
        }



        if (nomSubmit.equals("AFF_COMMANDES"))
            {
                LoggerUtil.log.info("Afficher toutes les commandes.");
                String res = siteController.afficherToutesLesCommandes();;
                form.setValeurChamp("RESULTATS",res);
            }

        if (nomSubmit.equals("AFF_UNE_COMMANDE"))
            {
                String saisie = form.getValeurChamp("NUM_COMMANDE");
                if(saisie == null || saisie.isBlank()){
                    form.setValeurChamp("RESULTATS", "Veuillez saisir un numéro de commande.");
                    return;
                }

                int numCommande;
                try {
                    numCommande = Integer.parseInt(saisie);
                }catch(NumberFormatException e){
                    form.setValeurChamp("RESULTATS", "Le numéro de commande doit être un nombre.");
                    return;
                }

                if (!siteController.existeCommande(numCommande)){
                    form.setValeurChamp("RESULTATS", "Aucune commande trouvée pour ce numéro : " + numCommande);
                    return;
                }
                String res = siteController.afficherUneCommande(numCommande);
                form.setValeurChamp("RESULTATS",res);
            }

        if(nomSubmit.equals("MODIFIER_COMMANDE")){
            String saisie = form.getValeurChamp("NUM_COMMANDE");
            if(saisie == null || saisie.isBlank()){
                form.setValeurChamp("RESULTATS", "Veuillez saisir un numéro de commande.");
                return;
            }

            int numCommande;
            try {
                numCommande = Integer.parseInt(saisie);
            }catch(NumberFormatException e){
                form.setValeurChamp("RESULTATS", "Le numéro de commande doit être un entier.");
                return;
            }

            if (siteController.commandeEstModifiable(numCommande)) {
                GUIModifierCommande ihmModifCommande = new GUIModifierCommande(siteController, numCommande);
                form.setValeurChamp("RESULTATS", "");
                form.setValeurChamp("NUM_COMMANDE","");
            } else {
                String res = "Modification impossible car la commande a déjà été livrée.";
                form.setValeurChamp("RESULTATS", res);

            }
        }

        if (nomSubmit.equals("LIVRER"))
        {
            String res = siteController.livrerCommandes();;
            form.setValeurChamp("RESULTATS",res);
            siteController.sauvegarderCommandesDansFichier();
            siteController.sauvegarderProduitsDansFichier();
        }


        if (nomSubmit.equals("AFFICHER_TOTALVENTES"))
        {
            String res = siteController.afficherTotalVentesLivrees();
            form.setValeurChamp("RESULTATS", res);
        }

        if(nomSubmit.equals("ENVOYER_MAIL")){
            LoggerUtil.log.info("Envoi du rapport des commandes livrées.");
            siteController.envoyerMail();
            String res = "Mail envoyé.";
            form.setValeurChamp("RESULTATS",res);


            JOptionPane.showMessageDialog(null, res, "Information", JOptionPane.INFORMATION_MESSAGE);
        }

        if(nomSubmit.equals("SAUVEGARDE_FTP")){
            LoggerUtil.log.info("Sauvegarde FTP.");
            siteController.backupFtpAES();
            String res = "Sauvegarde sur FTP effectuée.";
            form.setValeurChamp("RESULTATS",res);

            JOptionPane.showMessageDialog(null, res, "Information", JOptionPane.INFORMATION_MESSAGE);
        }

        if (nomSubmit.equals("VALIDER"))
        {
            form.fermer();
        }


        if (nomSubmit.equals("FERMER"))
            {
             form.fermer();
            }

    }

}