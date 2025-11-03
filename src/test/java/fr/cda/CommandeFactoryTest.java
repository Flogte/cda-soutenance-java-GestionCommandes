package fr.cda;

import fr.cda.factory.CommandeFactory;
import fr.cda.models.Commande;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Classe de test pour CommandeFactory, vérifiant la création sécurisée des commandes.
 */
public class CommandeFactoryTest {
    @Test
    void testCreationCommande_Success() {
        String nomClientValide = "Martin Pierre";
        String dateValide = "15/12/2025";

        // ACT
        Commande commande = CommandeFactory.createCommande(
                1,
                dateValide,
                nomClientValide,
                null,
                false,
                "Test simple OK"
        );

        assertNotNull(commande, "La Factory doit retourner un objet Commande.");
        assertEquals(nomClientValide, commande.getNomClient(), "Le nom du client doit être correctement assigné.");
    }
}