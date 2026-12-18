package snowride.application;

import snowride.algorithmes.AnalyseCapacite;
import snowride.algorithmes.Dijkstra;
import snowride.algorithmes.Parcours;
import snowride.algorithmes.RechercheBoucle;
import snowride.algorithmes.ServicePlusProche;
import snowride.donnees.ChargeurDomaine;
import snowride.donnees.Configuration;
import snowride.donnees.FormatFichierException;
import snowride.modele.Borne;
import snowride.modele.CritereOptimisation;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.ParcoursGlisse;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Preference;
import snowride.modele.Remontee;
import snowride.modele.Service;
import snowride.modele.TypeRemontee;
import snowride.modele.TypeService;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contrôleur de l'application (MVC) : reçoit les choix de l'utilisateur,
 * appelle le modèle et les algorithmes, et demande à la vue d'afficher les résultats.
 * Les domaines sont chargés une seule fois : toutes les sessions d'un même domaine
 * partagent le même objet, donc un changement d'état est vu partout tout de suite.
 */
public class Controleur {

    /**
     * Dossier des fichiers de données.
     */
    public static final String DOSSIER_DONNEES = "donnees";

    /**
     * Fichier de configuration (mot de passe gestionnaire).
     */
    public static final String FICHIER_CONFIG = DOSSIER_DONNEES + "/config.txt";

    /**
     * Domaines chargés, rangés par chemin de fichier (dans l'ordre de chargement).
     */
    private final Map<String, DomaineSkiable> domaines;

    /**
     * Sessions ouvertes.
     */
    private final List<Session> sessions;

    /**
     * Configuration lue dans config.txt (null si le fichier est illisible).
     */
    private Configuration config;

    /**
     * Vue console.
     */
    private final VueConsole vue;

    /**
     * Session en cours (null quand on est dans le menu principal).
     */
    private Session sessionCourante;

    /**
     * false quand l'utilisateur a choisi de quitter.
     */
    private boolean actif;

    /**
     * Crée le contrôleur.
     *
     * @param vue la vue console
     */
    public Controleur(VueConsole vue) {
        this.vue = vue;
        this.domaines = new LinkedHashMap<>();
        this.sessions = new ArrayList<>();
        this.config = null;
        this.sessionCourante = null;
        this.actif = true;
    }

    /**
     * Charge la configuration et les domaines, puis fait tourner les menus jusqu'à « Quitter ».
     */
    public void demarrer() {
        vue.afficherMessage("=== SnowRide ===");
        chargerConfiguration();
        chargerDossier();
        while (actif) {
            if (sessionCourante == null) {
                vue.afficherMenuPrincipal();
            } else {
                vue.afficherMessage("");
                vue.afficherMessage("Session : " + sessionCourante.getDescription());
                vue.afficherMenu(sessionCourante.isModeGestionnaire());
            }
            int choix = vue.lireChoix();
            traiterChoix(choix);
        }
        vue.afficherMessage("Au revoir !");
    }

    /**
     * Traite un choix du menu affiché (menu principal, usager ou gestionnaire).
     *
     * @param choix le numéro choisi (-1 si la saisie n'était pas un nombre)
     */
    public void traiterChoix(int choix) {
        if (sessionCourante == null) {
            traiterMenuPrincipal(choix);
        } else if (sessionCourante.isModeGestionnaire()) {
            traiterMenuGestionnaire(choix);
        } else {
            traiterMenuUsager(choix);
        }
    }

    // ==================== chargement ====================

    /**
     * Charge config.txt. En cas d'erreur, le mode gestionnaire sera indisponible.
     */
    private void chargerConfiguration() {
        try {
            config = Configuration.charger(FICHIER_CONFIG);
        } catch (IOException e) {
            vue.afficherMessage("Configuration illisible (" + e.getMessage()
                    + ") : le mode gestionnaire est indisponible.");
        } catch (FormatFichierException e) {
            vue.afficherMessage("Configuration incorrecte (" + e.getMessage()
                    + ") : le mode gestionnaire est indisponible.");
        }
    }

    /**
     * Charge tous les fichiers donnees/domaine_*.txt, par ordre alphabétique.
     */
    private void chargerDossier() {
        File dossier = new File(DOSSIER_DONNEES);
        File[] fichiers = dossier.listFiles();
        if (fichiers == null) {
            vue.afficherMessage("Dossier " + DOSSIER_DONNEES + " introuvable : aucun domaine chargé.");
            return;
        }
        Arrays.sort(fichiers);
        for (File f : fichiers) {
            String nom = f.getName();
            if (f.isFile() && nom.startsWith("domaine_") && nom.endsWith(".txt")) {
                chargerFichier(DOSSIER_DONNEES + "/" + nom);
            }
        }
        if (domaines.isEmpty()) {
            vue.afficherMessage("Aucun domaine chargé : utilisez « Charger un autre fichier ».");
        }
    }

    /**
     * Charge un fichier de domaine. Un fichier en erreur est signalé et ignoré.
     *
     * @param chemin le chemin du fichier
     * @return true si le domaine a été chargé
     */
    private boolean chargerFichier(String chemin) {
        try {
            DomaineSkiable d = ChargeurDomaine.charger(chemin);
            domaines.put(chemin, d);
            vue.afficherMessage("Domaine chargé : " + d.getNom() + " (" + chemin + ")");
            return true;
        } catch (IOException e) {
            vue.afficherMessage("Fichier " + chemin + " ignoré : fichier illisible ou introuvable ("
                    + e.getMessage() + ").");
        } catch (FormatFichierException e) {
            vue.afficherMessage("Fichier " + chemin + " ignoré : " + e.getMessage());
        }
        return false;
    }

    /**
     * Réécrit le fichier du domaine de la session courante (persistance).
     */
    private void sauvegarder() {
        try {
            ChargeurDomaine.sauvegarder(sessionCourante.getDomaine(), sessionCourante.getCheminFichier());
            vue.afficherMessage("Fichier " + sessionCourante.getCheminFichier() + " sauvegardé.");
        } catch (IOException e) {
            vue.afficherMessage("Attention : sauvegarde impossible (" + e.getMessage() + ").");
        }
    }

    // ==================== menu principal ====================

    /**
     * Traite un choix du menu principal.
     *
     * @param choix le numéro choisi
     */
    private void traiterMenuPrincipal(int choix) {
        switch (choix) {
            case 1:
                ouvrirSessionUsager();
                break;
            case 2:
                ouvrirSessionGestionnaire();
                break;
            case 3:
                changerSession();
                break;
            case 4:
                chargerAutreFichier();
                break;
            case 0:
                actif = false;
                break;
            default:
                vue.afficherMessage("Choix invalide : tapez un des numéros du menu.");
                break;
        }
    }

    /**
     * Fait choisir un domaine parmi ceux chargés.
     *
     * @return le chemin du fichier du domaine choisi, ou null si aucun domaine ou annulation
     */
    private String choisirDomaine() {
        if (domaines.isEmpty()) {
            vue.afficherMessage("Aucun domaine chargé.");
            return null;
        }
        List<String> chemins = new ArrayList<>(domaines.keySet());
        vue.afficherMessage("Domaines disponibles :");
        for (int i = 0; i < chemins.size(); i++) {
            vue.afficherMessage("  " + (i + 1) + ". " + domaines.get(chemins.get(i)).getNom()
                    + " (" + chemins.get(i) + ")");
        }
        int n = vue.lireEntier("Numéro du domaine (0 = annuler) : ", 0, chemins.size());
        if (n == 0) {
            return null;
        }
        return chemins.get(n - 1);
    }

    /**
     * Ouvre une session usager : choix du domaine puis d'une borne.
     */
    private void ouvrirSessionUsager() {
        String chemin = choisirDomaine();
        if (chemin == null) {
            return;
        }
        DomaineSkiable d = domaines.get(chemin);
        Borne borne = null;
        List<Borne> bornes = d.getBornes();
        if (bornes.isEmpty()) {
            vue.afficherMessage("Ce domaine n'a pas de borne : il faudra saisir le départ à chaque recherche.");
        } else {
            vue.afficherMessage("Bornes :");
            for (int i = 0; i < bornes.size(); i++) {
                vue.afficherMessage("  " + (i + 1) + ". " + bornes.get(i).getId() + " - "
                        + bornes.get(i).getEmplacement().getNom()
                        + " (" + bornes.get(i).getEmplacement().getId() + ")");
            }
            int n = vue.lireEntier("Numéro de la borne : ", 1, bornes.size());
            borne = bornes.get(n - 1);
        }
        Session s = new Session(d, chemin, borne, config);
        sessions.add(s);
        sessionCourante = s;
        vue.afficherMessage("Session usager ouverte. Domaine actif : " + d.getNom());
    }

    /**
     * Ouvre une session gestionnaire : choix du domaine puis mot de passe.
     * Après une erreur, on peut réessayer autant de fois qu'on veut.
     */
    private void ouvrirSessionGestionnaire() {
        if (config == null) {
            vue.afficherMessage("Mode gestionnaire indisponible : config.txt n'a pas pu être lu.");
            return;
        }
        String chemin = choisirDomaine();
        if (chemin == null) {
            return;
        }
        DomaineSkiable d = domaines.get(chemin);
        Session s = new Session(d, chemin, null, config);
        boolean connecte = false;
        boolean continuer = true;
        while (!connecte && continuer) {
            String mdp = vue.lireTexte("Mot de passe : ");
            if (s.connecterGestionnaire(mdp)) {
                connecte = true;
            } else {
                vue.afficherMessage("Mot de passe incorrect : accès refusé.");
                continuer = vue.lireOuiNon("Nouvelle tentative ?");
            }
        }
        if (connecte) {
            sessions.add(s);
            sessionCourante = s;
            vue.afficherMessage("Session gestionnaire ouverte. Domaine actif : " + d.getNom());
        }
    }

    /**
     * Fait choisir une des sessions déjà ouvertes et la reprend.
     */
    private void changerSession() {
        if (sessions.isEmpty()) {
            vue.afficherMessage("Aucune session ouverte.");
            return;
        }
        vue.afficherMessage("Sessions ouvertes :");
        for (int i = 0; i < sessions.size(); i++) {
            vue.afficherMessage("  " + (i + 1) + ". " + sessions.get(i).getDescription());
        }
        int n = vue.lireEntier("Numéro de la session (0 = annuler) : ", 0, sessions.size());
        if (n > 0) {
            sessionCourante = sessions.get(n - 1);
        }
    }

    /**
     * Charge un fichier de domaine dont l'utilisateur donne le chemin.
     */
    private void chargerAutreFichier() {
        String chemin = vue.lireTexte("Chemin du fichier (vide = annuler) : ");
        if (chemin.isEmpty()) {
            return;
        }
        chemin = chemin.replace('\\', '/');
        if (domaines.containsKey(chemin)) {
            vue.afficherMessage("Ce fichier est déjà chargé.");
            return;
        }
        chargerFichier(chemin);
    }

    // ==================== menu usager ====================

    /**
     * Traite un choix du menu usager.
     *
     * @param choix le numéro choisi
     */
    private void traiterMenuUsager(int choix) {
        switch (choix) {
            case 1:
                afficherDisponibles();
                break;
            case 2:
                rechercherItineraire();
                break;
            case 3:
                rechercherParcours();
                break;
            case 4:
                definirCriteres();
  break;
     case 5:
         chercherServicePlusProche();
                break;
            case 0:
                sessionCourante = null;
                break;
            default:
                vue.afficherMessage("Choix invalide : tapez un des numéros du menu.");
                break;
        }
    }

    /**
     * Affiche les pistes et remontées ouvertes, puis les services et leur état.
     */
    private void afficherDisponibles() {
        DomaineSkiable d = sessionCourante.getDomaine();
        int ouvertes = 0;
        vue.afficherMessage("Pistes ouvertes :");
        for (Piste p : d.getPistes()) {
            if (p.estOuverte()) {
                vue.afficherMessage("  " + decrireLiaison(p));
                ouvertes++;
            }
        }
        vue.afficherMessage("Remontées ouvertes :");
        for (Remontee r : d.getRemontees()) {
            if (r.estOuverte()) {
                vue.afficherMessage("  " + decrireLiaison(r));
                ouvertes++;
            }
        }
        vue.afficherMessage(ouvertes + " liaison(s) ouverte(s) sur " + d.getLiaisons().size() + ".");
        afficherServices(d);
    }

    /**
     * Recherche un itinéraire (Dijkstra) selon les critères de l'usager.
     */
    private void rechercherItineraire() {
        DomaineSkiable d = sessionCourante.getDomaine();
        Point depart = lirePoint(d, "Point de départ", sessionCourante.getDepartParDefaut());
        if (depart == null) {
            return;
        }
        Point arrivee = lirePoint(d, "Point d'arrivée", null);
        if (arrivee == null) {
            return;
        }
        if (depart.equals(arrivee)) {
            vue.afficherMessage("Le départ et l'arrivée sont identiques : aucun calcul.");
            return;
        }
        Preference pref = sessionCourante.getPreference();
        Itineraire it = Dijkstra.plusCourtChemin(d, depart, arrivee, pref);
        if (it == null) {
            // on regarde si le problème vient des critères ou des fermetures
            Itineraire sansCritere = Dijkstra.plusCourtChemin(d, depart, arrivee, new Preference());
            if (sansCritere == null) {
                vue.afficherMessage("Aucun itinéraire de " + depart.getNom() + " vers " + arrivee.getNom()
                        + " : les liaisons nécessaires sont fermées.");
            } else {
                vue.afficherMessage("Aucun itinéraire ne respecte vos critères ("
                        + pref + ").");
                vue.afficherMessage("Essayez de les assouplir (menu 4) : un itinéraire existe sans critère.");
            }
            return;
        }
        vue.afficherMessage("Itinéraire de " + depart.getNom() + " vers " + arrivee.getNom()
                + " (critère : " + pref.getCritere() + ") :");
        vue.afficherChemin(it);
    }

    /**
     * Recherche un parcours de glisse (DFS limité), avec ou sans retour au départ.
     */
    private void rechercherParcours() {
        DomaineSkiable d = sessionCourante.getDomaine();
        Point depart = lirePoint(d, "Point de départ", sessionCourante.getDepartParDefaut());
        if (depart == null) {
            return;
        }
        boolean retour = vue.lireOuiNon("Revenir au point de départ ?");

        // copie des critères : la durée saisie ici ne change pas les critères de l'usager
        Preference pref = copier(sessionCourante.getPreference());
        double dureeParDefaut = pref.getDureeMax();
        if (dureeParDefaut <= 0) {
            dureeParDefaut = RechercheBoucle.DUREE_MAX_DEFAUT;
        }
        String texte = vue.lireTexte("Durée maximale en minutes (Entrée = "
                + VueConsole.nombre(dureeParDefaut) + ") : ");
        double duree = dureeParDefaut;
        while (!texte.isEmpty()) {
            try {
                duree = Double.parseDouble(texte.replace(',', '.'));
                if (duree > 0) {
                    break;
                }
                vue.afficherMessage("La durée doit être positive.");
            } catch (NumberFormatException e) {
                vue.afficherMessage("Saisie invalide : entrez un nombre.");
            }
            texte = vue.lireTexte("Durée maximale en minutes : ");
            duree = dureeParDefaut;
        }
        pref.setDureeMax(duree);

        ParcoursGlisse pg = RechercheBoucle.chercher(d, depart, pref, retour);
        if (pg == null) {
            vue.afficherMessage("Aucun parcours de glisse possible avec ces critères (durée max "
                    + VueConsole.nombre(duree) + " min).");
            vue.afficherMessage("Changez les critères : durée plus longue, moins de niveaux ou de remontées exclus.");
            return;
        }
        if (retour) {
            vue.afficherMessage("Parcours avec retour à " + depart.getNom() + " :");
        } else {
            vue.afficherMessage("Parcours depuis " + depart.getNom() + " (sans retour imposé) :");
        }
        vue.afficherChemin(pg);
    }

    /**
     * Sous-menu de définition des critères de l'usager.
     */
    private void definirCriteres() {
        Preference pref = sessionCourante.getPreference();
        boolean fini = false;
        while (!fini) {
            vue.afficherMessage("");
            vue.afficherMessage("Critères actuels : " + pref);
            vue.afficherMessage("1. Exclure / réautoriser un niveau de piste");
            vue.afficherMessage("2. Exclure / réautoriser un type de remontée");
            vue.afficherMessage("3. Durée maximale");
            vue.afficherMessage("4. Longueur maximale");
            vue.afficherMessage("5. Nombre maximal de descentes");
            vue.afficherMessage("6. Critère d'optimisation");
            vue.afficherMessage("7. Tout réinitialiser");
            vue.afficherMessage("0. Retour");
            int choix = vue.lireChoix();
            switch (choix) {
                case 1:
                    basculerNiveau(pref);
                    break;
                case 2:
                    basculerTypeRemontee(pref);
                    break;
                case 3:
                    pref.setDureeMax(vue.lireReel("Durée max en minutes (0 = sans limite) : ", 0));
                    break;
                case 4:
                    pref.setLongueurMax(vue.lireReel("Longueur max en mètres (0 = sans limite) : ", 0));
                    break;
                case 5:
                    pref.setNbDescentesMax(vue.lireEntier("Nombre max de descentes (0 = sans limite) : ",
                            0, Integer.MAX_VALUE));
                    break;
                case 6:
                    choisirCritere(pref);
                    break;
                case 7:
                    reinitialiser(pref);
                    vue.afficherMessage("Critères réinitialisés.");
                    break;
                case 0:
                    fini = true;
                    break;
                default:
                    vue.afficherMessage("Choix invalide : tapez un des numéros du menu.");
                    break;
            }
        }
    }

    /**
     * Exclut un niveau de piste, ou le réautorise s'il était déjà exclu.
     *
     * @param pref les critères à modifier
     */
    private void basculerNiveau(Preference pref) {
        Niveau[] niveaux = Niveau.values();
        for (int i = 0; i < niveaux.length; i++) {
            String etat = "autorisé";
            if (pref.getNiveauxExclus().contains(niveaux[i])) {
                etat = "exclu";
            }
            vue.afficherMessage("  " + (i + 1) + ". " + niveaux[i] + " (" + etat + ")");
        }
        int n = vue.lireEntier("Numéro du niveau (0 = annuler) : ", 0, niveaux.length);
        if (n == 0) {
            return;
        }
        Niveau niv = niveaux[n - 1];
        if (pref.getNiveauxExclus().contains(niv)) {
            pref.getNiveauxExclus().remove(niv);
            vue.afficherMessage(niv + " réautorisé.");
        } else {
            pref.getNiveauxExclus().add(niv);
            vue.afficherMessage(niv + " exclu.");
        }
    }

    /**
     * Exclut un type de remontée, ou le réautorise s'il était déjà exclu.
     *
     * @param pref les critères à modifier
     */
    private void basculerTypeRemontee(Preference pref) {
        TypeRemontee[] types = TypeRemontee.values();
        for (int i = 0; i < types.length; i++) {
            String etat = "autorisé";
            if (pref.getTypesExclus().contains(types[i])) {
                etat = "exclu";
            }
            vue.afficherMessage("  " + (i + 1) + ". " + types[i] + " (" + etat + ")");
        }
        int n = vue.lireEntier("Numéro du type (0 = annuler) : ", 0, types.length);
        if (n == 0) {
            return;
        }
        TypeRemontee t = types[n - 1];
        if (pref.getTypesExclus().contains(t)) {
            pref.getTypesExclus().remove(t);
            vue.afficherMessage(t + " réautorisé.");
        } else {
            pref.getTypesExclus().add(t);
            vue.afficherMessage(t + " exclu.");
        }
    }

    /**
     * Fait choisir le critère d'optimisation.
     *
     * @param pref les critères à modifier
     */
    private void choisirCritere(Preference pref) {
        CritereOptimisation[] criteres = CritereOptimisation.values();
        for (int i = 0; i < criteres.length; i++) {
            vue.afficherMessage("  " + (i + 1) + ". " + criteres[i]);
        }
        int n = vue.lireEntier("Numéro du critère : ", 1, criteres.length);
        pref.setCritere(criteres[n - 1]);
    }

    /**
     * Remet les critères à leurs valeurs par défaut.
     *
     * @param pref les critères à réinitialiser
     */
    private void reinitialiser(Preference pref) {
        pref.getNiveauxExclus().clear();
        pref.getTypesExclus().clear();
        pref.setDureeMax(0);
        pref.setLongueurMax(0);
        pref.setNbDescentesMax(0);
        pref.setCritere(CritereOptimisation.DUREE);
    }

    // ==================== menu gestionnaire ====================

    /**
     * Traite un choix du menu gestionnaire.
     *
     * @param choix le numéro choisi
     */
    private void traiterMenuGestionnaire(int choix) {
        switch (choix) {
            case 1:
                afficherInformations();
                break;
            case 2:
                ouvrirFermerLiaison();
                break;
            case 3:
                simulerFermeture();
                break;
            case 4:
                mettreAJourService();
                break;
            case 5:
                analyserCapacites();
                break;
            case 6:
                modifierCapacite();
         break;
     case 7:
         afficherPointsEloignes();
                break;
            case 0:
                sessionCourante = null;
                break;
            default:
                vue.afficherMessage("Choix invalide : tapez un des numéros du menu.");
                break;
        }
    }

    /**
     * Affiche toutes les informations du domaine : points, pistes, remontées, services, bornes, zones.
     */
    private void afficherInformations() {
        DomaineSkiable d = sessionCourante.getDomaine();
        vue.afficherMessage("Domaine : " + d.getNom());
        vue.afficherMessage("Points (" + d.getPoints().size() + ") :");
        for (Point p : d.getPoints()) {
            vue.afficherMessage("  " + p.getId() + " " + p.getNom() + ", " + p.getAltitude() + " m, " + p.getType());
        }
        vue.afficherMessage("Pistes (" + d.getPistes().size() + ") :");
        for (Piste p : d.getPistes()) {
            vue.afficherMessage("  " + decrireLiaison(p) + " - " + p.getEtat());
        }
        vue.afficherMessage("Remontées (" + d.getRemontees().size() + ") :");
        for (Remontee r : d.getRemontees()) {
            vue.afficherMessage("  " + decrireLiaison(r) + " - " + r.getEtat());
        }
        afficherServices(d);
        vue.afficherMessage("Bornes (" + d.getBornes().size() + ") :");
        for (Borne b : d.getBornes()) {
            vue.afficherMessage("  " + b.getId() + " sur " + b.getEmplacement().getId()
                    + " " + b.getEmplacement().getNom());
        }
        List<Set<Point>> zones = Parcours.composantesFortementConnexes(d);
        vue.afficherMessage("Zones (composantes fortement connexes, liaisons ouvertes) : " + zones.size());
        for (Set<Point> z : zones) {
            vue.afficherMessage("  " + listeIds(z));
        }
    }

    /**
     * Ouvre ou ferme une piste ou une remontée, puis sauvegarde le fichier.
     */
    private void ouvrirFermerLiaison() {
        DomaineSkiable d = sessionCourante.getDomaine();
        Liaison l = lireLiaison(d);
        if (l == null) {
            return;
        }
        vue.afficherMessage(decrireLiaison(l) + " est actuellement " + l.getEtat() + ".");
        int action = vue.lireEntier("1. Ouvrir  2. Fermer  0. Annuler : ", 0, 2);
        if (action == 0) {
            return;
        }
        Etat nouvel = Etat.OUVERTE;
        if (action == 2) {
            nouvel = Etat.FERMEE;
        }
        if (d.changerEtat(l.getId(), nouvel)) {
            vue.afficherMessage(l.getId() + " est maintenant " + nouvel + ".");
            sauvegarder();
        } else {
            vue.afficherMessage(l.getId() + " est déjà " + nouvel + " : rien n'a été modifié.");
        }
    }

    /**
     * Simule la fermeture d'une liaison : liste les points qui deviennent inaccessibles
     * depuis les bornes, restaure l'état, puis le gestionnaire confirme ou annule.
     */
    private void simulerFermeture() {
        DomaineSkiable d = sessionCourante.getDomaine();
        Liaison l = lireLiaison(d);
        if (l == null) {
            return;
        }
        if (!l.estOuverte()) {
            vue.afficherMessage(l.getId() + " est déjà fermée : rien à simuler.");
            return;
        }

        // points de départ : les bornes, ou un point choisi s'il n'y a pas de borne
        List<Point> departs = new ArrayList<>();
        for (Borne b : d.getBornes()) {
            departs.add(b.getEmplacement());
        }
        if (departs.isEmpty()) {
            Point p = lirePoint(d, "Point de départ des skieurs", null);
            if (p == null) {
                return;
            }
            departs.add(p);
        }

        Set<Point> avant = accessiblesDepuis(d, departs);
        d.changerEtat(l.getId(), Etat.FERMEE);
        Set<Point> apres = accessiblesDepuis(d, departs);
        d.changerEtat(l.getId(), Etat.OUVERTE);

        List<Point> perdus = new ArrayList<>();
        for (Point p : avant) {
            if (!apres.contains(p)) {
                perdus.add(p);
            }
        }
        vue.afficherMessage("Départs considérés : " + listeIds(departs));
        if (perdus.isEmpty()) {
            vue.afficherMessage("Fermer " + l.getId() + " n'isole aucun point.");
        } else {
            vue.afficherMessage("Fermer " + l.getId() + " rend " + perdus.size() + " point(s) inaccessible(s) :");
            for (Point p : perdus) {
                vue.afficherMessage("  " + p.getId() + " " + p.getNom());
            }
        }
        if (vue.lireOuiNon("Confirmer la fermeture de " + l.getId() + " ?")) {
            d.changerEtat(l.getId(), Etat.FERMEE);
            vue.afficherMessage(l.getId() + " est maintenant FERMEE.");
            sauvegarder();
        } else {
            vue.afficherMessage("Fermeture annulée : " + l.getId() + " reste OUVERTE.");
        }
    }

    /**
     * Ouvre ou ferme un service, puis sauvegarde le fichier.
     */
    private void mettreAJourService() {
        DomaineSkiable d = sessionCourante.getDomaine();
        if (d.getServices().isEmpty()) {
            vue.afficherMessage("Ce domaine n'a aucun service.");
            return;
        }
        afficherServices(d);
        Service s = null;
        while (s == null) {
            String id = vue.lireTexte("Identifiant du service (vide = annuler) : ").toUpperCase();
            if (id.isEmpty()) {
                return;
            }
            for (Service x : d.getServices()) {
                if (x.getId().equals(id)) {
                    s = x;
                }
            }
            if (s == null) {
                vue.afficherMessage("Service " + id + " inexistant.");
            }
        }
        int action = vue.lireEntier("1. Ouvrir  2. Fermer  0. Annuler : ", 0, 2);
        if (action == 0) {
            return;
        }
        boolean ouvrir = (action == 1);
        if (s.estOuvert() == ouvrir) {
            vue.afficherMessage(s.getId() + " est déjà " + etatService(s) + " : rien n'a été modifié.");
            return;
        }
        s.setOuvert(ouvrir);
        vue.afficherMessage(s.getId() + " " + s.getNom() + " est maintenant " + etatService(s) + ".");
        sauvegarder();
    }

    /**
     * Affiche le flot maximal et les goulots entre deux points, puis le taux de charge des remontées.
     */
    private void analyserCapacites() {
        DomaineSkiable d = sessionCourante.getDomaine();
        Point source = lirePoint(d, "Point de départ des skieurs", null);
        if (source == null) {
            return;
        }
        Point puits = lirePoint(d, "Point d'arrivée des skieurs", null);
        if (puits == null) {
            return;
        }
        if (source.equals(puits)) {
            vue.afficherMessage("Le départ et l'arrivée sont identiques : aucun calcul.");
        } else {
            afficherFlot(d, source, puits);
        }

        vue.afficherMessage("Taux de charge (3000 skieurs/h répartis sur tous les trajets) :");
        Map<Remontee, Double> taux = AnalyseCapacite.tauxCharge(d);
        for (Remontee r : taux.keySet()) {
            vue.afficherMessage("  " + r.getId() + " " + r.getNom() + " (capacité " + r.getCapacite() + "/h) : "
                    + Math.round(taux.get(r) * 100) + " %");
        }
    }

    /**
     * Modifie la capacité d'une remontée ou la double (copie parallèle),
     * avec si on le souhaite une comparaison du flot avant et après.
     */
    private void modifierCapacite() {
        DomaineSkiable d = sessionCourante.getDomaine();
        int action = vue.lireEntier("1. Modifier une capacité  2. Doubler une remontée  0. Annuler : ", 0, 2);
        if (action == 0) {
            return;
        }
        Remontee r = lireRemontee(d);
        if (r == null) {
            return;
        }

        // comparaison facultative : flot avant / après
        Point source = null;
        Point puits = null;
        int flotAvant = 0;
        if (vue.lireOuiNon("Comparer le flot maximal avant et après ?")) {
            source = lirePoint(d, "Point de départ des skieurs", null);
            if (source != null) {
                puits = lirePoint(d, "Point d'arrivée des skieurs", null);
            }
            if (puits != null) {
                flotAvant = AnalyseCapacite.flotMax(d, source, puits);
            }
        }

        if (action == 1) {
            vue.afficherMessage(r.getId() + " a une capacité de " + r.getCapacite() + " skieurs/h.");
            int c = vue.lireEntier("Nouvelle capacité : ", 1, Integer.MAX_VALUE / 2);
            r.setCapacite(c);
            vue.afficherMessage("Capacité de " + r.getId() + " : " + c + " skieurs/h.");
        } else {
            String id = r.getId() + "b";
            while (d.getLiaison(id) != null) {
                id = id + "b";
            }
            Remontee copie = new Remontee(id, r.getNom() + " (doublée)", r.getDepart(), r.getArrivee(),
                    r.getType(), r.getDuree(), r.getLongueur(), r.getCapacite(), Etat.OUVERTE);
            d.ajouterLiaison(copie);
            vue.afficherMessage("Remontée " + id + " ajoutée en parallèle de " + r.getId() + ".");
        }
        sauvegarder();

        if (puits != null) {
            int flotApres = AnalyseCapacite.flotMax(d, source, puits);
            if (flotAvant >= AnalyseCapacite.INFINI || flotApres >= AnalyseCapacite.INFINI) {
                // pas de différence calculable avec un flot illimité
                vue.afficherMessage("Flot de " + source.getId() + " vers " + puits.getId() + " : "
                        + texteFlot(flotAvant) + " avant, " + texteFlot(flotApres) + " après.");
                return;
            }
            vue.afficherMessage("Flot de " + source.getId() + " vers " + puits.getId() + " : "
                    + flotAvant + " avant, " + flotApres + " après (" + signe(flotApres - flotAvant) + ").");
            vue.afficherMessage("Goulot(s) après : " + listeIdsRemontees(AnalyseCapacite.goulots(d, source, puits)));
        }
    }

    // ==================== extension : service le plus proche ====================

    /**
     * Usager : affiche l'itinéraire le plus rapide vers le service ouvert le plus proche
     * (restaurant par défaut), en respectant les exclusions de l'usager.
     */
    private void chercherServicePlusProche() {
        DomaineSkiable d = sessionCourante.getDomaine();
 TypeService type = choisirTypeService();
        if (type == null) {
     return;
        }
 Point depart = lirePoint(d, "Point de départ", sessionCourante.getDepartParDefaut());
        if (depart == null) {
            return;
        }
        Itineraire it = ServicePlusProche.versPlusProche(d, depart, type, sessionCourante.getPreference());
        if (it == null) {
            if (ServicePlusProche.pointsAvecService(d, type).isEmpty()) {
  vue.afficherMessage("Aucun service " + type + " ouvert dans ce domaine.");
     } else {
  vue.afficherMessage("Aucun service " + type + " atteignable depuis " + depart.getNom()
          + " avec l'état actuel du domaine et vos critères.");
     }
     return;
 }
        if (it.getLiaisons().isEmpty()) {
     Service ici = ServicePlusProche.serviceOuvert(depart, type);
            vue.afficherMessage("Vous y êtes : " + ici.getNom() + " est sur " + depart.getNom() + ".");
     return;
 }
        List<Liaison> etapes = it.getLiaisons();
        Point arrivee = etapes.get(etapes.size() - 1).getArrivee();
        Service s = ServicePlusProche.serviceOuvert(arrivee, type);
        vue.afficherMessage("Le plus proche : " + s.getId() + " " + s.getNom() + " sur " + arrivee.getNom() + ".");
        vue.afficherChemin(it);
    }

    /**
     * Gestionnaire : liste les points trop éloignés d'un service (au-delà d'un seuil en minutes),
     * avec le temps vers le service le plus proche.
     */
    private void afficherPointsEloignes() {
        DomaineSkiable d = sessionCourante.getDomaine();
        TypeService type = choisirTypeService();
        if (type == null) {
     return;
 }
        double seuil = vue.lireReel("Temps maximal acceptable en minutes : ", 0);
        vue.afficherMessage("Points avec un service " + type + " ouvert : "
         + listeIds(ServicePlusProche.pointsAvecService(d, type)));
 List<Point> loin = ServicePlusProche.pointsTropEloignes(d, type, seuil);
        if (loin.isEmpty()) {
            vue.afficherMessage("Tous les points sont à " + VueConsole.nombre(seuil)
      + " min ou moins d'un service " + type + ".");
     return;
 }
        vue.afficherMessage(loin.size() + " point(s) à plus de " + VueConsole.nombre(seuil) + " min :");
        for (Point p : loin) {
     Itineraire versService = ServicePlusProche.versPlusProche(d, p, type, null);
     String temps = "aucun service atteignable";
            if (versService != null) {
  temps = VueConsole.nombre(versService.getDureeTotale()) + " min";
     }
            vue.afficherMessage("  " + p.getId() + " " + p.getNom() + " : " + temps);
        }
    }

    /**
     * Fait choisir un type de service (Entrée = RESTAURANT).
     *
     * @return le type choisi, ou null si l'utilisateur annule
     */
    private TypeService choisirTypeService() {
 TypeService[] types = TypeService.values();
        for (int i = 0; i < types.length; i++) {
     vue.afficherMessage("  " + (i + 1) + ". " + types[i]);
 }
        while (true) {
     String texte = vue.lireTexte("Type de service (Entrée = RESTAURANT, 0 = annuler) : ");
     if (texte.isEmpty()) {
  return TypeService.RESTAURANT;
     }
     try {
         int n = Integer.parseInt(texte);
         if (n == 0) {
      return null;
  }
         if (n >= 1 && n <= types.length) {
      return types[n - 1];
  }
     } catch (NumberFormatException e) {
  // pas un nombre : on redemande juste en dessous
            }
     vue.afficherMessage("Saisie invalide : entrez un numéro entre 1 et " + types.length + ".");
 }
    }

    // ==================== outils ====================

    /**
     * Affiche le flot maximal et les goulots entre deux points.
     *
     * @param d      le domaine
     * @param source le départ
     * @param puits  l'arrivée
     */
    private void afficherFlot(DomaineSkiable d, Point source, Point puits) {
        int flot = AnalyseCapacite.flotMax(d, source, puits);
        if (flot >= AnalyseCapacite.INFINI) {
            vue.afficherMessage("Flot maximal de " + source.getNom() + " vers " + puits.getNom() + " : illimité.");
            vue.afficherMessage("On peut y aller uniquement par des pistes : aucune remontée ne limite le débit.");
            return;
        }
        vue.afficherMessage("Flot maximal de " + source.getNom() + " vers " + puits.getNom() + " : "
                + flot + " skieurs/h.");
        if (flot == 0) {
            vue.afficherMessage("Aucun chemin ouvert entre ces deux points.");
            return;
        }
        List<Remontee> goulots = AnalyseCapacite.goulots(d, source, puits);
        if (goulots.isEmpty()) {
            vue.afficherMessage("Aucun goulot (aucune remontée ne limite ce flot).");
        } else {
            vue.afficherMessage("Goulot(s) d'étranglement : ");
            for (Remontee r : goulots) {
                vue.afficherMessage("  " + r.getId() + " " + r.getNom() + " (" + r.getCapacite() + " skieurs/h)");
            }
        }
    }

    /**
     * Demande un point par son identifiant, en redemandant tant qu'il n'existe pas.
     *
     * @param d      le domaine
     * @param texte  le nom de la saisie (« Point de départ »...)
     * @param defaut le point proposé par défaut (Entrée), ou null
     * @return le point choisi, ou null si l'utilisateur tape 0 pour annuler
     */
    private Point lirePoint(DomaineSkiable d, String texte, Point defaut) {
        String question = texte;
        if (defaut != null) {
            question = question + " [Entrée = " + defaut.getId() + " " + defaut.getNom() + "]";
        }
        question = question + " (0 = annuler) : ";
        while (true) {
            String id = vue.lireTexte(question).toUpperCase();
            if (id.equals("0")) {
                return null;
            }
            if (id.isEmpty() && defaut != null) {
                return defaut;
            }
            Point p = d.getPoint(id);
            if (p != null) {
                return p;
            }
            vue.afficherMessage("Point « " + id + " » inexistant. Points : " + listeIds(d.getPoints()));
        }
    }

    /**
     * Demande une liaison (piste ou remontée) par son identifiant.
     *
     * @param d le domaine
     * @return la liaison choisie, ou null si l'utilisateur annule (saisie vide)
     */
    private Liaison lireLiaison(DomaineSkiable d) {
        while (true) {
            String id = vue.lireTexte("Identifiant de la piste ou remontée (vide = annuler) : ").toUpperCase();
            if (id.isEmpty()) {
                return null;
            }
            Liaison l = d.getLiaison(id);
            if (l != null) {
                return l;
            }
            vue.afficherMessage("Liaison « " + id + " » inexistante.");
        }
    }

    /**
     * Demande une remontée par son identifiant.
     *
     * @param d le domaine
     * @return la remontée choisie, ou null si l'utilisateur annule (saisie vide)
     */
    private Remontee lireRemontee(DomaineSkiable d) {
        while (true) {
            String id = vue.lireTexte("Identifiant de la remontée (vide = annuler) : ").toUpperCase();
            if (id.isEmpty()) {
                return null;
            }
            Liaison l = d.getLiaison(id);
            if (l instanceof Remontee) {
                return (Remontee) l;
            }
            vue.afficherMessage("« " + id + " » n'est pas une remontée du domaine.");
        }
    }

    /**
     * Calcule les points atteignables depuis au moins un des départs.
     *
     * @param d       le domaine
     * @param departs les points de départ
     * @return l'union des points accessibles
     */
    private Set<Point> accessiblesDepuis(DomaineSkiable d, List<Point> departs) {
        Set<Point> resultat = new LinkedHashSet<>();
        for (Point p : departs) {
            resultat.addAll(Parcours.accessibles(d, p));
        }
        return resultat;
    }

    /**
     * Affiche les services du domaine avec leur point et leur état.
     *
     * @param d le domaine
     */
    private void afficherServices(DomaineSkiable d) {
        vue.afficherMessage("Services (" + d.getServices().size() + ") :");
        for (Point p : d.getPoints()) {
            for (Service s : p.getServices()) {
                vue.afficherMessage("  " + s.getId() + " " + s.getNom() + " (" + s.getType() + ") sur "
                        + p.getId() + " " + p.getNom() + " - " + etatService(s));
            }
        }
    }

    /**
     * @param s un service
     * @return « ouvert » ou « fermé »
     */
    private String etatService(Service s) {
        if (s.estOuvert()) {
            return "ouvert";
        }
        return "fermé";
    }

    /**
     * Décrit une liaison sur une ligne.
     *
     * @param l la liaison
     * @return par exemple « PI1 Le Mur (NOIRE) : Sommet de l'Aiguille → Col du Loup, 4 min, 1100 m »
     */
    private String decrireLiaison(Liaison l) {
        String detail;
        if (l instanceof Piste) {
            detail = ((Piste) l).getNiveau().toString();
        } else {
            Remontee r = (Remontee) l;
            detail = r.getType() + ", " + r.getCapacite() + "/h";
        }
        return l.getId() + " " + l.getNom() + " (" + detail + ") : " + l.getDepart().getNom()
                + " → " + l.getArrivee().getNom() + ", " + VueConsole.nombre(l.getDuree()) + " min, "
                + VueConsole.nombre(l.getLongueur()) + " m";
    }

    /**
     * @param points des points
     * @return leurs identifiants séparés par des virgules
     */
    private String listeIds(Iterable<Point> points) {
        List<String> ids = new ArrayList<>();
        for (Point p : points) {
            ids.add(p.getId());
        }
        return String.join(", ", ids);
    }

    /**
     * @param remontees des remontées
     * @return leurs identifiants séparés par des virgules, ou « aucun »
     */
    private String listeIdsRemontees(List<Remontee> remontees) {
        if (remontees.isEmpty()) {
            return "aucun";
        }
        List<String> ids = new ArrayList<>();
        for (Remontee r : remontees) {
            ids.add(r.getId());
        }
        return String.join(", ", ids);
    }

    /**
     * @param n un nombre
     * @return le nombre avec son signe (« +600 », « -200 », « 0 »)
     */
    private String signe(int n) {
        if (n > 0) {
            return "+" + n;
        }
        return String.valueOf(n);
    }

    /**
     * Texte d'un flot : le nombre de skieurs/h, ou « illimité » si seules des pistes sont utilisées.
     *
     * @param flot le flot calculé par AnalyseCapacite.flotMax
     * @return par exemple « 1800 skieurs/h » ou « illimité (uniquement des pistes) »
     */
    private String texteFlot(int flot) {
        if (flot >= AnalyseCapacite.INFINI) {
            return "illimité (uniquement des pistes)";
        }
        return flot + " skieurs/h";
    }

    /**
     * Copie des critères, pour les modifier sans toucher à ceux de l'usager.
     *
     * @param p les critères d'origine
     * @return une copie indépendante
     */
    private Preference copier(Preference p) {
        Preference c = new Preference();
        c.getNiveauxExclus().addAll(p.getNiveauxExclus());
        c.getTypesExclus().addAll(p.getTypesExclus());
        c.setDureeMax(p.getDureeMax());
        c.setLongueurMax(p.getLongueurMax());
        c.setNbDescentesMax(p.getNbDescentesMax());
        c.setCritere(p.getCritere());
        return c;
    }
}
