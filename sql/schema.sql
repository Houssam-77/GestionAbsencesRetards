-- Base de données : gestion des absences et des retards
DROP DATABASE IF EXISTS gestion_absences;
CREATE DATABASE gestion_absences CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE gestion_absences;

CREATE TABLE classe (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nom    VARCHAR(50) NOT NULL UNIQUE,
    niveau VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE utilisateur (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nom          VARCHAR(50)  NOT NULL,
    prenom       VARCHAR(50)  NOT NULL,
    login        VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe VARCHAR(64)  NOT NULL,
    role         ENUM('ADMINISTRATEUR','SURVEILLANT','ENSEIGNANT') NOT NULL,
    specialite   VARCHAR(50)  NULL
) ENGINE=InnoDB;

CREATE TABLE eleve (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(50) NOT NULL,
    prenom         VARCHAR(50) NOT NULL,
    code_massar    VARCHAR(20) NOT NULL UNIQUE,
    date_naissance DATE        NOT NULL,
    id_classe      INT         NOT NULL,
    CONSTRAINT fk_eleve_classe FOREIGN KEY (id_classe)
        REFERENCES classe(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE seance (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    date_seance   DATE        NOT NULL,
    heure_debut   TIME        NOT NULL,
    heure_fin     TIME        NOT NULL,
    matiere       VARCHAR(50) NOT NULL,
    id_classe     INT         NOT NULL,
    id_enseignant INT         NOT NULL,
    CONSTRAINT fk_seance_classe FOREIGN KEY (id_classe)
        REFERENCES classe(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_seance_enseignant FOREIGN KEY (id_enseignant)
        REFERENCES utilisateur(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_heures CHECK (heure_fin > heure_debut)
) ENGINE=InnoDB;

CREATE TABLE absence (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    id_eleve            INT  NOT NULL,
    id_seance           INT  NOT NULL,
    date_enregistrement DATE NOT NULL,
    statut              ENUM('JUSTIFIEE','NON_JUSTIFIEE') NOT NULL DEFAULT 'NON_JUSTIFIEE',
    motif               VARCHAR(255) NULL,
    CONSTRAINT fk_absence_eleve FOREIGN KEY (id_eleve)
        REFERENCES eleve(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_absence_seance FOREIGN KEY (id_seance)
        REFERENCES seance(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_absence UNIQUE (id_eleve, id_seance)
) ENGINE=InnoDB;

CREATE TABLE retard (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    id_eleve            INT  NOT NULL,
    id_seance           INT  NOT NULL,
    duree_minutes       INT  NOT NULL,
    date_enregistrement DATE NOT NULL,
    statut              ENUM('JUSTIFIEE','NON_JUSTIFIEE') NOT NULL DEFAULT 'NON_JUSTIFIEE',
    motif               VARCHAR(255) NULL,
    CONSTRAINT fk_retard_eleve FOREIGN KEY (id_eleve)
        REFERENCES eleve(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_retard_seance FOREIGN KEY (id_seance)
        REFERENCES seance(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT uq_retard UNIQUE (id_eleve, id_seance),
    CONSTRAINT chk_duree CHECK (duree_minutes > 0)
) ENGINE=InnoDB;