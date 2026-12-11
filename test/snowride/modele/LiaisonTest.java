package snowride.modele;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires de la classe {@link Liaison} (plan de tests : U2 et U3).
 */
public class LiaisonTest {

    /**
     * U2 : PI1 est ouverte, puis fermée.
     */
    @Test
    public void u2Etat() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Liaison pi1 = d.getLiaison("PI1");

        assertTrue(pi1.estOuverte());

        pi1.setEtat(Etat.FERMEE);
        assertFalse(pi1.estOuverte());
    }

    /**
     * U3 : le poids de PI1 (durée 4, longueur 1100) dépend du critère.
     */
    @Test
    public void u3PoidsSelonCritere() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Liaison pi1 = d.getLiaison("PI1");

        assertEquals(4, pi1.getPoids(CritereOptimisation.DUREE), 0.001);
        assertEquals(1100, pi1.getPoids(CritereOptimisation.LONGUEUR), 0.001);
        assertEquals(1, pi1.getPoids(CritereOptimisation.NOMBRE_DESCENTES), 0.001);
    }

    /**
     * Complément de U3 : une remontée ne compte pas comme une descente.
     */
    @Test
    public void u3RemonteeZeroDescente() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Liaison r1 = d.getLiaison("R1");

        assertEquals(0, r1.getPoids(CritereOptimisation.NOMBRE_DESCENTES), 0.001);
    }
}
