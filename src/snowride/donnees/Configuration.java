package snowride.donnees;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Configuration de l'application, lue dans config.txt.
 * Format cle=valeur, les lignes qui commencent par # sont des commentaires.
 * Seule clé utilisée : motDePasse (mot de passe unique du gestionnaire).
 */
public class Configuration {

    /**
     * Mot de passe du gestionnaire.
     */
    private String motDePasse;

    /**
     * Crée une configuration avec un mot de passe donné.
     *
     * @param motDePasse le mot de passe du gestionnaire
     */
    public Configuration(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    /**
     * Lit le fichier de configuration.
     *
     * @param chemin chemin du fichier (ex. "donnees/config.txt")
     * @return la configuration lue
     * @throws IOException            si le fichier est absent ou illisible (message clair)
     * @throws FormatFichierException si une ligne est mal écrite ou si motDePasse manque
     */
    public static Configuration charger(String chemin) throws IOException, FormatFichierException {
        Path fichier = Paths.get(chemin);
        if (!Files.exists(fichier)) {
            throw new FileNotFoundException("Fichier de configuration introuvable : " + chemin);
        }
        List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);

        String mdp = null;
        for (int i = 0; i < lignes.size(); i++) {
            String ligne = enleverBom(lignes.get(i)).trim();
            // on saute les lignes vides et les commentaires
            if (ligne.isEmpty() || ligne.startsWith("#")) {
                continue;
            }
            int egal = ligne.indexOf('=');
            if (egal == -1) {
                throw new FormatFichierException(i + 1, "ligne sans '=' : " + ligne);
            }
            String cle = ligne.substring(0, egal).trim();
            String valeur = ligne.substring(egal + 1).trim();
            // les autres clés sont ignorées
            if (cle.equals("motDePasse")) {
                mdp = valeur;
            }
        }

        if (mdp == null || mdp.isEmpty()) {
            throw new FormatFichierException(0, "Clé motDePasse absente ou vide dans " + chemin);
        }
        return new Configuration(mdp);
    }

    /**
     * Compare exactement le mot de passe saisi avec celui de la configuration.
     *
     * @param mdp le mot de passe saisi
     * @return true si c'est le bon mot de passe
     */
    public boolean verifierMotDePasse(String mdp) {
        return motDePasse.equals(mdp);
    }

    /**
     * Enlève le caractère invisible (BOM) que certains éditeurs Windows
     * mettent au début d'un fichier.
     *
     * @param ligne la ligne lue
     * @return la ligne sans BOM
     */
    private static String enleverBom(String ligne) {
        if (ligne.startsWith("\uFEFF")) {
            return ligne.substring(1);
        }
        return ligne;
    }
}
