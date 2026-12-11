package snowride.modele;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires de la classe {@link DomaineSkiable} (plan de tests : U4 à U8).
 */
public class DomaineSkiableTest {

    /**
     * U4 : P8 existe, P99 renvoie null sans exception.
     */
    @Test
    public void u4AccesParIdentifiant() {
        DomaineSkiable d = DomaineAiguilles.creer();

        Point p8 = d.getPoint("P8");
        assertNotNull(p8);
        assertEquals("Bas de station", p8.getNom());

        assertNull(d.getPoint("P99"));
    }

    /**
     * U5 : P4 a 4 liaisons sortantes, PI7, PI11, PI12 et R2, dans l'ordre du fichier.
     */
    @Test
    public void u5LiaisonsSortantes() {
        DomaineSkiable d = DomaineAiguilles.creer();

        List<Liaison> sortantes = d.getSortantes(d.getPoint("P4"));

        // on garde les identifiants pour comparer facilement
        List<String> ids = new ArrayList<>();
        for (Liaison l : sortantes) {
            ids.add(l.getId());
        }
        assertEquals(List.of("PI7", "PI11", "PI12", "R2"), ids);
    }

    /**
     * U6 : multigraphe, PI11 et PI12 vont toutes les deux de P4 à P8.
     */
    @Test
    public void u6Multigraphe() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Point p4 = d.getPoint("P4");
        Point p8 = d.getPoint("P8");

        List<Liaison> sortantes = d.getSortantes(p4);
        Liaison pi11 = d.getLiaison("PI11");
        Liaison pi12 = d.getLiaison("PI12");

        assertTrue(sortantes.contains(pi11));
        assertTrue(sortantes.contains(pi12));
        assertEquals(p8, pi11.getArrivee());
        assertEquals(p8, pi12.getArrivee());
    }

    /**
     * U7 : fermer R1 marche ; fermer R99 (inconnue) est refusé et ne modifie rien.
     */
    @Test
    public void u7ChangementEtat() {
        DomaineSkiable d = DomaineAiguilles.creer();

        assertTrue(d.changerEtat("R1", Etat.FERMEE));
        assertFalse(d.getLiaison("R1").estOuverte());

        assertFalse(d.changerEtat("R99", Etat.FERMEE));
        // les autres liaisons sont toujours ouvertes
        for (Liaison l : d.getLiaisons()) {
            if (!l.getId().equals("R1")) {
                assertTrue(l.estOuverte(), l.getId() + " ne devrait pas être fermée");
            }
        }
    }

    /**
     * U8 : fermer R1 deux fois, le second appel est refusé et l'état ne change pas.
     */
    @Test
    public void u8ChangementRedondant() {
        DomaineSkiable d = DomaineAiguilles.creer();

        assertTrue(d.changerEtat("R1", Etat.FERMEE));
        assertFalse(d.changerEtat("R1", Etat.FERMEE));
        assertEquals(Etat.FERMEE, d.getLiaison("R1").getEtat());
    }
}
