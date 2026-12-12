package snowride.algorithmes;

import snowride.modele.DomaineSkiable;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Preference;
import snowride.modele.Service;
import snowride.modele.TypeService;

import java.util.ArrayList;
import java.util.List;

/**
 * Extension (section 10 du dossier) : trouver le service le plus proche en temps
 * (restaurant, poste de secours...) et repérer les points trop éloignés d'un service.
 * On réutilise Dijkstra : pour un point de départ, on calcule l'itinéraire vers chaque point
 * qui possède un service ouvert du type demandé, et on garde le plus rapide.
 * Les services fermés sont ignorés. Complexité : O(k·(n+m) log n) par point, k = nombre de cibles.
 */
public final class ServicePlusProche {

    /**
     * Classe utilitaire : on ne crée pas d'objet ServicePlusProche.
     */
    private ServicePlusProche() {
    }

    /**
     * Liste les points qui possèdent au moins un service ouvert du type demandé.
     *
     * @param domaine le domaine skiable
     * @param type    le type de service cherché
     * @return les points cibles, dans l'ordre du fichier
     * @throws IllegalArgumentException si le domaine ou le type est null
     */
    public static List<Point> pointsAvecService(DomaineSkiable domaine, TypeService type) {
        if (domaine == null || type == null) {
     throw new IllegalArgumentException("domaine et type sont obligatoires");
        }
        List<Point> cibles = new ArrayList<>();
        for (Point p : domaine.getPoints()) {
     if (serviceOuvert(p, type) != null) {
         cibles.add(p);
     }
 }
        return cibles;
    }

    /**
     * Donne le premier service ouvert du type demandé sur un point.
     *
     * @param p    le point
     * @param type le type de service
     * @return le service, ou null si le point n'en a pas d'ouvert
     */
    public static Service serviceOuvert(Point p, TypeService type) {
        for (Service s : p.getServices()) {
     if (s.getType() == type && s.estOuvert()) {
  return s;
     }
 }
        return null;
    }

    /**
     * Calcule l'itinéraire le plus rapide vers le service ouvert le plus proche.
     * La durée est toujours le critère de comparaison : le critère de la préférence
     * est remplacé par DUREE, mais ses exclusions et limites sont respectées.
     * À égalité de durée, on garde le premier point dans l'ordre du fichier.
     *
     * @param domaine le domaine skiable
     * @param depart  le point de départ
     * @param type    le type de service cherché
     * @param pref    les préférences (null = aucune préférence)
     * @return l'itinéraire (vide si le départ a déjà ce service), ou null si aucun service n'est atteignable
     * @throws IllegalArgumentException si le domaine, le départ ou le type est null
     */
    public static Itineraire versPlusProche(DomaineSkiable domaine, Point depart, TypeService type,
         Preference pref) {
        if (depart == null) {
            throw new IllegalArgumentException("départ obligatoire");
        }
        List<Point> cibles = pointsAvecService(domaine, type);
        if (cibles.contains(depart)) {
     return new Itineraire(new ArrayList<Liaison>());
 }

        Preference parDuree = copierEnDuree(pref);
        Itineraire meilleur = null;
        for (Point cible : cibles) {
     Itineraire it = Dijkstra.plusCourtChemin(domaine, depart, cible, parDuree);
     if (it != null) {
  if (meilleur == null || it.getDureeTotale() < meilleur.getDureeTotale()) {
      meilleur = it;
         }
     }
        }
        return meilleur;
    }

    /**
     * Liste les points dont le service le plus proche est à plus de seuil minutes,
     * ou d'où aucun service n'est atteignable.
     * On suppose un skieur sans préférence (tous niveaux, toutes remontées).
     *
     * @param domaine le domaine skiable
     * @param type    le type de service
     * @param seuil   le temps maximal acceptable, en minutes
     * @return les points trop éloignés, dans l'ordre du fichier
     * @throws IllegalArgumentException si le domaine ou le type est null, ou si le seuil est négatif
     */
    public static List<Point> pointsTropEloignes(DomaineSkiable domaine, TypeService type, double seuil) {
        if (seuil < 0) {
            throw new IllegalArgumentException("le seuil doit être positif");
        }
        List<Point> loin = new ArrayList<>();
 for (Point p : pointsDuDomaine(domaine)) {
     Itineraire it = versPlusProche(domaine, p, type, null);
     if (it == null || it.getDureeTotale() > seuil) {
         loin.add(p);
     }
        }
        return loin;
    }

    /**
     * Vérifie le domaine et renvoie ses points.
     *
     * @param domaine le domaine
     * @return la liste de ses points
     * @throws IllegalArgumentException si le domaine est null
     */
    private static List<Point> pointsDuDomaine(DomaineSkiable domaine) {
        if (domaine == null) {
            throw new IllegalArgumentException("domaine obligatoire");
        }
        return domaine.getPoints();
    }

    /**
     * Copie une préférence en forçant le critère DUREE (on cherche le plus proche en temps).
     *
     * @param pref la préférence d'origine (peut être null)
     * @return une nouvelle préférence, indépendante de l'originale
     */
    private static Preference copierEnDuree(Preference pref) {
 Preference c = new Preference();
 if (pref != null) {
     c.getNiveauxExclus().addAll(pref.getNiveauxExclus());
     c.getTypesExclus().addAll(pref.getTypesExclus());
     c.setDureeMax(pref.getDureeMax());
     c.setLongueurMax(pref.getLongueurMax());
            c.setNbDescentesMax(pref.getNbDescentesMax());
        }
        return c;
    }
}
