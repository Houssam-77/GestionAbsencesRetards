package lycee.controller;

import lycee.exception.MetierException;
import lycee.service.ClasseService;
import lycee.view.ClassePanel;

public class ClasseController {

    private final ClassePanel vue;
    private final ClasseService service;

    public ClasseController(ClassePanel vue, ClasseService service) {
        this.vue = vue;
        this.service = service;

        this.vue.ajouterEcouteurAjouter(e -> ajouter());
        this.vue.ajouterEcouteurModifier(e -> modifier());
        this.vue.ajouterEcouteurSupprimer(e -> supprimer());

        actualiser();     // affiche les classes au démarrage
    }

    private void actualiser() {
        try {
            vue.afficherClasses(service.listerToutes());
            vue.viderFormulaire();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void ajouter() {
        try {
            service.ajouter(vue.getNom(), vue.getNiveau());
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void modifier() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord une classe dans le tableau.");
            return;
        }
        try {
            service.modifier(id, vue.getNom(), vue.getNiveau());
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void supprimer() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord une classe dans le tableau.");
            return;
        }
        if (!vue.confirmer("Supprimer la classe « " + vue.getNomSelectionne() + " » ?")) {
            return;
        }
        try {
            service.supprimer(id);
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}