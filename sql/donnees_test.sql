USE gestion_absences;

INSERT INTO classe (id, nom, niveau) VALUES
(1, '2BAC SM A', '2ème Bac'),
(2, '1BAC SE B', '1ère Bac'),
(3, 'TC S1',     'Tronc Commun');

INSERT INTO utilisateur (id, nom, prenom, login, mot_de_passe, role, specialite) VALUES
(1, 'Alaoui', 'Karim',   'admin',        SHA2('admin123', 256), 'ADMINISTRATEUR', NULL),
(2, 'Idrissi','Salma',   'surveillant',  SHA2('surv123', 256),  'SURVEILLANT',    NULL),
(3, 'Benani', 'Youssef', 'ens.math',     SHA2('ens123', 256),   'ENSEIGNANT',     'Mathématiques'),
(4, 'Tazi',   'Nadia',   'ens.physique', SHA2('ens123', 256),   'ENSEIGNANT',     'Physique');

INSERT INTO eleve (id, nom, prenom, code_massar, date_naissance, id_classe) VALUES
(1, 'Amrani',   'Ali',     'R130000001', '2008-03-12', 1),
(2, 'Bouzid',   'Sara',    'R130000002', '2008-07-25', 1),
(3, 'Chraibi',  'Omar',    'R130000003', '2008-11-02', 1),
(4, 'El Fassi', 'Imane',   'R130000004', '2009-01-18', 2),
(5, 'Hajji',    'Mehdi',   'R130000005', '2009-05-30', 2),
(6, 'Lahlou',   'Yasmine', 'R130000006', '2009-09-09', 2),
(7, 'Naciri',   'Reda',    'R130000007', '2010-02-14', 3),
(8, 'Ouazzani', 'Hiba',    'R130000008', '2010-06-21', 3);

INSERT INTO seance (id, date_seance, heure_debut, heure_fin, matiere, id_classe, id_enseignant) VALUES
(1, '2026-12-01', '08:00', '10:00', 'Mathématiques', 1, 3),
(2, '2026-12-01', '10:00', '12:00', 'Physique',      1, 4),
(3, '2026-12-02', '08:00', '10:00', 'Mathématiques', 2, 3),
(4, '2026-12-02', '10:00', '12:00', 'Physique',      2, 4),
(5, '2026-12-03', '14:00', '16:00', 'Mathématiques', 3, 3);

INSERT INTO absence (id, id_eleve, id_seance, date_enregistrement, statut, motif) VALUES
(1, 1, 1, '2026-12-01', 'NON_JUSTIFIEE', NULL),
(2, 2, 1, '2026-12-01', 'JUSTIFIEE',     'Rendez-vous médical'),
(3, 4, 3, '2026-12-02', 'NON_JUSTIFIEE', NULL),
(4, 7, 5, '2026-12-03', 'JUSTIFIEE',     'Maladie');

INSERT INTO retard (id, id_eleve, id_seance, duree_minutes, date_enregistrement, statut, motif) VALUES
(1, 3, 1, 15, '2026-12-01', 'NON_JUSTIFIEE', NULL),
(2, 5, 3, 10, '2026-12-02', 'JUSTIFIEE',     'Transport'),
(3, 6, 4,  5, '2026-12-02', 'NON_JUSTIFIEE', NULL);