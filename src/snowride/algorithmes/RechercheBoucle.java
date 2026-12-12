package snowride.algorithmes;

import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.ParcoursGlisse;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Preference;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Recherche d'un parcours de glisse par DFS avec retour arrière (section 7.5 du dossier).
 * Une liaison n'est jamais prise deux fois, mais on peut repasser par un point.
 * Meilleur parcours : le plus de descentes, puis à égalité la plus grande durée.
 * Complexité exponentielle dans le pire cas, limitée en pratique par la durée max.
 */
public final class RechercheBoucle {

    /**
     * Durée maximale utilisée quand la préférence n'en fixe pas (en minutes).
     */
    public static final double DUREE_MAX_DEFAUT = 60;

    /**
     * Classe utilitaire : on ne crée pas d'objet RechercheBoucle.
     */
    private RechercheBoucle() {
    }

    /**
     * Cherche le meilleur parcours de glisse avec retour au point de départ.
     *
     * @param domaine le domaine skiable
     * @param depart  le point de départ (et d'arrivée)
     * @param pref    les préférences (null = aucune préférence)
     * @return le meilleur parcours, ou null s'il n'y en a aucun
     * @throws IllegalArgumentException si le domaine ou le départ est null
     */
    public static ParcoursGlisse chercher(DomaineSkiable domaine, Point depart, Preference pref) {
        return chercher(domaine, depart, pref, true);
    }

    /**
     * Cherche le meilleur parcours de glisse, avec ou sans retour au départ.
     * Avec retour : le parcours doit revenir au départ.
     * Sans retour : le parcours doit finir par une piste.
     *
     * @param domaine        le domaine skiable
     * @param depart         le point de départ
     * @param pref           les préférences (null = aucune préférence)
     * @param retourAuDepart true pour imposer le retour au départ
     * @return le meilleur parcours, ou null s'il n'y en a aucun
     * @throws IllegalArgumentException si le domaine ou le départ est null
     */
    public static ParcoursGlisse chercher(DomaineSkiable domaine, Point depart, Preference pref,
                                          boolean retourAuDepart) {
        if (domaine == null || depart == null) {
            throw new IllegalArgumentException("domaine et départ sont obligatoires");
        }
        if (pref == null) {
            pref = new Preference();
        }
        Recherche r = new Recherche(domaine, depart, pref, retourAuDepart);
        r.explorer(depart, 0, 0, 0);
        if (r.meilleur == null) {
            return null;
        }
        return new ParcoursGlisse(r.meilleur, retourAuDepart);
    }

    /**
     * Données de travail de la recherche (chemin en cours et meilleur candidat).
     */
    private static class Recherche {

        /**
         * Domaine parcouru.
         */
        private final DomaineSkiable domaine;

        /**
         * Point de départ.
         */
        private final Point depart;

        /**
         * Préférences de l'usager.
         */
        private final Preference pref;

        /**
         * true si le parcours doit revenir au départ.
         */
        private final boolean retourAuDepart;

        /**
         * Durée maximale effective (celle de la préférence, ou 60 min par défaut).
         */
        private final double dureeMax;

        /**
         * Chemin en cours de construction.
         */
        private final List<Liaison> chemin = new ArrayList<>();

        /**
         * Liaisons déjà prises dans le chemin en cours.
         */
        private final Set<Liaison> utilisees = new HashSet<>();

        /**
         * Copie du meilleur chemin trouvé (null si aucun).
         */
        private List<Liaison> meilleur;

        /**
         * Nombre de descentes du meilleur chemin.
         */
        private int meilleuresDescentes;

        /**
         * Durée du meilleur chemin.
         */
        private double meilleureDuree;

        /**
         * Prépare la recherche.
         *
         * @param domaine        le domaine
         * @param depart         le départ
         * @param pref           les préférences
         * @param retourAuDepart true si le retour au départ est imposé
         */
        Recherche(DomaineSkiable domaine, Point depart, Preference pref, boolean retourAuDepart) {
            this.domaine = domaine;
            this.depart = depart;
            this.pref = pref;
            this.retourAuDepart = retourAuDepart;
            if (pref.getDureeMax() > 0) {
                this.dureeMax = pref.getDureeMax();
            } else {
                this.dureeMax = DUREE_MAX_DEFAUT;
            }
            this.meilleur = null;
        }

        /**
         * Prolonge le chemin en cours depuis le point courant (appel récursif).
         *
         * @param courant   le point où l'on se trouve
         * @param duree     durée cumulée du chemin en cours
         * @param longueur  longueur cumulée du chemin en cours
         * @param descentes nombre de pistes dans le chemin en cours
         */
        void explorer(Point courant, double duree, double longueur, int descentes) {
            for (Liaison l : domaine.getSortantes(courant)) {
                if (!l.estOuverte() || !pref.accepte(l) || utilisees.contains(l)) {
                    continue;
                }
                double nouvelleDuree = duree + l.getDuree();
                double nouvelleLongueur = longueur + l.getLongueur();
                int nouvellesDescentes = descentes;
                if (l instanceof Piste) {
                    nouvellesDescentes++;
                }

                // élagage : on coupe la branche si une limite est dépassée
                if (nouvelleDuree > dureeMax) {
                    continue;
                }
                if (pref.getLongueurMax() > 0 && nouvelleLongueur > pref.getLongueurMax()) {
                    continue;
                }
                if (pref.getNbDescentesMax() > 0 && nouvellesDescentes > pref.getNbDescentesMax()) {
                    continue;
                }

                // on avance
                chemin.add(l);
                utilisees.add(l);

                if (estCandidat(l)) {
                    comparer(nouvelleDuree, nouvellesDescentes);
                }
                explorer(l.getArrivee(), nouvelleDuree, nouvelleLongueur, nouvellesDescentes);

                // retour arrière
                chemin.remove(chemin.size() - 1);
                utilisees.remove(l);
            }
        }

        /**
         * Indique si le chemin en cours, qui se termine par la liaison l, est un candidat.
         *
         * @param derniere la dernière liaison du chemin
         * @return true si le chemin est un parcours valide
         */
        private boolean estCandidat(Liaison derniere) {
            if (retourAuDepart) {
                return derniere.getArrivee().equals(depart);
            }
            return derniere instanceof Piste;
        }

        /**
         * Garde le chemin en cours s'il est meilleur que le meilleur connu.
         *
         * @param duree     durée du chemin en cours
         * @param descentes nombre de descentes du chemin en cours
         */
        private void comparer(double duree, int descentes) {
            boolean mieux = false;
            if (meilleur == null) {
                mieux = true;
            } else if (descentes > meilleuresDescentes) {
                mieux = true;
            } else if (descentes == meilleuresDescentes && duree > meilleureDuree) {
                mieux = true;
            }
            if (mieux) {
                meilleur = new ArrayList<>(chemin);
                meilleuresDescentes = descentes;
                meilleureDuree = duree;
            }
        }
    }
}
