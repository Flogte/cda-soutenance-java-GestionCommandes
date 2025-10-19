package fr.cda.controllers;

import brevo.ApiClient;
import brevo.ApiException;
import brevo.Configuration;
import brevo.auth.ApiKeyAuth;
import brevoApi.TransactionalEmailsApi;
import brevoModel.SendSmtpEmail;
import brevoModel.SendSmtpEmailAttachment;
import brevoModel.SendSmtpEmailSender;
import brevoModel.SendSmtpEmailTo;
import fr.cda.factory.CommandeFactory;
import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.models.Produit;
import fr.cda.models.Site;
import fr.cda.tasks.TaskBackupFTPenAES;
import fr.cda.tasks.TaskEnvoyerMail;
import fr.cda.util.ChiffrementAES;
import fr.cda.util.Config;
import fr.cda.util.LoggerUtil;


import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import java.time.LocalDateTime;
import java.util.*;

public class SiteController {
    private Site site;

    public SiteController(Site site) {
        this.site = site;
    }

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public void chargerProduitsDepuisFichier() {
        List<Produit> produits = new ArrayList<>();
        File fichier = new File("data/Produits.txt");

        LoggerUtil.log.info("=== Début du chargement des produits depuis le fichier " + fichier.getName() + " ===");

        // Vérification de l’existence du fichier
        if (!fichier.exists()) {
            LoggerUtil.log.error("Fichier introuvable : " + fichier.getAbsolutePath());
            return;
        }

        LoggerUtil.log.debug("Fichier trouvé : " + fichier.getAbsolutePath());

        int ligneCount = 0;
        int produitsAjoutes = 0;

        // Lecture du fichier ligne par ligne
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                ligneCount++;

                // Ignorer les lignes vides
                if (ligne.isBlank()) {
                    LoggerUtil.log.debug("Ligne " + ligneCount + " vide - ignorée");
                    continue;
                }

                String[] elements = ligne.split(";");
                if (elements.length == 4) {
                    try {
                        String ref = elements[0].trim();
                        String nom = elements[1].trim();
                        double prix = Double.parseDouble(elements[2].trim());
                        int qteStock = Integer.parseInt(elements[3].trim());

                        Produit p = new Produit(ref, nom, prix, qteStock);
                        produits.add(p);
                        produitsAjoutes++;

                        LoggerUtil.log.debug("Produit ajouté : " + p);
                    } catch (NumberFormatException e) {
                        LoggerUtil.log.warn("Erreur de format numérique à la ligne " + ligneCount + " : " + ligne);
                    }
                } else {
                    LoggerUtil.log.warn("Ligne mal formatée (" + ligneCount + ") : " + ligne);
                }
            }

            LoggerUtil.log.info("Lecture terminée : " + produitsAjoutes + " produits chargés sur " + ligneCount + " lignes.");
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture du fichier : " + e.getMessage(), e);
        }

        site.setListeProduitEnStock(produits);
        LoggerUtil.log.info("Liste des produits mise à jour dans le site (" + produits.size() + " produits).");
        LoggerUtil.log.info("=== Fin du chargement des produits ===");
    }

    public void sauvegarderProduitsDansFichier() {
        File fichier = new File("data/Produits.txt");

        LoggerUtil.log.info("=== Début de la savegarde des produits dans le fichier le fichier " + fichier.getName() + " ===");

        if (!fichier.exists()) {
            LoggerUtil.log.warn("Fichier" + fichier.toString() + "introuvable");
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
            String ligne;

            for (Produit p : site.getListeProduitEnStock()) {
                String ligneTexte = String.format(Locale.US, "%s;%s;%s;%d",
                        p.getRef(),
                        p.getNom(),
                        (p.getPrix()),
                        p.getQteStock());
                bw.write(ligneTexte);
                bw.newLine();

            }

        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de la sauvegarde des produits : " + e.getMessage());
        }
    }


    public String afficherStockProduits() {
        List<Produit> produits = site.getListeProduitEnStock();
        LoggerUtil.log.info("Affichage du stock demandé à " + LocalDateTime.now());
        if (produits == null || produits.isEmpty()) {
            LoggerUtil.log.info("Aucun produit en stock à " + LocalDateTime.now());
            return "Aucun produit en stock.";

        }

        int largeurRef = 12;
        int largeurNom = 55;
        int largeurPrix = 10;
        int largeurQte = 10;

        StringBuilder sb = new StringBuilder();
        String separateur = "+" + "-".repeat(largeurRef + 2)
                + "+" + "-".repeat(largeurNom + 2)
                + "+" + "-".repeat(largeurPrix + 2)
                + "+" + "-".repeat(largeurQte + 2)
                + "+\n";

        sb.append("=".repeat(100)).append("\n");
        sb.append("STOCK DU ").append(LocalDate.now()).append("\n");
        sb.append("=".repeat(100)).append("\n");
        sb.append(separateur);
        sb.append(String.format("| %-" + largeurRef + "s | %-" + largeurNom + "s | %-" + largeurPrix + "s | %-" + largeurQte + "s |%n",
                "Référence", "Nom", "Prix (€)", "Quantité"));
        sb.append(separateur);

        for (Produit p : produits) {
            sb.append(p.toString());  // On réutilise ici le toString() du produit
        }

        sb.append(separateur);
        LoggerUtil.log.info(produits.size() + " produits affichés.");
        LoggerUtil.log.info(sb.toString());
        return sb.toString();
    }


    public void chargerBonsDeCommandeDepuisFichier() {
        List<Commande> listeCommandes = new ArrayList<>();
        File fichier = new File("data/Commandes.txt");

        LoggerUtil.log.info("=== Début du chargement des bons de commande depuis le fichier " + fichier.getName() + " ===");

        if (!fichier.exists()) {
            LoggerUtil.log.error("Fichier introuvable : " + fichier.getAbsolutePath());
            return;
        }

        LoggerUtil.log.debug("Fichier trouvé : " + fichier.getAbsolutePath());

        int ligneCount = 0;
        int commandesAjoutees = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;

            while ((ligne = br.readLine()) != null) {
                ligneCount++;

                if (ligne.isBlank()) {
                    LoggerUtil.log.debug("Ligne " + ligneCount + " vide - ignorée");
                    continue;
                }
                //On découpe chaque ligne en 6 élements
                String[] elements = ligne.split(";", 6);
                if (elements.length == 6) {
                    try {
                        int numCommande = Integer.parseInt(elements[0].trim());
                        String dateCreation = elements[1].trim();
                        String nomClient = elements[2].trim();

                        //Meme procédé pour l'élément à l'index 3 qui contient lui-même deux éléments (refProduitCommande et quantiteProduitCommande)
                        String[] refEtQuantiteProduit = elements[3].trim().split("=");
                        String refProduitCommande = refEtQuantiteProduit[0].trim();
                        int quantiteProduitCommande = Integer.parseInt(refEtQuantiteProduit[1].trim());

                        Produit produitCommande = site.trouverProduitParId(refProduitCommande);
                        if (produitCommande == null) {
                            LoggerUtil.log.warn("Ligne " + ligneCount + " : produit " + refProduitCommande + " introuvable dans le stock.");
                            continue;
                        }

                        LigneCommande ligneCommande = new LigneCommande(produitCommande, quantiteProduitCommande);
                        boolean estLivree = Boolean.parseBoolean(elements[4]);
                        String commentaireSiLivraisonImpossible = elements[5];

                        Commande commandeExistante = null;
                        for (Commande c : listeCommandes) {
                            if (c.getNumCommande() == numCommande) {
                                commandeExistante = c;
                                break;
                            }
                        }

                        if (commandeExistante == null) {
                            List<LigneCommande> listeLignesCommandes = new ArrayList<>();
                            listeLignesCommandes.add(ligneCommande);

                            if (existeCommande(numCommande)) {
                                LoggerUtil.log.warn("Commande déjà existante : " + numCommande);
                                continue;
                            }

                            try {
                                Commande nouvelleCommande = CommandeFactory.createCommande(
                                        numCommande,
                                        dateCreation,
                                        nomClient,
                                        listeLignesCommandes,
                                        estLivree,
                                        commentaireSiLivraisonImpossible
                                );
                                listeCommandes.add(nouvelleCommande);
                            } catch (IllegalArgumentException e) {
                                LoggerUtil.log.warn("Impossible de créer la commande " + numCommande + " : " + e.getMessage());
                            }
                            commandesAjoutees++;

                            LoggerUtil.log.info("Nouvelle commande ajoutée : " + numCommande + " (" + nomClient + ")");
                        } else {
                            commandeExistante.getLignesCommandes().add(ligneCommande);
                            LoggerUtil.log.info("Ligne ajoutée à la commande existante " + numCommande + " : " + refProduitCommande + "=" + quantiteProduitCommande);
                        }

                        LoggerUtil.log.info("Commande " + numCommande + " : " + refProduitCommande + "=" + quantiteProduitCommande);

                    } catch (NumberFormatException e) {
                        LoggerUtil.log.warn("Erreur de format numérique à la ligne " + ligneCount + " : " + ligne);
                    }
                } else {
                    LoggerUtil.log.warn("Ligne mal formatée (" + ligneCount + ") : " + ligne);
                }
            }

            LoggerUtil.log.info("Lecture terminée : " + commandesAjoutees + " commandes créées sur " + ligneCount + " lignes.");
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture du fichier : " + e.getMessage(), e);
        }

        site.setListeCommande(listeCommandes);
        LoggerUtil.log.info("Liste des commandes mise à jour dans le site (" + listeCommandes.size() + " commandes).");
        LoggerUtil.log.info("=== Fin du chargement des bons de commande ===");
    }

    public void sauvegarderCommandesDansFichier() {
        File fichier = new File("data/Commandes.txt");

        LoggerUtil.log.info("=== Début de la sauvegarde des commandes dans le fichier " + fichier.getName() + " ===");

        int commandesSauvegardees = 0;
        int lignesEcrites = 0;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
            List<Commande> commandes = getSite().getListeCommande();

            if (commandes == null || commandes.isEmpty()) {
                LoggerUtil.log.warn("Aucune commande à sauvegarder.");
            } else {
                LoggerUtil.log.debug(commandes.size() + " commande(s) à traiter.");
            }

            for (Commande c : commandes) {
                commandesSauvegardees++;
                LoggerUtil.log.debug("Sauvegarde de la commande n°" + c.getNumCommande() + " (" + c.getNomClient() + ")");

                for (LigneCommande l : c.getLignesCommandes()) {
                    String ref = l.getProduitCommande().getRef();
                    int quantite = l.getQuantiteCommande();

                    String ligneTexte = String.format(
                            "%d;%s;%s;%s=%d;%b;%s",
                            c.getNumCommande(),
                            c.getDateCreation(),
                            c.getNomClient(),
                            ref, quantite,
                            c.getEstLivree(),
                            c.getCommentaireSiLivraisonImpossible()
                    );

                    bw.write(ligneTexte);
                    bw.newLine();
                    lignesEcrites++;

                    LoggerUtil.log.debug("Ligne écrite : " + ligneTexte);
                }
            }

            LoggerUtil.log.info("Sauvegarde terminée : " + lignesEcrites + " lignes écrites pour " + commandesSauvegardees + " commande(s).");

        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de la sauvegarde des commandes : " + e.getMessage(), e);
        }

        LoggerUtil.log.info("=== Fin de la sauvegarde des commandes ===");
    }


    public String afficherToutesLesCommandes() {
        List<Commande> commandes = site.getListeCommande();

        if (commandes == null || commandes.isEmpty()) {
            return "Aucune commande disponible.";
        }

        StringBuilder sb = new StringBuilder();
        for (Commande c : commandes) {
            sb.append(c.toString());
            sb.append("\n \n \n");
        }

        return sb.toString();
    }

    public String afficherUneCommande(int ref) {
        LoggerUtil.log.info("=== Affichage de la commande n°" + ref + " ===");

        Commande commandeRecherchee = site.trouverCommandeParId(ref);
        if (commandeRecherchee == null) {
            LoggerUtil.log.warn("Commande n°" + ref + " introuvable.");
            return "Commande introuvable.";
        }

        LoggerUtil.log.debug("Commande trouvée : " + commandeRecherchee);
        LoggerUtil.log.info("Affichage terminé pour la commande n°" + ref);
        return commandeRecherchee.toString();
    }

    public boolean existeCommande(int ref) {
        LoggerUtil.log.debug("Vérification de l'existence de la commande n°" + ref);

        List<Commande> commandes = site.getListeCommande();
        if (commandes == null || commandes.isEmpty()) {
            LoggerUtil.log.warn("La liste des commandes est vide.");
            return false;
        }

        for (Commande c : commandes) {
            if (ref == c.getNumCommande()) {
                LoggerUtil.log.debug("Commande n°" + ref + " trouvée.");
                return true;
            }
        }

        LoggerUtil.log.warn("Commande n°" + ref + " inexistante.");
        return false;
    }


    public String livrerCommandes() {
        LoggerUtil.log.info("=== Début du processus de livraison des commandes ===");

        StringBuilder sb = new StringBuilder();
        List<Commande> commandes = site.getListeCommande();
        List<Produit> produits = site.getListeProduitEnStock();

        if (commandes == null || commandes.isEmpty()) {
            LoggerUtil.log.warn("Aucune commande à livrer.");
            return "Aucune commande à livrer.";
        }

        int commandesLivrees = 0;
        int commandesEchouees = 0;

        for (Commande c : commandes) {
            LoggerUtil.log.info("Traitement de la commande n°" + c.getNumCommande());
            boolean peutLivrer = true;
            StringBuilder erreursCommande = new StringBuilder();

            for (LigneCommande l : c.getLignesCommandes()) {
                Produit p = site.trouverProduitParId(l.getProduitCommande().getRef());

                // Produit inexistant dans le stock
                if (!produits.contains(l.getProduitCommande())) {
                    peutLivrer = false;
                    erreursCommande.append("- Le produit ")
                            .append(l.getProduitCommande().getNom())
                            .append(" n'existe pas dans le stock !\n");
                    LoggerUtil.log.warn("Commande " + c.getNumCommande() + " : produit " + l.getProduitCommande().getRef() + " introuvable dans le stock.");
                }

                // Produit en stock mais quantité insuffisante
                if (p != null && l.getQuantiteCommande() > p.getQteStock()) {
                    peutLivrer = false;
                    int nbProduitManquant = l.getQuantiteCommande() - p.getQteStock();
                    erreursCommande.append("Manque ").append(nbProduitManquant).append(" ").append(p.getNom()).append("\n");
                    LoggerUtil.log.warn("Commande " + c.getNumCommande() + " : stock insuffisant pour le produit " + p.getRef() + " (manque " + nbProduitManquant + ")");
                }
            }

            if (peutLivrer) {
                for (LigneCommande l : c.getLignesCommandes()) {
                    Produit p = site.trouverProduitParId(l.getProduitCommande().getRef());
                    int ancienneQte = p.getQteStock();
                    p.setQteStock(ancienneQte - l.getQuantiteCommande());
                    LoggerUtil.log.debug("Stock mis à jour pour le produit " + p.getRef() + " : " + ancienneQte + " → " + p.getQteStock());
                }
                c.setEstLivree(true);
                commandesLivrees++;
                LoggerUtil.log.info("Commande n°" + c.getNumCommande() + " livrée avec succès.");
                sb.append(site.trouverCommandeParId(c.getNumCommande()));
                sb.append("Livrée avec succès !\n\n");
            } else {
                c.setEstLivree(false);
                commandesEchouees++;
                LoggerUtil.log.warn("Commande n°" + c.getNumCommande() + " non livrée : problème(s) détecté(s).");
                sb.append(site.trouverCommandeParId(c.getNumCommande()));
                sb.append(erreursCommande.toString());
                sb.append("\n \n");
            }
        }

        LoggerUtil.log.info("Livraison terminée : " + commandesLivrees + " commande(s) livrée(s), " + commandesEchouees + " en échec.");
        LoggerUtil.log.info("=== Fin du processus de livraison ===");

        return sb.toString();
    }

    public boolean commandeEstModifiable(int numCommande) {
        LoggerUtil.log.debug("Vérification si la commande n°" + numCommande + " est modifiable.");

        Commande commande = site.trouverCommandeParId(numCommande);
        if (commande == null) {
            LoggerUtil.log.warn("Commande n°" + numCommande + " introuvable — modification impossible.");
            return false;
        }

        if (commande.getEstLivree()) {
            LoggerUtil.log.info("Commande n°" + numCommande + " déjà livrée — non modifiable.");
            return false;
        }

        LoggerUtil.log.debug("Commande n°" + numCommande + " est encore modifiable.");
        return true;
    }

    public double calculTotalVentesLivrees() {
        LoggerUtil.log.info("=== Début du calcul du total des ventes livrées ===");

        List<Commande> listeCommandes = site.getListeCommande();
        double totalVentes = 0;

        if (listeCommandes == null || listeCommandes.isEmpty()) {
            LoggerUtil.log.warn("Aucune commande dans la liste — total ventes = 0.");
            return 0;
        }

        int commandesComptabilisees = 0;
        int commandesIgnorees = 0;

        for (Commande c : listeCommandes) {
            if (c.getEstLivree()) {
                double totalCommande = 0;
                for (LigneCommande l : c.getLignesCommandes()) {
                    double totalLigneCommande = l.getQuantiteCommande() * l.getProduitCommande().getPrix();
                    totalCommande += totalLigneCommande;
                    LoggerUtil.log.debug(
                            String.format("Commande %d — %s x %d = %.2f €",
                                    c.getNumCommande(),
                                    l.getProduitCommande().getRef(),
                                    l.getQuantiteCommande(),
                                    totalLigneCommande)
                    );
                }
                totalVentes += totalCommande;
                commandesComptabilisees++;
                LoggerUtil.log.info(
                        String.format("Commande %d comptabilisée : total %.2f €", c.getNumCommande(), totalCommande)
                );
            } else {
                commandesIgnorees++;
                LoggerUtil.log.debug("Commande " + c.getNumCommande() + " ignorée (non livrée).");
            }
        }

        LoggerUtil.log.info(
                String.format("Calcul terminé : %.2f € total, %d commande(s) comptabilisée(s), %d ignorée(s).",
                        totalVentes, commandesComptabilisees, commandesIgnorees)
        );
        LoggerUtil.log.info("=== Fin du calcul du total des ventes livrées ===");

        return totalVentes;
    }

    public String afficherTotalVentesLivrees() {
        LoggerUtil.log.info("=== Début du calcul et affichage du total des ventes livrées ===");

        List<Commande> commandes = site.getListeCommande();
        if (commandes == null || commandes.isEmpty()) {
            LoggerUtil.log.warn("Aucune commande enregistrée — total ventes = 0 €.");
            return "Aucune commande enregistrée.";
        }

        StringBuilder rapport = new StringBuilder();
        rapport.append("=== RAPPORT DES VENTES LIVRÉES ===\n");

        double totalGlobal = 0;
        int nbCommandesLivrees = 0;
        int nbCommandesIgnorees = 0;

        for (Commande c : commandes) {
            if (!c.getEstLivree()) {
                nbCommandesIgnorees++;
                rapport.append(String.format("Commande %d (%s) ignorée (non livrée)\n",
                        c.getNumCommande(), c.getNomClient()));
                continue;
            }

            nbCommandesLivrees++;
            double totalCommande = 0;
            rapport.append(String.format("\nCommande %d (%s) :\n",
                    c.getNumCommande(), c.getNomClient()));

            for (LigneCommande l : c.getLignesCommandes()) {
                double totalLigne = l.getQuantiteCommande() * l.getProduitCommande().getPrix();
                totalCommande += totalLigne;

                rapport.append(String.format("   - %s x %d = %.2f €\n",
                        l.getProduitCommande().getRef(),
                        l.getQuantiteCommande(),
                        totalLigne));
            }

            rapport.append(String.format("   => Total commande : %.2f €\n", totalCommande));
            totalGlobal += totalCommande;
        }

        rapport.append("\n-----------------------------------\n");
        rapport.append(String.format("TOTAL GLOBAL : %.2f €\n", totalGlobal));
        rapport.append(String.format("%d commande(s) livrée(s), %d ignorée(s)\n",
                nbCommandesLivrees, nbCommandesIgnorees));
        rapport.append("===================================");

        LoggerUtil.log.info(String.format(
                "Ventes livrées calculées : %.2f € (%d livrées, %d ignorées)",
                totalGlobal, nbCommandesLivrees, nbCommandesIgnorees));

        return rapport.toString();
    }

    public Path genererFichierRapportVentesLivrees() {
        LoggerUtil.log.info("=== Génération du fichier des ventes livrées ===");

        String rapport = afficherTotalVentesLivrees();  // Ton affichage texte complet
        Path cheminFichier = Paths.get("data/CommandesLivrees.txt");

        try {
            Files.writeString(cheminFichier, rapport, StandardCharsets.UTF_8);
            LoggerUtil.log.info("Fichier rapport écrit : " + cheminFichier.toAbsolutePath());
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de l’écriture du fichier de rapport : " + e.getMessage(), e);
        }

        return cheminFichier;
    }

    public void envoyerMail() {
        Path cheminFichier = genererFichierRapportVentesLivrees();
        Thread t = new Thread(new TaskEnvoyerMail(cheminFichier));
        t.start();
    }

    public void backupFtpAES() throws Exception {
        File fichierProduits = new File(Config.getProduitsFile());
        File fichierCommandes = new File(Config.getCommandesFile());
        File fichierProduitsAES = new File(Config.getProduitsAESFile());
        File fichierCommandesAES = new File(Config.getCommandesAESFile());
        try {
            ChiffrementAES.chiffrerFichier(fichierProduits, fichierProduitsAES, Config.getAesPassword());
            ChiffrementAES.chiffrerFichier(fichierCommandes, fichierCommandesAES,Config.getAesPassword() );


            Thread t1 = new Thread(new TaskBackupFTPenAES(fichierProduitsAES));
            t1.start();

            Thread t2 = new Thread(new TaskBackupFTPenAES(fichierCommandesAES));
            t2.start();
        }catch (Exception e) {
            e.printStackTrace();
        }

    }
}


