package fr.cda.util;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Classe utilitaire simple fournissant un accès statique à l'objet de journalisation (Logger).
 * <p>
 * Elle utilise la librairie Log4j2 pour gérer les logs de l'application.
 * L'accès à l'instance de  se fait via la variable statique.
 * Cela permet à toutes les classes du projet d'utiliser la même instance de journalisation
 * sans avoir à la déclarer localement.
 */
public class LoggerUtil {

    public static final Logger log = LogManager.getLogger("LoggerUtil");


}
