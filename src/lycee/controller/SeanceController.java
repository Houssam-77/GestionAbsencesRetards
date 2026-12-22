package lycee.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import lycee.exception.MetierException;
import lycee.service.ClasseService;
import lycee.service.SeanceService;
import lycee.view.SeancePanel;

public class SeanceController {

    private static final String MESSAGE_FORMAT =
            "Date ou heure invalide. Formats attendus : date AAAA-MM-JJ (exemple : 2026-12-15), "
            + "heure HH:MM (exemple : 08:30).";

    private final SeancePanel vue;
    private final SeanceService seanceService;
    private final ClasseService classeService;

    public SeanceController(SeancePanel vue, SeanceService seanceService, ClasseService classeService) {
        this.vue = vue;
        this.seanceService = seanceService;
        this.classeService = classeService;

        this.vue.ajouterEcouteurAjouter(e -> ajouter());
        this.vue.ajouterEcouteurModifier(e -> modifier());
        this.vue.ajouterEcouteurSupprimer(e -> supprimer());
        this.vue.ajouterEcouteurAffichage(this::charger);

        charger();
    }

    // Recharge les deux listes déroulantes ET le tableau
    private void charger() {
        try {
            vue.afficherClasses(classeService.listerToutes());
            vue.afficherEnseignants(seanceService.listerEnseignants());
            vue.afficherSeances(seanceService.listerToutes());
            vue.viderFormulaire();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void actualiser() throws MetierException {
        vue.afficherSeances(seanceService.listerToutes());
        vue.viderFormulaire();
    }

    // Texte vide -> null : le service répondra "... obligatoire"
    private LocalDate lireDate() {
        String texte = vue.getDate().trim();
        return texte.isEmpty() ? null : LocalDate.parse(texte);
    }

    private LocalTime lireHeure(String saisie) {
        String texte = saisie.trim();
        return texte.isEmpty() ? null : LocalTime.parse(texte);
    }

    private void ajouter() {
        try {
            seanceService.ajouter(lireDate(), lireHeure(vue.getHeureDebut()),
                    lireHeure(vue.getHeureFin()), vue.getMatiere(),
                    vue.getIdClasseChoisie(), vue.getIdEnseignantChoisi());
            actualiser();
        } catch (DateTimeParseException e) {
            vue.afficherErreur(MESSAGE_FORMAT);
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void modifier() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord une séance dans le tableau.");
            return;
        }
        try {
            seanceService.modifier(id, lireDate(), lireHeure(vue.getHeureDebut()),
                    lireHeure(vue.getHeureFin()), vue.getMatiere(),
                    vue.getIdClasseChoisie(), vue.getIdEnseignantChoisi());
            actualiser();
        } catch (DateTimeParseException e) {
            vue.afficherErreur(MESSAGE_FORMAT);
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void supprimer() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord une séance dans le tableau.");
            return;
        }
        if (!vue.confirmer("Supprimer cette séance ? Les absences et retards associés seront aussi supprimés.")) {
            return;
        }
        try {
            seanceService.supprimer(id);
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}