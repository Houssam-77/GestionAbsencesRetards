package lycee.controller;

import lycee.dao.AbsenceDAO;
import lycee.dao.ClasseDAO;
import lycee.dao.EleveDAO;
import lycee.dao.RetardDAO;
import lycee.dao.SeanceDAO;
import lycee.dao.UtilisateurDAO;
import lycee.dao.impl.AbsenceDAOImpl;
import lycee.dao.impl.ClasseDAOImpl;
import lycee.dao.impl.EleveDAOImpl;
import lycee.dao.impl.RetardDAOImpl;
import lycee.dao.impl.SeanceDAOImpl;
import lycee.dao.impl.UtilisateurDAOImpl;
import lycee.model.Utilisateur;
import lycee.service.AbsenceService;
import lycee.service.AuthService;
import lycee.service.ClasseService;
import lycee.service.EleveService;
import lycee.service.HistoriqueService;
import lycee.service.RetardService;
import lycee.service.SeanceService;
import lycee.service.StatistiqueService;
import lycee.util.Session;
import lycee.view.ClassePanel;
import lycee.view.ElevePanel;
import lycee.view.HistoriquePanel;
import lycee.view.LoginView;
import lycee.view.MainView;
import lycee.view.SaisiePanel;
import lycee.view.SeancePanel;
import lycee.view.StatistiquePanel;
import lycee.service.UtilisateurService;
import lycee.view.UtilisateurPanel;


public class MainController {

    private final MainView vue;
    private final AuthService authService;

    public MainController(MainView vue, AuthService authService) {
        this.vue = vue;
        this.authService = authService;

        this.vue.ajouterEcouteurDeconnexion(e -> deconnecter());
        construireOnglets();
    }

    // Un onglet n'est créé que si le rôle de l'utilisateur en a le droit.
    // On interroge l'utilisateur (polymorphisme) : jamais de instanceof.
    private void construireOnglets() {
        Utilisateur u = Session.getUtilisateurConnecte();

        // DAO et services partagés par tous les écrans
        ClasseDAO classeDao = new ClasseDAOImpl();
        EleveDAO eleveDao = new EleveDAOImpl();
        SeanceDAO seanceDao = new SeanceDAOImpl();
        UtilisateurDAO utilisateurDao = new UtilisateurDAOImpl();
        AbsenceDAO absenceDao = new AbsenceDAOImpl();
        RetardDAO retardDao = new RetardDAOImpl();

        ClasseService classeService = new ClasseService(classeDao, eleveDao);
        EleveService eleveService = new EleveService(eleveDao, classeDao);
        SeanceService seanceService = new SeanceService(seanceDao, classeDao, utilisateurDao);
        AbsenceService absenceService = new AbsenceService(absenceDao, retardDao, eleveDao, seanceDao);
        RetardService retardService = new RetardService(absenceDao, retardDao, eleveDao, seanceDao);
        HistoriqueService historiqueService = new HistoriqueService(absenceDao, retardDao);
        StatistiqueService statistiqueService = new StatistiqueService(absenceDao, retardDao, classeDao);

        if (u.peutGererUtilisateurs()) {
            ClassePanel panneauClasses = new ClassePanel();
            new ClasseController(panneauClasses, classeService);
            vue.ajouterOnglet("Classes", panneauClasses);

            ElevePanel panneauEleves = new ElevePanel();
            new EleveController(panneauEleves, eleveService, classeService);
            vue.ajouterOnglet("Élèves", panneauEleves);

            SeancePanel panneauSeances = new SeancePanel();
            new SeanceController(panneauSeances, seanceService, classeService);
            vue.ajouterOnglet("Séances", panneauSeances);
            
            UtilisateurPanel panneauUtilisateurs = new UtilisateurPanel();
            new UtilisateurController(panneauUtilisateurs, new UtilisateurService(utilisateurDao));
            vue.ajouterOnglet("Utilisateurs", panneauUtilisateurs);
       
       }

        if (u.peutEnregistrerAbsences()) {
            SaisiePanel panneauSaisie = new SaisiePanel();
            new SaisieController(panneauSaisie, classeService, seanceService, eleveService,
                    absenceService, retardService);
            vue.ajouterOnglet("Saisie", panneauSaisie);
        }

        // Historique : pour tous les rôles (le service filtre selon le rôle)
        HistoriquePanel panneauHistorique = new HistoriquePanel();
        new HistoriqueController(panneauHistorique, historiqueService);
        vue.ajouterOnglet("Historique", panneauHistorique);

        if (u.peutConsulterToutHistorique()) {
            StatistiquePanel panneauStats = new StatistiquePanel();
            new StatistiqueController(panneauStats, statistiqueService);
            vue.ajouterOnglet("Statistiques", panneauStats);
        }
        
    }

    private void deconnecter() {
        authService.deconnecter();
        vue.dispose();

        LoginView login = new LoginView();
        new LoginController(login, new AuthService(new UtilisateurDAOImpl())).demarrer();
    }
}