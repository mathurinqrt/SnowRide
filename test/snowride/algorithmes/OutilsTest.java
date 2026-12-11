package snowride.algorithmes;

import snowride.donnees.ChargeurDomaine;
import snowride.modele.Chemin;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Point;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Petites méthodes communes aux tests des algorithmes.
 * Les domaines sont relus depuis les fichiers à chaque appel : un test ne gêne pas les autres.
 */
public final class OutilsTest {

    /**
     * Classe utilitaire : pas d'objet.
     */
    private OutilsTest() {
    }

    /**
     * @return un domaine des Aiguilles neuf (donnees/domaine_exemple.txt)
     * @throws Exception si le fichier ne peut pas être lu
     */
    public static DomaineSkiable exemple() throws Exception {
 return ChargeurDomaine.charger("donnees/domaine_exemple.txt");
    }

    /**
     * @return un grand domaine neuf (donnees/domaine_grand.txt)
     * @throws Exception si le fichier ne peut pas être lu
     */
    public static DomaineSkiable grand() throws Exception {
 return ChargeurDomaine.charger("donnees/domaine_grand.txt");
    }

    /**
     * Donne les identifiants des liaisons d'un chemin, dans l'ordre, séparés par des virgules.
     *
     * @param c le chemin
     * @return par exemple "R6,R4,PI5"
     */
    public static String ids(Chemin c) {
 List<String> liste = new ArrayList<>();
 for (Liaison l : c.getLiaisons()) {
     liste.add(l.getId());
 }
 return String.join(",", liste);
    }

    /**
     * Donne les identifiants d'un ensemble de points, triés par ordre alphabétique.
     *
     * @param points les points
     * @return l'ensemble trié des identifiants
     */
    public static Set<String> idsPoints(Collection<Point> points) {
 Set<String> resultat = new TreeSet<>();
 for (Point p : points) {
     resultat.add(p.getId());
        }
 return resultat;
    }
}
