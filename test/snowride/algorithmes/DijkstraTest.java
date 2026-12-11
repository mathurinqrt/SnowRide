package snowride.algorithmes;

import org.junit.jupiter.api.Test;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Itineraire;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.Point;
import snowride.modele.Preference;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de Dijkstra : A1 à A4 et M1 à M4 du plan de tests.
 */
public class DijkstraTest {

    /**
     * Tolérance pour comparer des durées.
     */
    private static final double EPS = 1e-9;

    /**
     * A1 : P8 vers P5 en 22 min par R6, R4, PI5.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a1PlusRapide() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 Itineraire it = Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P5"), new Preference());
 assertNotNull(it);
 assertEquals(22, it.getDureeTotale(), EPS);
        assertEquals("R6,R4,PI5", OutilsTest.ids(it));
    }

    /**
     * A2 : P8 vers P2 sans piste noire en 26 min (R1, PI7, R3), avec les noires en 22 min (R1, R2, PI1).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a2Preference() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Preference sansNoire = new Preference();
        sansNoire.getNiveauxExclus().add(Niveau.NOIRE);
 Itineraire it = Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P2"), sansNoire);
 assertNotNull(it);
 assertEquals(26, it.getDureeTotale(), EPS);
        assertEquals("R1,PI7,R3", OutilsTest.ids(it));

 Itineraire avecNoires = Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P2"), new Preference());
        assertNotNull(avecNoires);
 assertEquals(22, avecNoires.getDureeTotale(), EPS);
 assertEquals("R1,R2,PI1", OutilsTest.ids(avecNoires));
    }

    /**
     * A3 : R6 fermée, P8 vers P5 en 27 min par R1, R2, PI2, PI5.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a3LiaisonFermee() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
 d.changerEtat("R6", Etat.FERMEE);
 Itineraire it = Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P5"), new Preference());
        assertNotNull(it);
 assertEquals(27, it.getDureeTotale(), EPS);
 assertEquals("R1,R2,PI2,PI5", OutilsTest.ids(it));
    }

    /**
     * A4 : sur le grand domaine, toutes les paires donnent la même durée qu'un Floyd-Warshall.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a4FloydWarshall() throws Exception {
 DomaineSkiable d = OutilsTest.grand();
        List<Point> points = d.getPoints();
 int n = points.size();
        double infini = Double.POSITIVE_INFINITY;

 // matrice des distances de référence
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

        // comparaison avec Dijkstra pour chaque paire
        for (int i = 0; i < n; i++) {
     for (int j = 0; j < n; j++) {
  if (i == j) {
      continue;
  }
  Itineraire it = Dijkstra.plusCourtChemin(d, points.get(i), points.get(j), new Preference());
  String paire = points.get(i).getId() + " -> " + points.get(j).getId();
  if (dist[i][j] == infini) {
      assertNull(it, paire);
  } else {
      assertNotNull(it, paire);
      assertEquals(dist[i][j], it.getDureeTotale(), EPS, paire);
  }
     }
 }
    }

    /**
     * M1 et M2 : P8 vers P4 en 10 min, plus d'itinéraire si R1 est fermée, 10 min après réouverture.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void m1m2FermetureEtReouvertureR1() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Point p8 = d.getPoint("P8");
        Point p4 = d.getPoint("P4");
 Itineraire avant = Dijkstra.plusCourtChemin(d, p8, p4, new Preference());
 assertNotNull(avant);
        assertEquals(10, avant.getDureeTotale(), EPS);

        d.changerEtat("R1", Etat.FERMEE);
 assertNull(Dijkstra.plusCourtChemin(d, p8, p4, new Preference()));

        d.changerEtat("R1", Etat.OUVERTE);
 Itineraire apres = Dijkstra.plusCourtChemin(d, p8, p4, new Preference());
        assertNotNull(apres);
 assertEquals(10, apres.getDureeTotale(), EPS);
    }

    /**
     * M3 : fermer R6 fait passer P8 vers P5 de 22 à 27 min.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void m3Detour() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 Point p8 = d.getPoint("P8");
 Point p5 = d.getPoint("P5");
        assertEquals(22, Dijkstra.plusCourtChemin(d, p8, p5, new Preference()).getDureeTotale(), EPS);
        d.changerEtat("R6", Etat.FERMEE);
        assertEquals(27, Dijkstra.plusCourtChemin(d, p8, p5, new Preference()).getDureeTotale(), EPS);
    }

    /**
     * M4 : fermer PI1 (Le Mur) fait passer P8 vers P2 de 22 à 26 min.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void m4FermeturePiste() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 Point p8 = d.getPoint("P8");
        Point p2 = d.getPoint("P2");
 assertEquals(22, Dijkstra.plusCourtChemin(d, p8, p2, new Preference()).getDureeTotale(), EPS);
        d.changerEtat("PI1", Etat.FERMEE);
 assertEquals(26, Dijkstra.plusCourtChemin(d, p8, p2, new Preference()).getDureeTotale(), EPS);
    }

    /**
     * Complément : un itinéraire qui dépasse la durée max est refusé.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void limiteDureeRespectee() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Preference pref = new Preference();
 pref.setDureeMax(20);
 assertNull(Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P5"), pref));
    }

    /**
     * Complément : départ = arrivée donne un itinéraire vide.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void departEgalArrivee() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Itineraire it = Dijkstra.plusCourtChemin(d, d.getPoint("P8"), d.getPoint("P8"), null);
 assertNotNull(it);
 assertTrue(it.getLiaisons().isEmpty());
    }
}
