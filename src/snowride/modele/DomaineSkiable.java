package snowride.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domaine skiable : c'est le graphe complet (multigraphe orienté).
 * <ul>
 *   <li>les sommets sont les {@link Point} ;</li>
 *   <li>les arcs sont les {@link Liaison} (pistes et remontées) ;</li>
 *   <li>le graphe est stocké en liste d'adjacence : pour chaque point,
 *       la liste de ses liaisons sortantes.</li>
 * </ul>
 * Les LinkedHashMap gardent l'ordre du fichier, pour des affichages
 * et des résultats reproductibles.
 */
public class DomaineSkiable {

    /**
     * Nom du domaine.
     */
    private String nom;

    /**
     * Index des points par identifiant.
     */
    private Map<String, Point> points;

    /**
     * Index des liaisons par identifiant.
     */
    private Map<String, Liaison> liaisons;

    /**
     * Liste d'adjacence : liaisons sortantes de chaque point.
     */
    private Map<Point, List<Liaison>> adjacence;

    /**
     * Bornes interactives du domaine.
     */
    private List<Borne> bornes;

    /**
     * Crée un domaine vide.
     *
     * @param nom le nom du domaine
     */
    public DomaineSkiable(String nom) {
        this.nom = nom;
        this.points = new LinkedHashMap<>();
        this.liaisons = new LinkedHashMap<>();
        this.adjacence = new LinkedHashMap<>();
        this.bornes = new ArrayList<>();
    }

    /**
     * Ajoute un point (un sommet) au graphe, sans liaison sortante.
     *
     * @param p le point à ajouter
     */
    public void ajouterPoint(Point p) {
        points.put(p.getId(), p);
        adjacence.put(p, new ArrayList<>());
    }

    /**
     * Ajoute une liaison (un arc) au graphe.
     * Elle est rangée dans les liaisons sortantes de son point de départ.
     *
     * @param l la liaison à ajouter
     */
    public void ajouterLiaison(Liaison l) {
        liaisons.put(l.getId(), l);
        List<Liaison> sortantes = adjacence.get(l.getDepart());
        if (sortantes == null) {
            // le point de départ n'avait pas encore de liste : on la crée
            sortantes = new ArrayList<>();
            adjacence.put(l.getDepart(), sortantes);
        }
        sortantes.add(l);
    }

    /**
     * Ajoute une borne au domaine.
     *
     * @param b la borne à ajouter
     */
    public void ajouterBorne(Borne b) {
        bornes.add(b);
    }

    /**
     * Cherche un point par son identifiant.
     *
     * @param id l'identifiant (ex. "P8")
     * @return le point, ou null s'il n'existe pas (pas d'exception)
     */
    public Point getPoint(String id) {
        return points.get(id);
    }

    /**
     * Cherche une liaison par son identifiant.
     *
     * @param id l'identifiant (ex. "R1")
     * @return la liaison, ou null si elle n'existe pas
     */
    public Liaison getLiaison(String id) {
        return liaisons.get(id);
    }

    /**
     * Donne les liaisons qui partent d'un point, ouvertes ou fermées,
     * dans l'ordre du fichier.
     *
     * @param p le point de départ
     * @return la liste (non modifiable) des liaisons sortantes, vide si le point est inconnu
     */
    public List<Liaison> getSortantes(Point p) {
        List<Liaison> sortantes = adjacence.get(p);
        if (sortantes == null) {
            return new ArrayList<>();
        }
        return Collections.unmodifiableList(sortantes);
    }

    /**
     * @return toutes les remontées du domaine, dans l'ordre du fichier
     */
    public List<Remontee> getRemontees() {
        List<Remontee> resultat = new ArrayList<>();
        for (Liaison l : liaisons.values()) {
            if (l instanceof Remontee) {
                resultat.add((Remontee) l);
            }
        }
        return resultat;
    }

    /**
     * @return toutes les pistes du domaine, dans l'ordre du fichier
     */
    public List<Piste> getPistes() {
        List<Piste> resultat = new ArrayList<>();
        for (Liaison l : liaisons.values()) {
            if (l instanceof Piste) {
                resultat.add((Piste) l);
            }
        }
        return resultat;
    }

    /**
     * Ouvre ou ferme une liaison.
     * Rien n'est modifié si l'identifiant est inconnu ou si la liaison
     * est déjà dans l'état demandé. Le modèle n'affiche rien (MVC) : c'est le
     * contrôleur qui affiche le message.
     *
     * @param idLiaison l'identifiant de la liaison
     * @param e         le nouvel état
     * @return true si l'état a changé, false sinon
     */
    public boolean changerEtat(String idLiaison, Etat e) {
        Liaison l = liaisons.get(idLiaison);
        if (l == null) {
            return false;
        }
        if (l.getEtat() == e) {
            return false;
        }
        l.setEtat(e);
        return true;
    }

    /**
     * @return le nom du domaine
     */
    public String getNom() {
        return nom;
    }

    /**
     * @return tous les points, dans l'ordre du fichier
     */
    public List<Point> getPoints() {
        return new ArrayList<>(points.values());
    }

    /**
     * @return toutes les liaisons (pistes puis remontées), dans l'ordre du fichier
     */
    public List<Liaison> getLiaisons() {
        return new ArrayList<>(liaisons.values());
    }

    /**
     * @return les bornes du domaine
     */
    public List<Borne> getBornes() {
        return bornes;
    }

    /**
     * @return tous les services, en parcourant les points dans l'ordre du fichier
     */
    public List<Service> getServices() {
        List<Service> resultat = new ArrayList<>();
        for (Point p : points.values()) {
            resultat.addAll(p.getServices());
        }
        return resultat;
    }

    /**
     * @return une description courte, par exemple "Domaine des Aiguilles (8 points, 18 liaisons)"
     */
    @Override
    public String toString() {
        return nom + " (" + points.size() + " points, " + liaisons.size() + " liaisons)";
    }
}
