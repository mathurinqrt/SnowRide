package snowride.modele;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires de la classe {@link Point} (plan de tests : U1).
 */
public class PointTest {

    /**
     * U1 : après ajout du service S1 sur P4, P4 contient S1.
     */
    @Test
    public void u1AjoutService() {
        Point p4 = new Point("P4", "Gare du Soleil", 1900, TypePoint.GARE_REMONTEE);
        Service s1 = new Service("S1", "Refuge du Soleil", TypeService.SALLE_HORS_SAC);

        p4.ajouterService(s1);

        assertTrue(p4.getServices().contains(s1));
        assertEquals(1, p4.getServices().size());
    }
}
