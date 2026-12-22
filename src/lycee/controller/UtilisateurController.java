package lycee.controller;

import lycee.exception.MetierException;
import lycee.service.UtilisateurService;
import lycee.view.UtilisateurPanel;

public class UtilisateurController {

    private final UtilisateurPanel vue;
    private final UtilisateurService service;

    public UtilisateurController(UtilisateurPanel vue, UtilisateurService service) {
        this.vue = vue;
        this.service = service;

        this.vue.ajouterEcouteurAjouter(e -> ajouter());
        this.vue.ajouterEcouteurSupprimer(e -> supprimer());
        this.vue.ajouterEcouteurAffichage(this::actualiser);

        actualiser();
    }

    private void actualiser() {
        try {
            vue.afficherUtilisateurs(service.listerTous());
            vue.viderFormulaire();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void ajouter() {
        try {
            service.ajouter(vue.getRole(), vue.getNom(), vue.getPrenom(),
                    vue.getLogin(), vue.getMotDePasse(), vue.getSpecialite());
            actualiser();
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private void supprimer() {
        int id = vue.getIdSelectionne();
        if (id == -1) {
            vue.afficherErreur("Sélectionnez d'abord un utilisateur dans le tableau.");
            return;
        }
        if (!vue.confirmer("Supprimer l'utilisateur « " + vue.getNomSelectionne() + " » ?")) {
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