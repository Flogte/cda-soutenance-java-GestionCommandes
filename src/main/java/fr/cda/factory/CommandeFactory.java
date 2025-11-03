package fr.cda.factory;

import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.util.Utils;

import java.util.List;

/**
 * Classe utilitaire pour créer des objets Commande de manière sécurisée.
 * Elle s'assure que les données de base (date, nom du client) sont valides
 * avant de construire une nouvelle commande.
 */
public class CommandeFactory {

    public static Commande createCommande(
            int numCommande,
            String dateCreation,
            String nomClient,
            List<LigneCommande> lignesCommandes,
            boolean livre,
            String commentaireSiLivraisonImpossible
    ) {
        if (!Utils.estCorrectFormatDate(dateCreation)) {
            throw new IllegalArgumentException("Date invalide : " + dateCreation);
        }

        if (Utils.estVide(nomClient)) {
            throw new IllegalArgumentException("Le nom du client ne peut pas être vide.");
        }


        return new Commande(
                numCommande,
                dateCreation,
                nomClient,
                lignesCommandes,
                livre,
                commentaireSiLivraisonImpossible
        );
    }
}
