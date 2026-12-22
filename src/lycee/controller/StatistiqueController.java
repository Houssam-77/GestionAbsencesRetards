package lycee.controller;

import lycee.exception.MetierException;
import lycee.service.StatistiqueService;
import lycee.view.StatistiquePanel;

public class StatistiqueController {

    private final StatistiquePanel vue;
    private final StatistiqueService service;

    public StatistiqueController(StatistiquePanel vue, StatistiqueService service) {
        this.vue = vue;
        this.service = service;

        this.vue.ajouterEcouteurActualiser(e -> actualiser());
        this.vue.ajouterEcouteurAffichage(this::actualiser);

        actualiser();
    }

    private void actualiser() {
        try {
            vue.afficherResume(service.totalAbsences(), service.totalRetards(),
                    service.pourcentageAbsencesJustifiees(), service.dureeMoyenneRetards());
            vue.afficherParClasse(service.absencesParClasse(), service.retardsParClasse());
            vue.afficherTopEleves(service.elevesLesPlusAbsents(5));
        } catch (MetierException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}