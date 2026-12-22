package lycee.controller;

import java.util.ArrayList;
import java.util.List;

import lycee.exception.MetierException;
import lycee.model.Absence;
import lycee.model.Retard;
import lycee.model.Utilisateur;
import lycee.service.HistoriqueService;
import lycee.util.Session;
import lycee.view.HistoriquePanel;

public class HistoriqueController {

    private final HistoriquePanel vue;
    private final HistoriqueService service;

    public HistoriqueController(HistoriquePanel vue, HistoriqueService service) {
        this.vue = vue;
        this.service = service;

        this.vue.ajouterEcouteurFiltrer(e -> charger());
        this.vue.ajouterEcouteurReinitialiser(e -> charger());
        this.vue.ajouterEcouteurAffichage(this::charger);

        charger();
    }

    private void charger() {
        try {
            List<Object[]> lignes = construireLignes();
            vue.afficherLignes(lignes);

            // Polymorphisme : le rôle décide de ce que l'utilisateur voit
            Utilisateur u = Session.getUtilisateurConnecte();
            String portee = u.peutConsulterToutHistorique()
                    ? "Historique complet"
                    : "Historique limité à vos propres séances";
            vue.afficherPortee(portee + " : " + lignes.size() + " ligne(s)");

        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    private List<Object[]> construireLignes() throws MetierException {
        String type = vue.getTypeChoisi();
        String filtre = vue.getFiltreEleve().trim().toLowerCase();
        List<Object[]> lignes = new ArrayList<>();

        if (!type.equals("Retards")) {
            for (Absence a : service.absences()) {
                if (correspond(a.getEleve().getNomComplet(), filtre)) {
                    lignes.add(new Object[] {
                            "Absence", a.getSeance().getDate(), a.getEleve().getNomComplet(),
                            a.getSeance().getClasse().getNom(), a.getSeance().getMatiere(),
                            a.getSeance().getEnseignant().getNomComplet(), "",
                            a.estJustifie() ? "Oui" : "Non", texte(a.getMotif())});
                }
            }
        }

        if (!type.equals("Absences")) {
            for (Retard r : service.retards()) {
                if (correspond(r.getEleve().getNomComplet(), filtre)) {
                    lignes.add(new Object[] {
                            "Retard", r.getSeance().getDate(), r.getEleve().getNomComplet(),
                            r.getSeance().getClasse().getNom(), r.getSeance().getMatiere(),
                            r.getSeance().getEnseignant().getNomComplet(),
                            r.getDureeMinutes() + " min",
                            r.estJustifie() ? "Oui" : "Non", texte(r.getMotif())});
                }
            }
        }
        return lignes;
    }

    private boolean correspond(String nomComplet, String filtre) {
        return filtre.isEmpty() || nomComplet.toLowerCase().contains(filtre);
    }

    private String texte(String valeur) {
        return (valeur == null) ? "" : valeur;
    }
}