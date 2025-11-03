package fr.cda.controllers;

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
import java.util.*;

import static fr.cda.util.Config.getProduitsFile;


/**
 * Classe contrôleur principale gérant toute la logique métier de l'application.
 * Ce contrôleur est responsable des interactions avec les fichiers, de la gestion du stock,
 * de la livraison des commandes, de la génération des rapports et de la sauvegarde des données.
 * Il interagit directement avec l'objet Site qui stocke les données en mémoire.
 */
public class SiteController {
    private Site site;

    public SiteController(Site site) {
        this.site = site;
    }

    public Site getSite() {
        return site;
    }

    /**
     * Charge la liste des produits depuis le fichier "data/Produits.txt".
     * <p>
     * Chaque ligne valide du fichier doit respecter le format :
     * <code>ref;nom;prix;quantiteEnStock</code>.
     * Les lignes mal formatées ou contenant des erreurs numériques sont ignorées
     * et signalées dans les logs (niveau WARNING).
     * Si le fichier n'existe pas, une erreur est loguée et la méthode se termine
     * sans modifier la liste des produits en mémoire.
     */
    public void chargerProduitsDepuisFichier() {
        List<Produit> produits = new ArrayList<>();
        File fichier = new File(Config.getProduitsFile());

        LoggerUtil.log.info("=== Début du chargement des produits depuis le fichier " + fichier.getName() + " ===");

        //vérification de l’existence du fichier
        if (!fichier.exists()) {
            LoggerUtil.log.error("Fichier introuvable : " + fichier.getAbsolutePath());
            return;
        }

        int ligneCount = 0;
        int produitsAjoutes = 0;

        //lecture du fichier ligne par ligne
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            //parcours du fichier jusqu'à que la ligne soit nulle (donc fin fichier)
            while ((ligne = br.readLine()) != null) {
                ligneCount++;

                // on ignore les lignes vides
                if (ligne.isBlank()) {
                    continue;
                }

                // traiter les lignes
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

                    } catch (NumberFormatException e) {
                        LoggerUtil.log.warn("Erreur de format numérique à la ligne " + ligneCount + " : " + ligne);
                    }
                } else {
                    LoggerUtil.log.warn("Ligne mal formatée (" + ligneCount + ") : " + ligne);
                }
            }
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture du fichier : " + e.getMessage(), e);
        }
        site.setListeProduitEnStock(produits);
        LoggerUtil.log.info("Liste des produits mise à jour dans le site (" + produits.size() + " produits).");
    }

    /**
     * Sauvegarde la liste actuelle des produits en stock
     * k dans le fichier "data/Produits.txt".
     * Chaque produit est enregistré sur une nouvelle ligne, au format :
     * référence;nom;prix;quantitéEnStock.
     * Utilise la locale US pour le formatage des nombres décimaux (le prix)
     * afin d'assurer l'utilisation du point comme séparateur décimal.
     */

    public void sauvegarderProduitsDansFichier() {
        File fichier = new File(Config.getProduitsFile());

        LoggerUtil.log.info("=== Début de la savegarde des produits dans le fichier le fichier " + fichier.getName() + " ===");

        if (!fichier.exists()) {
            LoggerUtil.log.error("Fichier introuvable : " + fichier.getAbsolutePath());
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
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

    /**
     * Génère et retourne une chaîne de caractères formatée représentant l'état
     * actuel de tous les produits en stock.
     * Le rapport inclut la date du jour et présente les données (Référence, Nom,
     * Prix et Quantité) dans un tableau structuré avec des séparateurs.
     *
     * @return String contenant le rapport de stock formaté, ou
     * "Aucun produit en stock." si la liste est vide ou nulle.
     */
    public String afficherStockProduits() {
        List<Produit> produits = site.getListeProduitEnStock();

        if (produits == null || produits.isEmpty()) {
            LoggerUtil.log.warn("Aucun produit en stock");
            return "Aucun produit en stock";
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

        //on utilise directement le ToString du produit
        for (Produit p : produits) {
            sb.append(p.toString());
        }

        sb.append(separateur);
        LoggerUtil.log.info(produits.size() + " produits affichés.");
        return sb.toString();
    }

    /**
     * Charge tous les bons de commande depuis le fichier "data/Commandes.txt".
     * Le processus lit le fichier ligne par ligne. Chaque ligne est traitée comme
     * une partie d'une commande (ou une nouvelle commande). Les données sont ensuite
     * stockées dans la liste des commandes en mémoire du site.
     * Les lignes mal formatées, les produits introuvables ou les commandes en double
     * sont signalés dans les logs et ignorés.
     */
    public void chargerBonsDeCommandeDepuisFichier() {
        List<Commande> listeCommandes = new ArrayList<>();
        File fichier = new File(Config.getCommandesFile());

        LoggerUtil.log.info("=== Début du chargement des bons de commande depuis le fichier " + fichier.getName() + " ===");

        if (!fichier.exists()) {
            LoggerUtil.log.error("Fichier introuvable : " + fichier.getName());
            return;
        }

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

                if (traiterLigneCommande(ligne, ligneCount, listeCommandes)) {
                    commandesAjoutees++;
                }
            }

            LoggerUtil.log.info("Lecture terminée : " + commandesAjoutees + " commandes créées sur " + ligneCount + " lignes.");
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture du fichier : " + e.getMessage(), e);
        }

        site.setListeCommande(listeCommandes);
    }

    /**
     * Traite une seule ligne lue du fichier de commandes.
     * Cette méthode analyse la ligne pour extraire le numéro de commande, le client,
     * le produit et la quantité.
     * Si la commande existe déjà, la nouvelle ligne est ajoutée à cette commande.
     * Sinon, une nouvelle commande est créée et ajoutée à la liste.
     *
     *
     * @param ligne La chaîne de caractères représentant une ligne du fichier.
     * @param ligneCount Le numéro de la ligne traitée dans le fichier.
     * @param listeCommandes La liste temporaire des commandes en cours de création.
     * @return Vrai si une nouvelle commande a été créée, faux sinon (ligne ajoutée ou ignorée).
     */

    private boolean traiterLigneCommande(String ligne, int ligneCount, List<Commande> listeCommandes) {
        String[] elements = ligne.split(";", 6);
        if (elements.length != 6) {
            LoggerUtil.log.warn("Ligne mal formatée (" + ligneCount + ") : " + ligne);
            return false;
        }

        try {
            int numCommande = Integer.parseInt(elements[0].trim());
            String dateCreation = elements[1].trim();
            String nomClient = elements[2].trim();

            String[] refEtQuantite = elements[3].trim().split("=");
            String refProduit = refEtQuantite[0].trim();
            int quantite = Integer.parseInt(refEtQuantite[1].trim());
            //on cherche le produit par sa ref
            Produit produit = site.trouverProduitParId(refProduit);
            if (produit == null) {
                LoggerUtil.log.warn("Ligne " + ligneCount + " : produit " + refProduit + " introuvable.");
                return false;
            }

            LigneCommande ligneCommande = new LigneCommande(produit, quantite);
            boolean estLivree = Boolean.parseBoolean(elements[4]);
            String commentaire = elements[5];

            Commande commandeExistante = null;
            // on cherche si la commande existe dejà
            for (Commande c : listeCommandes) {
                if (c.getNumCommande() == numCommande) {
                    commandeExistante = c;
                    break;
                }
            }

            //si la commande existe déjà dans la liste chargée du fichier, on ajoute la ligne de commande
            if (commandeExistante != null) {
                commandeExistante.getLignesCommandes().add(ligneCommande);
                return false;
            }

            //sinon, on crée la commande
            List<LigneCommande> lignes = new ArrayList<>();
            lignes.add(ligneCommande);

            try {
                Commande nouvelleCommande = CommandeFactory.createCommande(
                        numCommande, dateCreation, nomClient, lignes, estLivree, commentaire
                );
                listeCommandes.add(nouvelleCommande);
                return true;
            } catch (IllegalArgumentException e) {
                LoggerUtil.log.warn("Impossible de créer la commande " + numCommande + " : " + e.getMessage());
                return false;
            }

        } catch (NumberFormatException e) {
            LoggerUtil.log.warn("Erreur de format numérique à la ligne " + ligneCount + " : " + ligne);
            return false;
        }
    }

    /**
     * Sauvegarde toutes les commandes actuellement en mémoire (dans le site)
     * dans le fichier "data/Commandes.txt".
     * Une commande comportant plusieurs produits sera écrite sur plusieurs lignes
     * dans le fichier, chaque ligne représentant un produit commandé et sa quantité.
     */
    public void sauvegarderCommandesDansFichier() {
        File fichier = new File(Config.getCommandesFile());

        LoggerUtil.log.info("=== Début de la sauvegarde des commandes dans le fichier " + fichier.getName() + " ===");

        int commandesSauvegardees = 0;
        int lignesEcrites = 0;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
            List<Commande> commandes = getSite().getListeCommande();

            if (commandes == null || commandes.isEmpty()) {
            } else {
                LoggerUtil.log.debug("Aucune commande à traiter.");
            }

            for (Commande c : commandes) {
                commandesSauvegardees++;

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
                }
            }

            LoggerUtil.log.info("Sauvegarde terminée : " + lignesEcrites + " lignes écrites pour " + commandesSauvegardees + " commande(s).");

        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de la sauvegarde des commandes : " + e.getMessage(), e);
        }

        LoggerUtil.log.info("=== Fin de la sauvegarde des commandes ===");
    }

    /**
     * Génère une chaîne de caractères contenant le détail complet de toutes les commandes
     * actuellement enregistrées (livrées ou non).
     *
     * @return Une chaîne de caractères lisible listant toutes les commandes ou
     * "Aucune commande disponible." si la liste est vide.
     */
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

    /**
     * Recherche et affiche le détail d'une seule commande par son numéro.
     *
     * @param ref Le numéro de la commande à rechercher.
     * @return Une chaîne de caractères contenant les informations de la commande trouvée ou
     * "Commande introuvable." si elle n'existe pas.
     */
    public String afficherUneCommande(int ref) {

        Commande commandeRecherchee = site.trouverCommandeParId(ref);
        if (commandeRecherchee == null) {
            return "Commande introuvable.";
        }

        return commandeRecherchee.toString();
    }

    /**
     * Vérifie si une commande avec le numéro donné existe déjà dans la liste du site.
     *
     * @param ref Le numéro de la commande à vérifier.
     * @return Vrai si la commande existe, Faux sinon.
     */
    public boolean existeCommande(int ref) {
        List<Commande> commandes = site.getListeCommande();
        if (commandes == null || commandes.isEmpty()) {
            return false;
        }
        for (Commande c : commandes) {
            if (ref == c.getNumCommande()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tente de livrer toutes les commandes qui n'ont pas encore été livrées.
     * Pour chaque commande non livrée :
     * Vérifie que tous les produits sont disponibles en quantité suffisante dans le stock.
     * Si oui : le stock est décrémenté et la commande est marquée comme livrée.
     * Si non : la commande est marquée comme non livrée et les produits manquants sont listés.
     *
     * @return Un résumé des commandes traitées, listant celles qui ont été livrées
     * et celles qui ont échoué avec les raisons.
     */
    public String livrerCommandes() {
        LoggerUtil.log.info("=== Début du processus de livraison des commandes ===");

        StringBuilder sb = new StringBuilder();
        List<Commande> listeCommandes = site.getListeCommande();

        if (listeCommandes == null || listeCommandes.isEmpty()) {
            LoggerUtil.log.warn("Aucune commande à livrer.");
            return "Aucune commande à livrer.";
        }

        int commandesLivrees = 0;
        int commandesEchouees = 0;

        for (Commande c : listeCommandes) {
            if (c.getEstLivree()) {
                continue;
            }

            LoggerUtil.log.info("Traitement de la commande n°" + c.getNumCommande());
            boolean peutLivrer = true;
            StringBuilder erreursCommande = new StringBuilder();

            for (LigneCommande l : c.getLignesCommandes()) {
                Produit p = site.trouverProduitParId(l.getProduitCommande().getRef());

                if (p == null) {
                    peutLivrer = false;
                    erreursCommande.append("- Le produit ")
                            .append(l.getProduitCommande().getNom())
                            .append(" n'existe pas dans le stock !\n");
                    LoggerUtil.log.warn("Commande " + c.getNumCommande() + " : produit " + l.getProduitCommande().getRef() + " introuvable dans le stock.");
                } else if (l.getQuantiteCommande() > p.getQteStock()) {
                    peutLivrer = false;
                    int nbProduitManquant = l.getQuantiteCommande() - p.getQteStock();
                    erreursCommande.append("MANQUE ").append(nbProduitManquant).append(" ").append(p.getNom()).append("\n");
                    c.setCommentaireSiLivraisonImpossible("Manque" + nbProduitManquant + " " + p.getNom());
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
                c.setCommentaireSiLivraisonImpossible("");
                commandesLivrees++;
                LoggerUtil.log.info("Commande n°" + c.getNumCommande() + " livrée avec succès.");
                sb.append("Commande :" + c.getNumCommande() + " livrée avec succès !\n\n");
            } else {
                c.setEstLivree(false);
                commandesEchouees++;
                LoggerUtil.log.warn("Commande n°" + c.getNumCommande() + " non livrée.");
                sb.append(site.trouverCommandeParId(c.getNumCommande()));
                sb.append("Commande NON LIVREE : article(s) manquant(s).\n");
                sb.append(erreursCommande.toString());
                sb.append("=".repeat(112)).append("\n");
                sb.append("\n \n");
            }
        }

        LoggerUtil.log.info("Livraison terminée : " + commandesLivrees + " commande(s) livrée(s), " + commandesEchouees + " en échec.");
        LoggerUtil.log.info("=== Fin du processus de livraison ===");

        return sb.toString();
    }


    /**
     * Vérifie si une commande spécifique peut être modifiée par l'utilisateur.
     * <p>
     * Une commande ne peut être modifiée que si elle n'a PAS encore été livrée.
     *
     * @param numCommande Le numéro de la commande à vérifier.
     * @return Vrai si la commande existe et n'est pas livrée, Faux sinon.
     */

    public boolean commandeEstModifiable(int numCommande) {
        LoggerUtil.log.debug("Vérification si la commande n°" + numCommande + " est modifiable.");

        Commande commande = site.trouverCommandeParId(numCommande);
        if (commande == null) {
            return false;
        }
        if (commande.getEstLivree()) {
            return false;
        }
        return true;
    }

    /**
     * Calcule et affiche le montant total des ventes générées par les commandes qui ont été
     * marquées comme LIVRÉES.
     * <p>
     * Cette méthode ignore les commandes qui n'ont pas encore été livrées.
     *
     * @return Un rapport détaillé des ventes livrées, incluant le total général.
     */
    public String afficherTotalVentesLivrees() {

        List<Commande> commandes = site.getListeCommande();
        if (commandes == null || commandes.isEmpty()) {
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


    /**
     * Génère un fichier de rapport des ventes livrées (au format texte)
     * et l'enregistre dans "data/CommandesLivrees.txt".
     * <p>
     * La méthode utilise le contenu de {@link #afficherTotalVentesLivrees()} pour créer le fichier.
     *
     * @return Le chemin d'accès (Path) vers le fichier de rapport créé.
     */
    public Path genererFichierRapportVentesLivrees() {
        LoggerUtil.log.info("=== Génération du fichier des ventes livrées ===");

        String rapport = afficherTotalVentesLivrees();
        Path cheminFichier = Paths.get(Config.getCommandesLivreesFile());

        try {
            Files.writeString(cheminFichier, rapport, StandardCharsets.UTF_8);
            LoggerUtil.log.info("Fichier rapport écrit : " + cheminFichier.toAbsolutePath());
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de l’écriture du fichier de rapport : " + e.getMessage(), e);
        }

        return cheminFichier;
    }
    /**
     * Lance l'envoi du rapport des ventes livrées par email.
     * Cette opération est effectuée dans un nouveau fil d'exécution (thread)
     * pour ne pas bloquer le programme principal pendant l'envoi.
     * return Ne retourne rien (méthode de type void).
     */
    public void envoyerMail() {
        Path cheminFichier = genererFichierRapportVentesLivrees();
        Thread t = new Thread(new TaskEnvoyerMail(cheminFichier));
        t.start();
    }

    /**
     * Effectue une sauvegarde sécurisée des fichiers de produits et de commandes.
     * <p>
     * 1. Les fichiers "Produits.txt" et "Commandes.txt" sont d'abord **chiffrés**
     * (sécurisés) en utilisant la méthode AES.
     * 2. Les versions chiffrées sont ensuite envoyées sur un serveur FTP.
     * <p>
     * Les envois FTP se font dans des fils d'exécution séparés.
     *
     * @throws Exception Peut lever une exception si le chiffrement ou le démarrage du thread échoue.
     * return Ne retourne rien (méthode de type void).
     */
    public void backupFtpAES() throws Exception {
        File fichierProduits = new File(getProduitsFile());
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


