package snowride.modele;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests unitaires de la classe {@link Chemin} (plan de tests : U11).
 */
public class CheminTest {

    /**
     * U11 : l'itinéraire [R6, R4, PI5] fait 22 min, 4500 m et une descente.
     */
    @Test
    public void u11Totaux() {
        DomaineSkiable d = DomaineAiguilles.creer();
        List<Liaison> liste = new ArrayList<>();
        liste.add(d.getLiaison("R6"));
        liste.add(d.getLiaison("R4"));
        liste.add(d.getLiaison("PI5"));

        Itineraire it = new Itineraire(liste);

        assertEquals(22, it.getDureeTotale(), 0.001);
        assertEquals(4500, it.getLongueurTotale(), 0.001);
        assertEquals(1, it.getNombreDescentes());
    }

    /**
     * Complément : le chemin garde sa propre copie de la liste.
     * Modifier la liste après coup ne change pas le chemin.
     */
    @Test
    public void copieDeLaListe() {
        DomaineSkiable d = DomaineAiguilles.creer();
        List<Liaison> liste = new ArrayList<>();
        liste.add(d.getLiaison("R1"));
        liste.add(d.getLiaison("PI12"));

        ParcoursGlisse parcours = new ParcoursGlisse(liste, true);
        liste.clear();

        assertEquals(2, parcours.getLiaisons().size());
        assertEquals(14, parcours.getDureeTotale(), 0.001);
    }
}
