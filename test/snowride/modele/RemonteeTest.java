package snowride.modele;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests unitaires de la classe {@link Remontee} (plan de tests : U13).
 */
public class RemonteeTest {

    /**
     * U13 : R1 a une capacité de 2400, puis 3000 après setCapacite(3000).
     */
    @Test
    public void u13Capacite() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Remontee r1 = (Remontee) d.getLiaison("R1");

        assertEquals(2400, r1.getCapacite());

        r1.setCapacite(3000);
        assertEquals(3000, r1.getCapacite());
    }
}
