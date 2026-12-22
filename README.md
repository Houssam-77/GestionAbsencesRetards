Gestion des absences et des retards dans un lycée

Application de bureau Java (Swing, MVC, DAO, JDBC, MySQL).

Auteur : BENSABEH Houssam

Installation et lancement

Prérequis : JDK, XAMPP (Apache et MySQL démarrés), VS Code avec « Extension Pack for Java ».

Dans phpMyAdmin, onglet Importer, importer le script sql/BENSABEH_Houssam_gestion_absences.sql. Il crée la base gestion_absences et charge les données de test.
Dans src/lycee/database/ConnexionBD.java, renseigner le mot de passe MySQL dans MOT_DE_PASSE (vide par défaut avec XAMPP).
Les bibliothèques sont dans lib/ et déjà déclarées dans .vscode/settings.json.
Lancer la classe src/lycee/Main.java.

Comptes de test

Login	Mot de passe	Rôle
admin	admin123	Administrateur
surveillant	surv123	Surveillant
ens.math	ens123	Enseignant
ens.physique	ens123	Enseignant
Rapport de projet
1. Introduction

Ce projet est une application de bureau Java qui permet à un lycée d’enregistrer, de justifier et de consulter les absences et les retards de ses élèves, selon le rôle de chaque utilisateur.

L’application a été réalisée dans le cadre d’un projet universitaire de programmation orientée objet. Elle met en pratique l’encapsulation, l’héritage, le polymorphisme sans instanceof, l’abstraction avec une interface, les collections List, Set et Map, les exceptions métier, le modèle MVC, ainsi que l’accès à une base relationnelle par JDBC avec le patron DAO.

Élément	Choix
Langage	Java
Interface graphique	Swing, thème FlatLaf 3.5.4
Architecture	MVC en couches : Vue, Contrôleur, Service, DAO
Base de données	MySQL / MariaDB (XAMPP), jeu de caractères utf8mb4
Accès aux données	JDBC (mysql-connector-j 9.6.0) et patron DAO
Outils	VS Code, draw.io (diagramme UML), phpMyAdmin

Le rapport présente l’analyse des besoins, la conception, la base de données, l’implémentation, l’interface, les tests, puis la conformité au cahier des charges.

2. Analyse des besoins

L’application sert trois profils d’utilisateurs, chacun avec des droits différents, et applique onze règles de gestion avant d’écrire en base.

2.1 Acteurs et fonctionnalités
Acteur	Ce qu’il peut faire
Administrateur	Gérer les classes, les élèves, les séances et les comptes utilisateurs ; consulter l’historique complet et les statistiques
Surveillant	Saisir les absences et les retards, les justifier ou les annuler ; consulter l’historique complet et les statistiques
Enseignant	Consulter l’historique des absences et des retards de ses propres séances uniquement

Tous les utilisateurs doivent s’authentifier par un login et un mot de passe avant d’accéder à l’application.

2.2 Règles de gestion
Règle	Où elle est appliquée
Seul un utilisateur autorisé enregistre une absence ou un retard	Services, via le contrôle d’accès par rôle
L’élève doit appartenir à la classe de la séance	AbsenceService, RetardService
Une seule absence par élève et par séance (idem pour les retards)	Services et contrainte UNIQUE en base
Un élève ne peut pas être à la fois absent et en retard pour une séance	Services
La durée d’un retard est strictement positive	Modèle, services et contrainte CHECK
Un motif est obligatoire pour justifier	Services
L’heure de fin d’une séance suit l’heure de début	SeanceService et contrainte CHECK
Le code Massar d’un élève est unique	EleveService et contrainte UNIQUE
Le nom d’une classe est unique ; une classe qui contient des élèves ne se supprime pas	ClasseService
Le login est unique et le mot de passe fait au moins 6 caractères	UtilisateurService
Un enseignant ne voit que les séances dont il est responsable	HistoriqueService
3. Conception

Le modèle s’appuie sur deux hiérarchies d’héritage et sur une interface, Justifiable, partagée par les absences et les retards.

Diagramme de classes

3.1 Les classes du modèle
Classe	Rôle
Personne (abstraite)	Identité commune : id, nom, prénom, getNomComplet()
Utilisateur (abstraite)	Compte de connexion : login, mot de passe haché, méthodes de droits
Administrateur, Surveillant, Enseignant	Les trois rôles ; Enseignant ajoute une spécialité
Eleve	Hérite de Personne ; code Massar, date de naissance, classe
Classe	Regroupe des élèves et planifie des séances
Seance	Date, heures, matière, classe, enseignant
Absence, Retard	Implémentent Justifiable ; Retard ajoute une durée en minutes
Justifiable (interface)	justifier(motif), estJustifie(), getStatut()
StatutJustification (énumération)	JUSTIFIEE, NON_JUSTIFIEE
3.2 Associations
Classe regroupe ses Eleve par agrégation : supprimer une classe ne détruit pas la notion d’élève.
Classe planifie ses Seance par composition : une séance n’existe pas sans sa classe.
Un Enseignant enseigne plusieurs Seance.
Un Eleve et une Seance sont reliés par de nombreuses Absence et de nombreux Retard.
3.3 Les quatre piliers de la POO
Encapsulation : tous les attributs sont private ; Classe retourne des copies de ses listes.
Héritage : Personne, puis Utilisateur, puis les trois rôles ; Personne, puis Eleve.
Polymorphisme sans instanceof : Utilisateur déclare getRole(), peutGererUtilisateurs(), peutEnregistrerAbsences(), peutConsulterToutHistorique() et getSpecialite(). Chaque rôle répond à sa façon, et le reste du programme pose la question sans connaître le type exact.
Abstraction : Personne et Utilisateur sont abstraites, et Justifiable est une interface.
3.4 Deux points à signaler

La base stocke le rôle sous forme de texte. Un switch sur ce texte, dans UtilisateurDAOImpl et dans UtilisateurService, fabrique alors la bonne sous-classe : c’est une fabrique, après laquelle tout passe par le polymorphisme. Dans SeanceService, une conversion (Enseignant) n’intervient qu’après avoir vérifié que getRole() vaut ENSEIGNANT.

4. Base de données

La base gestion_absences contient six tables InnoDB en utf8mb4, dont les contraintes garantissent en base les règles les plus importantes.

Table	Colonnes principales	Contraintes
classe	id, nom, niveau	nom UNIQUE
utilisateur	id, nom, prénom, login, mot de passe, rôle, spécialité	login UNIQUE ; rôle dans ADMINISTRATEUR, SURVEILLANT, ENSEIGNANT
eleve	id, nom, prénom, code Massar, date de naissance, classe	code Massar UNIQUE ; clé étrangère vers classe en RESTRICT
seance	id, date, heure de début, heure de fin, matière, classe, enseignant	CHECK heure de fin supérieure à l’heure de début ; classe en CASCADE ; enseignant en RESTRICT
absence	id, élève, séance, date d’enregistrement, statut, motif	UNIQUE sur (élève, séance) ; élève et séance en CASCADE
retard	comme absence, plus la durée en minutes	UNIQUE sur (élève, séance) ; CHECK durée supérieure à 0

Les clés étrangères suivent une logique simple. Une classe qui contient des élèves, ou un enseignant qui a des séances, ne peut pas être supprimé (RESTRICT). Supprimer une séance ou un élève supprime aussi ses absences et ses retards (CASCADE).

Les mots de passe sont stockés hachés en SHA-256, jamais en clair. Le script BENSABEH_Houssam_gestion_absences.sql recrée la base et charge un jeu de test : 3 classes, 4 utilisateurs, 8 élèves, 5 séances, 4 absences et 3 retards.

5. Architecture et implémentation

Le code est organisé en cinq couches : une demande de l’utilisateur traverse la vue, le contrôleur, le service et le DAO avant d’atteindre MySQL, et chaque couche ne connaît que celle du dessous.

 Vue            Contrôleur         Service            DAO              MySQL
 Swing, FlatLaf  écoute la vue     règles métier      requêtes SQL     6 tables
 sans logique    appelle service   droits par rôle    via JDBC         contraintes
 ┌─────────┐ →  ┌─────────┐   →   ┌─────────┐   →    ┌─────────┐  →   ┌─────────┐
 └─────────┘    └─────────┘       └─────────┘        └─────────┘      └─────────┘
      ↑                                                    │
      └──────── les exceptions métier remontent jusqu'à l'écran ─────┘

La couche service concentre les règles métier ; les exceptions remontent du DAO jusqu’à l’écran, qui les affiche.

5.1 Packages
Package	Contenu
model	Classes métier, interface Justifiable, énumération
exception	Huit exceptions métier
database	ConnexionBD : connexion JDBC
dao, dao.impl	Six interfaces DAO et leurs implémentations JDBC
service	Règles métier et contrôle d’accès
controller	Un contrôleur par écran
view	Fenêtres et panneaux Swing, classe Style
util	Hachage du mot de passe, Session
5.2 Accès aux données : JDBC et DAO

Chaque table a une interface DAO et une implémentation JDBC. Les requêtes utilisent PreparedStatement avec des paramètres, ce qui évite les injections SQL, et des blocs try-with-resources qui ferment toujours la connexion. Les clés générées sont récupérées avec RETURN_GENERATED_KEYS. Les erreurs MySQL courantes (doublon, clé étrangère, CHECK) sont traduites en messages lisibles.

5.3 Services et exceptions métier

Les services contiennent toutes les règles de gestion et ne contiennent aucun SQL. Toutes les erreurs héritent de MetierException, ce qui permet à chaque écran de n’avoir qu’un seul catch.

Exception	Cas d’usage
AuthentificationException	Login inconnu ou mot de passe faux (même message pour les deux)
AccesRefuseException	Action non autorisée pour le rôle
DonneesInvalidesException	Champ vide, valeur incohérente, objet introuvable
DoublonException	Login, code Massar, nom de classe, absence ou retard déjà présent
DureeRetardInvalideException	Durée de retard inférieure ou égale à 0
ConflitAbsenceRetardException	Élève déjà absent ou déjà en retard pour la séance
DatabaseException	Erreur technique de base de données
5.4 Collections et leur justification
Collection	Utilisation	Pourquoi ce choix
List	Élèves et séances d’une classe, résultats des DAO, lignes des tableaux	Ordre conservé, doublons possibles, parcours simple
Set	ClasseService : noms de classes déjà utilisés (HashSet)	Aucun doublon par nature et contains rapide
Map	Caches des DAO (un seul objet Classe ou Eleve par requête), statistiques par classe (TreeMap, triée par nom), absence et retard d’un élève dans l’écran de saisie	Accès direct par clé et regroupement par catégorie
5.5 Sécurité

Le mot de passe est haché en SHA-256 avant d’être comparé ou stocké, et un login inconnu donne le même message qu’un mauvais mot de passe. La classe Session mémorise l’utilisateur connecté, et ControleAcces vérifie ses droits dans chaque service, de sorte qu’un contournement de l’interface serait refusé quand même.

6. Interface graphique

L’interface Swing suit le modèle MVC : chaque écran est une vue sans logique métier, pilotée par un contrôleur qui appelle les services. Le thème FlatLaf et la classe Style donnent à toute l’application la même apparence (bleu, coins arrondis, tableaux à lignes alternées, onglets soulignés).

Après la connexion, la fenêtre principale n’affiche que les onglets autorisés pour le rôle. MainController interroge l’utilisateur (peutGererUtilisateurs(), peutEnregistrerAbsences(), peutConsulterToutHistorique()) sans jamais tester son type.

Onglet	Administrateur	Surveillant	Enseignant
Accueil	oui	oui	oui
Classes, Élèves, Séances, Utilisateurs	oui	non	non
Saisie	non	oui	non
Historique	oui, complet	oui, complet	oui, ses séances
Statistiques	oui	oui	non
6.1 Les écrans
Connexion : login et mot de passe, message d’erreur clair en cas d’échec.
Classes, Élèves, Séances, Utilisateurs : tableau et formulaire pour ajouter, modifier ou supprimer ; les listes déroulantes proposent les classes et les enseignants.
Saisie : on choisit une classe puis une séance ; le tableau liste les élèves avec leur statut (présent, absent, en retard) et permet de marquer, justifier ou annuler.
Historique : absences et retards filtrés par type et par nom d’élève, tableau triable.
Statistiques : totaux, pourcentage d’absences justifiées, durée moyenne des retards, répartition par classe et top 5 des élèves les plus absents.

Écran de connexion

Onglet Saisie

Onglet Historique

Onglet Statistiques

7. Tests et résultats

Chaque couche a été testée avant de construire la suivante : modèle, puis DAO, puis services dans la console, puis écrans. Les cas de refus ont été testés autant que les cas qui réussissent, et chaque résultat a été comparé à une sortie attendue écrite à l’avance.

7.1 Scénarios testés
Scénario	Résultat obtenu
Action sans connexion	Refus : « Veuillez vous connecter pour continuer. »
Enseignant qui tente de saisir une absence	Refus : accès refusé pour ce rôle
Absence enregistrée deux fois pour le même élève et la même séance	Refus : doublon
Retard sur une séance où l’élève est déjà absent (et inversement)	Refus : conflit absence et retard
Élève d’une autre classe que celle de la séance	Refus : l’élève n’appartient pas à la classe
Retard de durée 0 ou négative	Refus : durée strictement positive
Justification sans motif	Refus : motif obligatoire
Séance dont l’heure de fin précède l’heure de début	Refus : heure de fin postérieure exigée
Login ou code Massar déjà utilisé	Refus : doublon
Mot de passe de moins de 6 caractères	Refus : longueur minimale
Suppression d’une classe qui contient des élèves	Refus : classe non vide
Suppression de son propre compte	Refus : accès refusé
Connexion avec chaque rôle	Seuls les onglets autorisés apparaissent
Historique d’un enseignant	Uniquement les lignes de ses séances ; la somme des deux enseignants égale le total
7.2 Concordance entre l’application et le SQL

Les mêmes indicateurs, calculés en Java par StatistiqueService et en SQL par des requêtes indépendantes, donnent les mêmes résultats sur les données de test.

Indicateur	Valeur
Absences	4
Retards	3
Absences justifiées	50 %
Durée moyenne des retards	10 minutes
Absences par classe	1BAC SE B : 1, 2BAC SM A : 2, TC S1 : 1

Requête SQL dans phpMyAdmin

8. Conformité au cahier des charges

Toutes les exigences du cahier des charges sont couvertes, et chacune se retrouve à un endroit précis du code.

Exigence	Réalisation
Encapsulation	Attributs private, getters, copies des listes dans Classe
Héritage	Personne, Utilisateur, Administrateur, Surveillant, Enseignant ; Personne, Eleve
Polymorphisme sans instanceof	getRole(), peutGererUtilisateurs(), peutEnregistrerAbsences(), peutConsulterToutHistorique(), getSpecialite(), utilisés par ControleAcces, HistoriqueService, StatistiqueService et MainController
Abstraction et interface	Personne et Utilisateur abstraites ; interface Justifiable ; six interfaces DAO
List, Set, Map justifiés	Voir la section 5.4
Exceptions métier	Hiérarchie de huit classes sous MetierException
Swing et MVC	Packages view, controller, service, model
Base relationnelle, JDBC, DAO	MySQL, PreparedStatement, six DAO avec interface et implémentation
Livrables
Livrable	Fichier
Code source compilable	Dossier src du projet
Diagramme de classes UML	BENSABEH_Houssam_diagramme_classes (export draw.io)
Script SQL	BENSABEH_Houssam_gestion_absences.sql
Application Desktop fonctionnelle	Classe lycee.Main
Rapport	Ce README
Démonstration orale de 10 minutes	Préparée séparément
9. Difficultés, améliorations et conclusion
9.1 Difficultés rencontrées
Configuration de l’environnement : le projet sans outil de build exige que les jars (mysql-connector-j, flatlaf) soient déclarés dans VS Code ; un cache obsolète du serveur de langage Java a parfois affiché de fausses erreurs, résolues en le vidant.
Connexion MySQL : l’utilisateur root de XAMPP possédait un mot de passe, ce qui a produit l’erreur Access denied jusqu’à sa saisie dans ConnexionBD.
Polymorphisme sans instanceof : fabriquer la bonne sous-classe depuis un rôle stocké en texte a demandé une fabrique, et l’affichage des onglets par rôle a dû passer par des méthodes de droits.
Événements Swing en cascade : remplir une liste déroulante par programme déclenche ses écouteurs ; un drapeau dans la vue de saisie ignore ces événements.
9.2 Améliorations possibles
Ajouter un sel au hachage des mots de passe, ou utiliser un algorithme conçu pour cela comme bcrypt.
Permettre la modification d’un compte et le changement de mot de passe.
Ajouter des tests unitaires JUnit sur les services.
Filtrer l’historique par période et exporter les résultats en PDF ou en Excel.
Placer les paramètres de connexion dans un fichier de configuration plutôt que dans le code.
9.3 Conclusion

L’application répond au cahier des charges : trois profils aux droits distincts, des règles de gestion appliquées par les services et par la base, une interface Swing en MVC et un code qui respecte les principes de la programmation orientée objet, dont un polymorphisme sans instanceof. Le travail couche par couche, avec un test après chaque étape, a permis d’isoler et de corriger les erreurs dès leur apparition.
