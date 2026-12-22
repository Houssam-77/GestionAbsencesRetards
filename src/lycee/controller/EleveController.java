package lycee.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import lycee.exception.MetierException;
import lycee.service.ClasseService;
import lycee.service.EleveService;
import lycee.view.ElevePanel;

public class EleveController {

    private static final String MESSAGE_DATE =
            "Date invalide. Format attendu : AAAA-MM-JJ (exemple : 2008-05-21).";

    private final ElevePanel vue;
    private final EleveService eleveService;
    private final ClasseService classeService;

    public EleveController(ElevePanel vue, EleveService eleveService, ClasseService classeService) {
        this.vue = vue;
        this.eleveService = eleveService;
        this.classeService = classeService;

        this.vue.ajouterEcouteurAjouter(e -> ajouter());
        this.vue.ajouterEcouteurModifier(e -> modifier());
        this.vue.ajouterEcouteurSupprimer(e -> supprimer());
        this.vue.ajouterEcouteurAffichage(this::charger);   // recharge quand l'onglet s'affiche

        charger();
    }

    // Recharge la liste déroulante des classes ET le tableau des élèves
    private void charger() {
        try {
            vue.afficherClasses(classeService.listerToutes());
            vue.afficherEleves(eleveService.listerTous());
            vue.viderFormulaire();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void actualiser() throws MetierException {
        vue.afficherEleves(eleveService.listerTous());
        vue.viderFormulaire();
    }

    // Texte vide -> null : c'est le service qui répond "La date de naissance est obligatoire."
    private LocalDate lireDate() {
        String texte = vue.getDateNaissance().trim();
        if (texte.isEmpty()) {
            return null;
        }
        return LocalDate.parse(texte);      // peut lancer DateTimeParseException
    }

    private void ajouter() {
        try {
            eleveService.ajouter(vue.getNom(), vue.getPrenom(), vue.getCodeMassar(),
                    lireDate(), vue.getIdClasseChoisie());
            actualiser();
        } catch (DateTimeParseException e) {
            vue.afficherErreur(MESSAGE_DATE);
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void modifier() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord un élève dans le tableau.");
            return;
        }
        try {
            eleveService.modifier(id, vue.getNom(), vue.getPrenom(), vue.getCodeMassar(),
                    lireDate(), vue.getIdClasseChoisie());
            actualiser();
        } catch (DateTimeParseException e) {
            vue.afficherErreur(MESSAGE_DATE);
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void supprimer() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord un élève dans le tableau.");
            return;
        }
        if (!vue.confirmer("Supprimer l'élève « " + vue.getNomCompletSelectionne()
                + " » et toutes ses absences et retards ?")) {
            return;
        }
        try {
            eleveService.supprimer(id);
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}