package fr.cda.factory;

import fr.cda.models.Commande;
import fr.cda.models.LigneCommande;
import fr.cda.util.Utils;

import java.util.List;

/**
 * Fabrique des objets Commande après validation de leurs données.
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
