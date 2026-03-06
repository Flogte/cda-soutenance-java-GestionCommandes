# StockPilot - Projet Soutenance 1

Application Java de gestion de stock et de commandes, développée dans le cadre de la formation **CDA (Concepteur Développeur d'Applications)** au GRETA Bretagne Sud.

## Fonctionnalités

- **Gestion du stock** : affichage et modification des quantités de produits
- **Gestion des commandes** : chargement, création, modification et livraison de bons de commande
- **Livraison automatique** : vérification du stock disponible avant livraison, décrémentation automatique
- **Rapport de ventes** : génération d'un fichier de synthèse des commandes livrées
- **Sauvegarde chiffrée (AES)** : chiffrement des fichiers de données avant envoi
- **Backup FTP** : envoi des fichiers chiffrés vers un serveur FTP dans des threads dédiés
- **Envoi d'e-mail** : transmission du rapport de ventes par e-mail via l'API Brevo (thread asynchrone)
- **Interface graphique** : IHM Java natif (Swing/AWT)

## Stack technique

| Composant | Technologie |
|---|---|
| Langage | Java 24 |
| Build | Maven |
| IHM | Java Swing natif |
| Chiffrement | AES (javax.crypto) |
| FTP | Apache Commons Net 3.12 |
| E-mail | API Brevo (brevo-java 1.1.0) |
| Logs | Apache Log4j2 2.25.2 |
| Config | dotenv-java 3.0.0 |

## Architecture

```
src/main/java/fr/cda/
├── Main.java                        # Point d'entrée
├── controllers/
│   └── SiteController.java          # Logique métier principale
├── models/
│   ├── Site.java
│   ├── Produit.java
│   ├── Commande.java
│   └── LigneCommande.java
├── factory/
│   └── CommandeFactory.java
├── tasks/
│   ├── TaskEnvoyerMail.java         # Thread envoi e-mail
│   └── TaskBackupFTPenAES.java      # Thread backup FTP
├── util/
│   ├── Config.java                  # Accès centralisé aux variables d'environnement
│   ├── ChiffrementAES.java
│   ├── BackupFTP.java
│   └── LoggerUtil.java
└── ihm/
    ├── GUISite.java
    ├── GUIModifierStock.java
    ├── GUIModifierCommande.java
    └── ...
```

## Prérequis

- Java 24+
- Maven 3.8+
- Un compte [Brevo](https://www.brevo.com/) avec une clé API transactionnelle
- Un serveur FTP accessible

## Installation

### 1. Cloner le projet

```bash
git clone https://github.com/<votre-username>/ProjetSoutenance1FGerinte.git
cd ProjetSoutenance1FGerinte
```

### 2. Configurer les variables d'environnement

Copier le fichier exemple et renseigner vos valeurs :

```bash
cp .env.example .env
```

Éditer `.env` avec vos propres identifiants (voir la section [Configuration](#configuration)).

### 3. Préparer les fichiers de données

Créer le dossier `data/` avec les fichiers de données (voir le format ci-dessous) :

```bash
mkdir data
```

### 4. Compiler et lancer

```bash
mvn compile
mvn exec:java -Dexec.mainClass="fr.cda.Main"
```

## Configuration

Toutes les variables sensibles sont chargées depuis un fichier `.env` à la racine du projet (via `dotenv-java`). **Ce fichier ne doit jamais être commité.**

Copier `.env.example` en `.env` et renseigner les valeurs :

```dotenv
# Chemins des fichiers de données
PRODUITS_FILE=data/Produits.txt
COMMANDES_FILE=data/Commandes.txt
COMMANDESLIVREES_FILE=data/CommandesLivrees.txt
PRODUITS_AESFILE=data/Produits.aes
COMMANDESAS_AESFILE=data/Commandes.aes

# Clé de chiffrement AES
AES_PASSWORD=votre_mot_de_passe_fort

# FTP
FTP_HOST=votre.serveur.ftp.com
FTP_PORT=21
FTP_USER=votre_utilisateur
FTP_PASS=votre_mot_de_passe
FTP_REMOTE_DIR=/chemin/distant

# Brevo (API e-mail)
MAIL_API_SECRET_KEY=xkeysib-...
MAIL_SENDER=expediteur@example.com
MAIL_RECEIVER=destinataire@example.com
MAIL_SUBJECT=État des bons de commande livrés
```

## Format des fichiers de données

### `data/Produits.txt`

```
REF001;Nom du produit;12.50;100
REF002;Autre produit;8.99;50
```
Format : `référence;nom;prix;quantité_en_stock`

### `data/Commandes.txt`

```
1;2025-01-15;NomClient;REF001=3;false;
1;2025-01-15;NomClient;REF002=1;false;
2;2025-01-16;AutreClient;REF001=2;false;
```
Format : `num_commande;date;client;ref=quantite;estLivree;commentaire`

## Sécurité

- Les credentials (FTP, API, AES) sont isolés dans `.env`, exclu du dépôt via `.gitignore`
- Les fichiers de données sont chiffrés (AES) avant envoi sur le FTP
- Les opérations réseau (FTP, e-mail) s'exécutent dans des threads séparés pour ne pas bloquer l'IHM

## Auteur

**Florian Gerinte** — Formation CDA, GRETA Bretagne Sud, 2025
