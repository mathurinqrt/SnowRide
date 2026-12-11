package snowride.algorithmes;

import org.junit.jupiter.api.Test;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Liaison;
import snowride.modele.Point;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests de l'accessibilité (BFS) et des zones (Tarjan) : A5 à A8, M5 et M6.
 */
public class ParcoursTest {

    /**
     * A5 : tout ouvert, depuis P8, les 8 points sont atteints.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a5ToutOuvert() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
 Set<Point> atteints = Parcours.accessibles(d, d.getPoint("P8"));
        assertEquals(8, atteints.size());
    }

    /**
     * A6 : R1 fermée, depuis P8, 4 points atteints ; P1, P2, P4, P6 inaccessibles.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a6ApresFermeture() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
 d.changerEtat("R1", Etat.FERMEE);
 Set<Point> atteints = Parcours.accessibles(d, d.getPoint("P8"));
        assertEquals(Set.of("P3", "P5", "P7", "P8"), OutilsTest.idsPoints(atteints));

 Set<Point> inaccessibles = new HashSet<>(d.getPoints());
        inaccessibles.removeAll(atteints);
 assertEquals(Set.of("P1", "P2", "P4", "P6"), OutilsTest.idsPoints(inaccessibles));
    }

    /**
     * A7 : tout ouvert, une seule zone de 8 points.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a7UneComposante() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 List<Set<Point>> zones = Parcours.composantesFortementConnexes(d);
        assertEquals(1, zones.size());
 assertEquals(8, zones.get(0).size());
    }

    /**
     * A8 : R1 fermée, deux zones {P3, P5, P7, P8} et {P1, P2, P4, P6}.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a8DeuxComposantes() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
 d.changerEtat("R1", Etat.FERMEE);
        List<Set<Point>> zones = Parcours.composantesFortementConnexes(d);
        assertEquals(2, zones.size());

 // l'ordre des zones n'est pas imposé : on compare des ensembles d'ensembles
        Set<Set<String>> obtenues = new HashSet<>();
        for (Set<Point> z : zones) {
     obtenues.add(OutilsTest.idsPoints(z));
 }
        Set<Set<String>> attendues = new HashSet<>();
 attendues.add(new TreeSet<>(Set.of("P3", "P5", "P7", "P8")));
 attendues.add(new TreeSet<>(Set.of("P1", "P2", "P4", "P6")));
 assertEquals(attendues, obtenues);
    }

    /**
     * M5 : R2 fermée, depuis P8, seul P1 est inaccessible (7 points atteints).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void m5FermetureIsolantLeSommet() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 d.changerEtat("R2", Etat.FERMEE);
 Set<Point> atteints = Parcours.accessibles(d, d.getPoint("P8"));
        assertEquals(7, atteints.size());
 Set<Point> inaccessibles = new HashSet<>(d.getPoints());
        inaccessibles.removeAll(atteints);
        assertEquals(Set.of("P1"), OutilsTest.idsPoints(inaccessibles));
    }

    /**
     * M6 : fermer PI1 ne change pas l'état des 17 autres liaisons.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void m6AucunEffetDeBord() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        d.changerEtat("PI1", Etat.FERMEE);
        int ouvertes = 0;
 for (Liaison l : d.getLiaisons()) {
     if (l.getId().equals("PI1")) {
  assertEquals(Etat.FERMEE, l.getEtat());
     } else {
  assertEquals(Etat.OUVERTE, l.getEtat(), l.getId());
  ouvertes++;
     }
 }
        assertEquals(17, ouvertes);
    }
}
