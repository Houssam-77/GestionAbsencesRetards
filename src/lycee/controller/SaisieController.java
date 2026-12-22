package lycee.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lycee.exception.MetierException;
import lycee.model.Absence;
import lycee.model.Eleve;
import lycee.model.Retard;
import lycee.model.Seance;
import lycee.service.AbsenceService;
import lycee.service.ClasseService;
import lycee.service.EleveService;
import lycee.service.RetardService;
import lycee.service.SeanceService;
import lycee.view.SaisiePanel;

public class SaisieController {

    private final SaisiePanel vue;
    private final ClasseService classeService;
    private final SeanceService seanceService;
    private final EleveService eleveService;
    private final AbsenceService absenceService;
    private final RetardService retardService;

    // Map : id de l'élève -> son absence / son retard pour la séance affichée
    private Map<Integer, Absence> absencesParEleve = new HashMap<>();
    private Map<Integer, Retard> retardsParEleve = new HashMap<>();

    public SaisieController(SaisiePanel vue, ClasseService classeService, SeanceService seanceService,
                            EleveService eleveService, AbsenceService absenceService,
                            RetardService retardService) {
        this.vue = vue;
        this.classeService = classeService;
        this.seanceService = seanceService;
        this.eleveService = eleveService;
        this.absenceService = absenceService;
        this.retardService = retardService;

        this.vue.ajouterEcouteurClasse(e -> chargerSeances());
        this.vue.ajouterEcouteurSeance(e -> chargerEleves());
        this.vue.ajouterEcouteurAbsent(e -> marquerAbsent());
        this.vue.ajouterEcouteurRetard(e -> marquerRetard());
        this.vue.ajouterEcouteurJustifier(e -> justifier());
        this.vue.ajouterEcouteurAnnuler(e -> annuler());
        this.vue.ajouterEcouteurAffichage(this::charger);

        charger();
    }

    // ----- Chargement en cascade : classes -> séances -> élèves -----

    private void charger() {
        try {
            vue.afficherClasses(classeService.listerToutes());
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        chargerSeances();
    }

    private void chargerSeances() {
        try {
            int idClasse = vue.getIdClasseChoisie();
            List<Seance> seances = (idClasse == -1)
                    ? new ArrayList<>()
                    : seanceService.listerParClasse(idClasse);
            vue.afficherSeances(seances);
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        chargerEleves();
    }

    private void chargerEleves() {
        absencesParEleve = new HashMap<>();
        retardsParEleve = new HashMap<>();
        Map<Integer, String> statuts = new HashMap<>();

        try {
            int idClasse = vue.getIdClasseChoisie();
            int idSeance = vue.getIdSeanceChoisie();

            if (idClasse == -1 || idSeance == -1) {
                vue.afficherEleves(new ArrayList<Eleve>(), statuts);
                return;
            }

            for (Absence a : absenceService.listerParSeance(idSeance)) {
                absencesParEleve.put(a.getEleve().getId(), a);
            }
            for (Retard r : retardService.listerParSeance(idSeance)) {
                retardsParEleve.put(r.getEleve().getId(), r);
            }

            List<Eleve> eleves = eleveService.listerParClasse(idClasse);
            for (Eleve e : eleves) {
                statuts.put(e.getId(), texteStatut(absencesParEleve.get(e.getId()),
                        retardsParEleve.get(e.getId())));
            }
            vue.afficherEleves(eleves, statuts);

        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private String texteStatut(Absence absence, Retard retard) {
        if (absence != null) {
            return absence.estJustifie() ? "Absent (justifié)" : "Absent (non justifié)";
        }
        if (retard != null) {
            return "En retard " + retard.getDureeMinutes() + " min ("
                    + (retard.estJustifie() ? "justifié" : "non justifié") + ")";
        }
        return "Présent";
    }

    // Vérifie qu'une séance ET un élève sont choisis ; affiche un message sinon
    private boolean selectionValide() {
        if (vue.getIdSeanceChoisie() == -1) {
            vue.afficherErreur("Choisissez d'abord une classe et une séance.");
            return false;
        }
        if (vue.getIdEleveSelectionne() == -1) {
            vue.afficherErreur("Sélectionnez d'abord un élève dans le tableau.");
            return false;
        }
        return true;
    }

    private void apresSucces() {
        vue.viderChampsSaisie();
        chargerEleves();
    }

    // ----- Actions -----

    private void marquerAbsent() {
        if (!selectionValide()) {
            return;
        }
        try {
            absenceService.enregistrer(vue.getIdEleveSelectionne(), vue.getIdSeanceChoisie());
            apresSucces();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void marquerRetard() {
        if (!selectionValide()) {
            return;
        }
        int duree;
        try {
            duree = Integer.parseInt(vue.getDuree().trim());
        } catch (NumberFormatException e) {
            vue.afficherErreur("La durée doit être un nombre entier de minutes (exemple : 15).");
            return;
        }
        try {
            retardService.enregistrer(vue.getIdEleveSelectionne(), vue.getIdSeanceChoisie(), duree);
            apresSucces();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void justifier() {
        if (!selectionValide()) {
            return;
        }
        int idEleve = vue.getIdEleveSelectionne();
        Absence absence = absencesParEleve.get(idEleve);
        Retard retard = retardsParEleve.get(idEleve);

        try {
            if (absence != null) {
                absenceService.justifier(absence.getId(), vue.getMotif());
            } else if (retard != null) {
                retardService.justifier(retard.getId(), vue.getMotif());
            } else {
                vue.afficherErreur("Cet élève n'a ni absence ni retard à justifier pour cette séance.");
                return;
            }
            apresSucces();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void annuler() {
        if (!selectionValide()) {
            return;
        }
        int idEleve = vue.getIdEleveSelectionne();
        Absence absence = absencesParEleve.get(idEleve);
        Retard retard = retardsParEleve.get(idEleve);

        if (absence == null && retard == null) {
            vue.afficherErreur("Cet élève n'a ni absence ni retard à annuler pour cette séance.");
            return;
        }
        if (!vue.confirmer("Annuler la saisie pour « " + vue.getNomEleveSelectionne() + " » ?")) {
            return;
        }
        try {
            if (absence != null) {
                absenceService.supprimer(absence.getId());
            } else {
                retardService.supprimer(retard.getId());
            }
            apresSucces();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}