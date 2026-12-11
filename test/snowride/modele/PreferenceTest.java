package snowride.modele;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires de la classe {@link Preference} (plan de tests : U9 et U10).
 */
public class PreferenceTest {

    /**
     * U9 : pistes noires exclues, PI1 (noire) refusée, PI3 (bleue) et R1 acceptées.
     */
    @Test
    public void u9NiveauExclu() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Preference pref = new Preference();
        pref.getNiveauxExclus().add(Niveau.NOIRE);

        assertFalse(pref.accepte(d.getLiaison("PI1")));
        assertTrue(pref.accepte(d.getLiaison("PI3")));
        assertTrue(pref.accepte(d.getLiaison("R1")));
    }

    /**
     * U10 : téléskis exclus, R3 (téléski) refusée, R1 (télécabine) acceptée.
     */
    @Test
    public void u10TypeExclu() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Preference pref = new Preference();
        pref.getTypesExclus().add(TypeRemontee.TELESKI);

        assertFalse(pref.accepte(d.getLiaison("R3")));
        assertTrue(pref.accepte(d.getLiaison("R1")));
    }

    /**
     * Complément : une préférence neuve n'exclut rien et optimise la durée.
     */
    @Test
    public void preferenceParDefaut() {
        DomaineSkiable d = DomaineAiguilles.creer();
        Preference pref = new Preference();

        for (Liaison l : d.getLiaisons()) {
            assertTrue(pref.accepte(l));
        }
        assertEquals(CritereOptimisation.DUREE, pref.getCritere());
    }

    /**
     * Complément : accepte() ne regarde pas l'état, une liaison fermée reste acceptée.
     */
    @Test
    public void accepteIgnoreEtat() {
        DomaineSkiable d = DomaineAiguilles.creer();
        d.changerEtat("R1", Etat.FERMEE);

        assertTrue(new Preference().accepte(d.getLiaison("R1")));
    }
}
