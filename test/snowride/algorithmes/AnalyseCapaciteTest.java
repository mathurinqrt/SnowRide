package snowride.algorithmes;

import org.junit.jupiter.api.Test;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de l'analyse des capacités (Edmonds-Karp, goulots, taux de charge) : A11 à A15.
 */
public class AnalyseCapaciteTest {

    /**
     * Part de skieurs pour un trajet sur domaine_exemple : 3000 / 56.
     */
    private static final double PAR_TRAJET = 3000.0 / 56;

    /**
     * A11 : flot de P8 vers P1 = 1800 skieurs/h, coupe minimale = R2.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a11FlotMax() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
 assertEquals(1800, AnalyseCapacite.flotMax(d, d.getPoint("P8"), d.getPoint("P1")));
        assertEquals(List.of("R2"), idsRemontees(AnalyseCapacite.goulots(d, d.getPoint("P8"), d.getPoint("P1"))));
    }

    /**
     * A12 : en doublant R2 (copie R2b), le flot passe à 2400 et le goulot se déplace sur R1.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a12ArcParallele() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Remontee r2 = (Remontee) d.getLiaison("R2");
 d.ajouterLiaison(new Remontee("R2b", r2.getNom() + " (bis)", r2.getDepart(), r2.getArrivee(),
  r2.getType(), r2.getDuree(), r2.getLongueur(), r2.getCapacite(), Etat.OUVERTE));
 assertEquals(2400, AnalyseCapacite.flotMax(d, d.getPoint("P8"), d.getPoint("P1")));
 assertEquals(List.of("R1"), idsRemontees(AnalyseCapacite.goulots(d, d.getPoint("P8"), d.getPoint("P1"))));
    }

    /**
     * A13 : taux de charge, R2 environ 48 % (16 trajets) et R5 environ 7 % (1 trajet).
     * Un écart de ±1 trajet est accepté (égalités de Dijkstra).
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a13TauxCharge() throws Exception {
 DomaineSkiable d = OutilsTest.exemple();
        Map<Remontee, Double> taux = AnalyseCapacite.tauxCharge(d);
 Remontee r2 = (Remontee) d.getLiaison("R2");
 Remontee r5 = (Remontee) d.getLiaison("R5");
 assertEquals(16 * PAR_TRAJET / 1800, taux.get(r2), PAR_TRAJET / 1800 + 1e-9);
 assertEquals(1 * PAR_TRAJET / 800, taux.get(r5), PAR_TRAJET / 800 + 1e-9);
        assertEquals(d.getRemontees().size(), taux.size());
    }

    /**
     * A14 : grand domaine, P1 vers P17 (Glacier) = 1200, goulot R14.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a14GrandGlacier() throws Exception {
        DomaineSkiable d = OutilsTest.grand();
 assertEquals(1200, AnalyseCapacite.flotMax(d, d.getPoint("P1"), d.getPoint("P17")));
 assertEquals(List.of("R14"), idsRemontees(AnalyseCapacite.goulots(d, d.getPoint("P1"), d.getPoint("P17"))));
    }

    /**
     * A15 : grand domaine, P1 vers P6 (Sommet du Grand Pic) = 1800, goulot R3.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void a15GrandPic() throws Exception {
 DomaineSkiable d = OutilsTest.grand();
        assertEquals(1800, AnalyseCapacite.flotMax(d, d.getPoint("P1"), d.getPoint("P6")));
 assertEquals(List.of("R3"), idsRemontees(AnalyseCapacite.goulots(d, d.getPoint("P1"), d.getPoint("P6"))));
    }

    /**
     * Flot illimité : si le puits est atteignable uniquement par des pistes, le flot vaut INFINI,
     * sans débordement d'entier (avant la correction, P4 vers P8 donnait un flot négatif),
     * et aucune remontée n'est un goulot.
     *
     * @throws Exception si le fichier ne peut pas être lu
     */
    @Test
    public void flotIllimiteParPistes() throws Exception {
        DomaineSkiable d = OutilsTest.exemple();
        // P1 -> P8 : 2 pistes au départ ; P4 -> P8 : 3 chemins par pistes (PI11, PI12, PI7 + PI9)
        assertEquals(AnalyseCapacite.INFINI, AnalyseCapacite.flotMax(d, d.getPoint("P1"), d.getPoint("P8")));
        assertEquals(AnalyseCapacite.INFINI, AnalyseCapacite.flotMax(d, d.getPoint("P4"), d.getPoint("P8")));
        assertEquals(List.of(), idsRemontees(AnalyseCapacite.goulots(d, d.getPoint("P4"), d.getPoint("P8"))));

        // aucun flot négatif, sur aucune paire des deux domaines
        for (DomaineSkiable g : List.of(OutilsTest.exemple(), OutilsTest.grand())) {
            for (Point s : g.getPoints()) {
                for (Point t : g.getPoints()) {
                    int flot = AnalyseCapacite.flotMax(g, s, t);
                    assertTrue(flot >= 0 && flot <= AnalyseCapacite.INFINI,
                            s.getId() + " -> " + t.getId() + " : " + flot);
                }
            }
        }
    }

    /**
     * Donne les identifiants d'une liste de remontées.
     *
     * @param remontees les remontées
     * @return leurs identifiants, dans le même ordre
     */
    private List<String> idsRemontees(List<Remontee> remontees) {
 List<String> ids = new ArrayList<>();
 for (Remontee r : remontees) {
     ids.add(r.getId());
 }
        return ids;
    }
}
