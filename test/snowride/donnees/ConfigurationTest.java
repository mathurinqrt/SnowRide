package snowride.donnees;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires de la classe {@link Configuration} (plan de tests : U12).
 * Les chemins partent de la racine du projet (dossier de travail par défaut d'IntelliJ).
 */
public class ConfigurationTest {

    /**
     * U12 : le bon mot de passe est accepté, les mauvais sont refusés.
     *
     * @throws Exception si config.txt ne peut pas être lu (le test échoue alors)
     */
    @Test
    public void u12MotDePasse() throws Exception {
        Configuration config = Configuration.charger("donnees/config.txt");

        assertTrue(config.verifierMotDePasse("SnowRide2026"));
        assertFalse(config.verifierMotDePasse("snowride2026"));
        assertFalse(config.verifierMotDePasse(""));
        assertFalse(config.verifierMotDePasse(null));
    }

    /**
     * U12 : fichier absent, exception avec un message explicite (pas de plantage).
     */
    @Test
    public void u12ConfigAbsente() {
        IOException e = assertThrows(IOException.class,
                () -> Configuration.charger("donnees/n_existe_pas.txt"));

        assertTrue(e.getMessage().contains("introuvable"));
    }
}
