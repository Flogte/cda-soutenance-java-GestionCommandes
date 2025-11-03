package fr.cda.tasks;

import brevo.ApiException;
import brevo.Configuration;
import brevo.auth.ApiKeyAuth;
import brevoApi.TransactionalEmailsApi;
import brevoModel.SendSmtpEmail;
import brevoModel.SendSmtpEmailAttachment;
import brevoModel.SendSmtpEmailSender;
import brevoModel.SendSmtpEmailTo;
import fr.cda.util.Config;
import fr.cda.util.LoggerUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Classe Thread dédiée à l'envoi asynchrone d'un e-mail transactionnel via l'API Brevo.
 * Cette tâche prend un fichier en paramètre, le joint à l'e-mail (nommé "CommandesLivrees.txt"),
 * et l'envoie à un destinataire préconfiguré.
 * L'API Key de Brevo est récupérée depuis la classe Config.
 *

 */

public class TaskEnvoyerMail extends Thread{
    private Path cheminFichier;

    public TaskEnvoyerMail(Path cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public void run() {
        LoggerUtil.log.info("=== Début de l'envoi de l'e-mail avec pièce jointe ===");
        try {
            //Génération automatique du fichier des ventes
            Path pathFichier = cheminFichier;
            if (!Files.exists(pathFichier)) {
                LoggerUtil.log.error("Impossible de générer le fichier à envoyer.");
                return;
            }

            // config API
            TransactionalEmailsApi apiInstance = new TransactionalEmailsApi(Configuration.getDefaultApiClient());
            ApiKeyAuth apiKey = (ApiKeyAuth) Configuration.getDefaultApiClient().getAuthentication("api-key");
            apiKey.setApiKey(Config.getApiKey());

            LoggerUtil.log.debug("Clé API Brevo configurée.");

            // préparation de la pièce jointe
            byte[] fileContent = Files.readAllBytes(pathFichier);
            SendSmtpEmailAttachment attachment = new SendSmtpEmailAttachment();
            attachment.setName("CommandesLivrees.txt");
            attachment.setContent(fileContent);

            //préparation de l’e-mail
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setName("Mon Application");
            sender.setEmail("darksideofmine@hotmail.com");

            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail("florian.gerinte@gmail.com");
            recipient.setName("Destinataire Test");

            SendSmtpEmail sendSmtpEmail = new SendSmtpEmail();
            sendSmtpEmail.setSender(sender);
            sendSmtpEmail.setTo(Arrays.asList(recipient));
            sendSmtpEmail.setSubject("Rapport des ventes livrées");
            sendSmtpEmail.setHtmlContent(
                    "<h2>Bonjour,</h2>" +
                            "<p>Veuillez trouver ci-joint le rapport des ventes livrées.</p>" +
                            "<p>Cordialement,<br>L'équipe CDA</p>"
            );
            sendSmtpEmail.setAttachment(Arrays.asList(attachment));

            LoggerUtil.log.info("Envoi de l’e-mail à " + recipient.getEmail() + "...");
            apiInstance.sendTransacEmail(sendSmtpEmail);
            LoggerUtil.log.info("E-mail envoyé avec succès à " + recipient.getEmail());

        } catch (ApiException e) {
            LoggerUtil.log.error("Erreur API Brevo : " + e.getResponseBody(), e);
        } catch (IOException e) {
            LoggerUtil.log.error("Erreur de lecture du fichier joint : " + e.getMessage(), e);
        } catch (Exception e) {
            LoggerUtil.log.error("Erreur inattendue lors de l'envoi de l'e-mail : " + e.getMessage(), e);
        } finally {
            LoggerUtil.log.info("=== Fin du processus d'envoi de l'e-mail ===");
        }
    }
}


