package snowride.algorithmes;

import org.junit.jupiter.api.Test;
import snowride.modele.DomaineSkiable;
import snowride.modele.Liaison;
import snowride.modele.Niveau;
import snowride.modele.ParcoursGlisse;
import snowride.modele.Piste;
import snowride.modele.Preference;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de la recherche de parcours de glisse (DFS limité) : A9, A9b, A10 et le mode sans retour.
 */
public class RechercheBoucleTest {

    /**
     * Tolérance pour comparer des durées.
     */
    private static final double EPS = 1e-9;

    /**
     * A9 : départ P8, durée max 45 : R1, R2, PI1, PI3, PI7, PI9, 43 min, 4 descentes.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a9AvecRetour() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 Preference pref = new Preference();
        pref.setDureeMax(45);
 ParcoursGlisse pg = RechercheBoucle.chercher(d, d.getPoint("P8"), pref);
        assertNotNull(pg);
        assertTrue(pg.isRetourAuDepart());
 assertEquals("R1,R2,PI1,PI3,PI7,PI9", OutilsTest.ids(pg));
 assertEquals(43, pg.getDureeTotale(), EPS);
 assertEquals(4, pg.getNombreDescentes());
 verifierValide(pg, d, 45);
 List<Liaison> l = pg.getLiaisons();
 assertEquals("P8", l.get(l.size() - 1).getArrivee().getId());
    }

    /**
     * A9b : même recherche sans piste noire : R1, R2, PI2, PI5, PI8, PI10, 41 min, 4 descentes.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a9bSansNoire() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Preference pref = new Preference();
 pref.setDureeMax(45);
 pref.getNiveauxExclus().add(Niveau.NOIRE);
        ParcoursGlisse pg = RechercheBoucle.chercher(d, d.getPoint("P8"), pref);
 assertNotNull(pg);
        assertEquals("R1,R2,PI2,PI5,PI8,PI10", OutilsTest.ids(pg));
 assertEquals(41, pg.getDureeTotale(), EPS);
        assertEquals(4, pg.getNombreDescentes());
    }

    /**
     * A10 : durée max 10, aucun parcours possible (la plus petite boucle fait 14 min).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a10Impossible() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Preference pref = new Preference();
        pref.setDureeMax(10);
 assertNull(RechercheBoucle.chercher(d, d.getPoint("P8"), pref));
    }

    /**
     * Complément (F6) : sans retour, le parcours finit par une piste et respecte la durée max.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void sansRetour() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
 Preference pref = new Preference();
        pref.setDureeMax(45);
 ParcoursGlisse pg = RechercheBoucle.chercher(d, d.getPoint("P8"), pref, false);
 assertNotNull(pg);
 assertFalse(pg.isRetourAuDepart());
 List<Liaison> l = pg.getLiaisons();
        assertTrue(l.get(l.size() - 1) instanceof Piste);
 verifierValide(pg, d, 45);
    }

    /**
     * Vérifie qu'un parcours est enchaîné, n'utilise que des liaisons ouvertes, chacune une seule fois,
     * et respecte la durée max.
     *
     * @param pg       le parcours
     * @param d        le domaine
     * @param dureeMax la durée maximale
     */
    private void verifierValide(ParcoursGlisse pg, DomaineSkiable d, double dureeMax) {
 List<Liaison> l = pg.getLiaisons();
        assertEquals("P8", l.get(0).getDepart().getId());
        Set<Liaison> deja = new HashSet<>();
 for (int i = 0; i < l.size(); i++) {
     assertTrue(l.get(i).estOuverte());
     assertTrue(deja.add(l.get(i)), "liaison reprise : " + l.get(i).getId());
     if (i > 0) {
  assertEquals(l.get(i - 1).getArrivee(), l.get(i).getDepart());
     }
 }
        assertTrue(pg.getDureeTotale() <= dureeMax);
    }
}
