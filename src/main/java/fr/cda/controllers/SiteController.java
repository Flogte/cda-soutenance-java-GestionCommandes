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
import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.models.Produit;
import fr.cda.models.Site;
import fr.cda.util.LoggerUtil;


import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;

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
        // Fichier contenant les produits
        File fichier = new File("data/Produits.txt");

        if (!fichier.exists()) {
            LoggerUtil.log.warn("Fichier" + fichier.toString() + "introuvable");
            return;
        }

        // Lecture du fichier ligne par ligne
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = br.readLine()) != null) {
                // Ignorer les lignes vides
                if (ligne.isBlank()) continue;

                // Séparer les éléments via ;
                String[] elements = ligne.split(";");
                // Si la ligne contient 4 éléments on les récupère
                if (elements.length == 4) {
                    String ref = elements[0].trim();
                    String nom = elements[1].trim();
                    double prix = Double.parseDouble(elements[2].trim());
                    int qteStock = Integer.parseInt(elements[3].trim());

                    // Instanciation d'un nouveau produit
                    Produit p = new Produit(ref, nom, prix, qteStock);
                    produits.add(p);

                    LoggerUtil.log.info(ref + ";" + nom + ";" + prix + ";" + qteStock);
                } else {
                    LoggerUtil.log.info("Ligne mal formatée : " + ligne);
                }
            }

        } catch (IOException e) {
            LoggerUtil.log.info("Erreur de lecture fichier : " + e.getMessage());
        }
        site.setListeProduitEnStock(produits);
    }

    public void sauvegarderProduitsDansFichier() {
        File fichier = new File("data/Produits.txt");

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
        if (produits == null || produits.isEmpty()) {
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
        return sb.toString();
    }


    public void chargerBonsDeCommandeDepuisFichier() {
        List<Commande> listeCommandes = new ArrayList<>();
        File fichier = new File("data/Commandes.txt");

        if (!fichier.exists()) {
            LoggerUtil.log.warn("Fichier introuvable");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;

            while ((ligne = br.readLine()) != null) {
                if (ligne.isBlank()) continue;

                String[] elements = ligne.split(";", 6);
                if (elements.length == 6) {
                    int numCommande = Integer.parseInt(elements[0].trim());
                    String dateCreation = elements[1].trim();
                    String nomClient = elements[2].trim();

                    // ref=quantite
                    String[] refEtQuantiteProduit = elements[3].trim().split("=");
                    String refProduitCommande = refEtQuantiteProduit[0].trim();
                    int quantiteProduitCommande = Integer.parseInt(refEtQuantiteProduit[1].trim());
                    // On retrouve le produit correspondant dans le stock
                    Produit produitCommande = site.trouverProduitParId(refProduitCommande);

                    if (produitCommande == null) {
                        LoggerUtil.log.warn("Produit " + refProduitCommande + " introuvable dans le stock.");
                        continue; // on ignore cette ligne
                    }

                    LigneCommande ligneCommande = new LigneCommande(produitCommande, quantiteProduitCommande);
                    boolean estLivree = Boolean.parseBoolean(elements[4]);
                    String commentaireSiLivraisonImpossible = elements[5];

                    // Chercher si la commande existe déjà
                    Commande commandeExistante = null;
                    for (Commande c : listeCommandes) {
                        if (c.getNumCommande() == numCommande) {
                            commandeExistante = c;
                            break;
                        }
                    }

                    if (commandeExistante == null) {
                        // Créer une nouvelle commande
                        List<LigneCommande> listeLignesCommandes = new ArrayList<>();
                        listeLignesCommandes.add(ligneCommande);

                        Commande nouvelleCommande = new Commande(numCommande, dateCreation, nomClient, listeLignesCommandes, false, "");
                        listeCommandes.add(nouvelleCommande);
                    } else {
                        // Ajouter la ligne à la commande existante
                        commandeExistante.getLignesCommandes().add(ligneCommande);
                    }

                    LoggerUtil.log.info("Commande " + numCommande + " : " + refProduitCommande + "=" + quantiteProduitCommande);
                } else {
                    LoggerUtil.log.info("Ligne mal formatée : " + ligne);
                }
            }

        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture fichier : " + e.getMessage());
        }

        site.setListeCommande(listeCommandes);
    }

    public void sauvegarderCommandesDansFichier() {
        File fichier = new File("data/Commandes.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
            for (Commande c : getSite().getListeCommande()) {

                for (LigneCommande l : c.getLignesCommandes()) {
                    String ref = l.getProduitCommande().getRef();
                    int quantite = l.getQuantiteCommande();

                    String ligneTexte = String.format(
                            "%d;%s;%s;%s=%d;%b;%s",
                            c.getNumCommande(),
                            c.getDateCreation(),
                            c.getNomClient(),
                            ref, quantite,
                            c.getEstLivree(), c.getCommentaireSiLivraisonImpossible());

                    bw.write(ligneTexte);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur lors de la sauvegarde des commandes : " + e.getMessage());
        }
    }


    public void backupFichierTxtCommandesLivrees() {

        File fichier = new File("data/CommandesLivrees.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fichier))) {
            for (Commande c : site.getListeCommande()) {
                if (c.getEstLivree()) {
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
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public String afficherToutesLesCommandes() {
        List<Commande> commandes = site.getListeCommande();

        if (commandes == null || commandes.isEmpty()) {
            return "Aucune commande disponible.";
        }

        StringBuilder sb = new StringBuilder();
        for (Commande c : commandes) {
            sb.append(c.toString()); // 💡 ici on réutilise directement la mise en page existante
            sb.append("\n \n \n");
        }

        return sb.toString();
    }

    public String afficherUneCommande(int ref) {
        Commande commandeRecherchee = site.trouverCommandeParId(ref);
        return commandeRecherchee.toString();
    }

    public boolean existeCommande(int ref) {
        List<Commande> commandes = site.getListeCommande();
        for (Commande c : commandes) {
            if (ref == c.getNumCommande()) {
                return true;
            }
        }
        return false;
    }

    public String livrerCommandes() {
        StringBuilder sb = new StringBuilder();
        List<Commande> commandes = site.getListeCommande();
        List<Produit> produits = site.getListeProduitEnStock();

        for (Commande c : commandes) {
            boolean peutLivrer = true;
            StringBuilder erreursCommande = new StringBuilder();

            for (LigneCommande l : c.getLignesCommandes()) {
                Produit p = site.trouverProduitParId(l.getProduitCommande().getRef());

                if (!produits.contains(l.getProduitCommande())) {
                    peutLivrer = false;
                    erreursCommande.append("- Le produit ")
                            .append(l.getProduitCommande().getNom())
                            .append(" n'existe pas dans le stock !\n");
                }

                if (p != null && l.getQuantiteCommande() > p.getQteStock()) {
                    peutLivrer = false;
                    int nbProduitManquant = l.getQuantiteCommande() - p.getQteStock();
                    erreursCommande.append("Manque ")
                            .append(nbProduitManquant).append(" ")
                            .append(p.getNom()).append("\n");
                }
            }

            if (peutLivrer) {
                for (LigneCommande l : c.getLignesCommandes()) {
                    Produit p = site.trouverProduitParId(l.getProduitCommande().getRef());
                    p.setQteStock(p.getQteStock() - l.getQuantiteCommande());
                }
                c.setEstLivree(true);
                sb.append(site.trouverCommandeParId(c.getNumCommande()));
                sb.append("Livrée avec succès !\n\n");
            } else {
                c.setEstLivree(false);
                sb.append(site.trouverCommandeParId(c.getNumCommande()));
                sb.append(erreursCommande.toString());
                sb.append("\n \n");
            }
        }

        return sb.toString();
    }

    public boolean commandeEstModifiable(int numCommande) {
        Commande commande = site.trouverCommandeParId(numCommande);
        if (commande.getEstLivree() == true) {
            return false;
        }
        return true;
    }


    public double calculTotalVentesLivrees() {
        List<Commande> listeCommandes = site.getListeCommande();
        double totalVentes = 0;
        for (Commande c : listeCommandes) {
            if (c.getEstLivree() == true) {
                for (LigneCommande l : c.getLignesCommandes()) {
                    double totalLigneCommande = l.getQuantiteCommande() * l.getProduitCommande().getPrix();
                    totalVentes += totalLigneCommande;
                }
            } else totalVentes += 0;
        }

        return totalVentes;
    }

    public String afficherTotalVentesLivrees() {
        String affichage = "Le total des ventes livrées est / " + calculTotalVentesLivrees() + " €;";
        return affichage;
    }


    public void envoyerMail() {
        try {
            // 🔑 Configuration API
            TransactionalEmailsApi apiInstance = new TransactionalEmailsApi(Configuration.getDefaultApiClient());
            ApiKeyAuth apiKey = (ApiKeyAuth) Configuration.getDefaultApiClient().getAuthentication("api-key");
            apiKey.setApiKey("REDACTED_API_KEY");  // Ta clé API Brevo

            // 📩 Préparer le fichier à joindre
            byte[] fileContent = Files.readAllBytes(Paths.get("data/CommandesLivrees.txt"));
            SendSmtpEmailAttachment attachment = new SendSmtpEmailAttachment();
            attachment.setName("CommandesLivrees.txt");
            attachment.setContent(fileContent);

            // 📨 Préparer l’e-mail
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setName("Mon Application");
            sender.setEmail("darksideofmine@hotmail.com");

            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail("florian.gerinte@gmail.com");
            recipient.setName("Destinataire Test");

            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
            sendSmtpEmail.setSender(sender);
            sendSmtpEmail.setTo(Arrays.asList(recipient));
            sendSmtpEmail.setSubject("🚀 Etat des commandes avec pièce jointe");
            sendSmtpEmail.setHtmlContent(
                    "<h1>Bonjour!</h1>" +
                            "<p>Veuillez trouver ci-joint le fichier des commandes livrées.</p>"
            );
            sendSmtpEmail.setAttachment(Arrays.asList(attachment));

            // 🚀 Envoi
            apiInstance.sendTransacEmail(sendSmtpEmail);
            System.out.println("✅ E-mail envoyé avec succès !");
        } catch (ApiException e) {
            System.err.println("❌ Erreur API : " + e.getResponseBody());
        } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
            e.printStackTrace();
        }
    }
}



