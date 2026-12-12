package snowride.algorithmes;

import org.junit.jupiter.api.Test;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.Point;
import snowride.modele.Preference;
import snowride.modele.Service;
import snowride.modele.TypeService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'extension « service le plus proche » (E1 à E7).
 */
public class ServicePlusProcheTest {

    /**
     * Tolérance pour comparer des durées.
     */
    private static final double EPS = 1e-9;

    /**
     * E1 : depuis P8, le seul restaurant (S2 sur P5) est à 22 min par R6, R4, PI5.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e1RestaurantDepuisP8() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        Itineraire it = ServicePlusProche.versPlusProche(d, d.getPoint("P8"), TypeService.RESTAURANT, null);
        assertNotNull(it);
        assertEquals(22, it.getDureeTotale(), EPS);
        assertEquals("R6,R4,PI5", OutilsTest.ids(it));
    }

    /**
     * E2 : un point qui a déjà un restaurant donne un itinéraire vide (0 min).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e2DejaSurPlace() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 Itineraire it = ServicePlusProche.versPlusProche(d, d.getPoint("P5"), TypeService.RESTAURANT, null);
 assertNotNull(it);
 assertTrue(it.getLiaisons().isEmpty());
    }

    /**
     * E3 : si le seul restaurant est fermé, aucun restaurant n'est atteignable.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e3ServiceFermeIgnore() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        for (Service s : d.getServices()) {
     if (s.getId().equals("S2")) {
         s.setOuvert(false);
     }
        }
        assertTrue(ServicePlusProche.pointsAvecService(d, TypeService.RESTAURANT).isEmpty());
        assertNull(ServicePlusProche.versPlusProche(d, d.getPoint("P8"), TypeService.RESTAURANT, null));
        assertEquals(8, ServicePlusProche.pointsTropEloignes(d, TypeService.RESTAURANT, 60).size());
    }

    /**
     * E4 : l'état des liaisons compte : R6 fermée, P8 vers le restaurant passe à 27 min.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e4LiaisonFermee() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        d.changerEtat("R6", Etat.FERMEE);
        Itineraire it = ServicePlusProche.versPlusProche(d, d.getPoint("P8"), TypeService.RESTAURANT, null);
        assertNotNull(it);
        assertEquals(27, it.getDureeTotale(), EPS);
    }

    /**
     * E5 : les préférences sont respectées (sans piste bleue, P5 n'est plus atteignable :
     * la seule piste qui y arrive, PI5, est bleue).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e5PreferenceRespectee() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        Preference pref = new Preference();
 pref.getNiveauxExclus().add(Niveau.BLEUE);
        assertNull(ServicePlusProche.versPlusProche(d, d.getPoint("P8"), TypeService.RESTAURANT, pref));
    }

    /**
     * E6 : points à plus de 20 min du restaurant : P2 (23 min), P6 (30 min), P8 (22 min).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e6PointsTropEloignes() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        List<Point> loin = ServicePlusProche.pointsTropEloignes(d, TypeService.RESTAURANT, 20);
        List<String> ids = new ArrayList<>();
        for (Point p : loin) {
     ids.add(p.getId());
        }
 assertEquals(List.of("P2", "P6", "P8"), ids);
    }

    /**
     * E7 : sur le grand domaine, pour chaque point et chaque type (restaurant, poste de secours),
     * la durée trouvée est le minimum des distances Floyd-Warshall vers les points qui ont ce service.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void e7GrandDomaineFloydWarshall() throws Exception {
        DomaineSkiable d = OutilsTest.grand();
        List<Point> points = d.getPoints();
 int n = points.size();
        double infini = Double.POSITIVE_INFINITY;

 // distances de référence (Floyd-Warshall sur les durées)
        double[][] dist = new double[n][n];
 for (int i = 0; i < n; i++) {
     for (int j = 0; j < n; j++) {
  if (i == j) {
      dist[i][j] = 0;
         } else {
      dist[i][j] = infini;
         }
     }
 }
        for (Liaison l : d.getLiaisons()) {
     if (l.estOuverte()) {
  int i = points.indexOf(l.getDepart());
  int j = points.indexOf(l.getArrivee());
         dist[i][j] = Math.min(dist[i][j], l.getDuree());
     }
        }
        for (int k = 0; k < n; k++) {
     for (int i = 0; i < n; i++) {
  for (int j = 0; j < n; j++) {
      if (dist[i][k] + dist[k][j] < dist[i][j]) {
   dist[i][j] = dist[i][k] + dist[k][j];
      }
         }
     }
        }

 TypeService[] types = {TypeService.RESTAURANT, TypeService.POSTE_SECOURS};
 for (TypeService type : types) {
     List<Point> cibles = ServicePlusProche.pointsAvecService(d, type);
     assertTrue(!cibles.isEmpty(), "le grand domaine doit avoir des " + type);
            for (int i = 0; i < n; i++) {
         double attendu = infini;
         for (Point c : cibles) {
      attendu = Math.min(attendu, dist[i][points.indexOf(c)]);
         }
         Itineraire it = ServicePlusProche.versPlusProche(d, points.get(i), type, null);
  String cas = type + " depuis " + points.get(i).getId();
  if (attendu == infini) {
      assertNull(it, cas);
  } else {
      assertNotNull(it, cas);
      assertEquals(attendu, it.getDureeTotale(), EPS, cas);
         }
     }
        }
    }
}
