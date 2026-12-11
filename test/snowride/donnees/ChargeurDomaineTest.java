package snowride.donnees;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Liaison;
import snowride.modele.Point;
import snowride.modele.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests du chargement et de la validation des fichiers
 * (plan de tests : D1 à D17, et L13).
 * Pour D6 à D17, chaque test écrit un petit domaine correct auquel on ajoute
 * une seule ligne fausse, dans un fichier temporaire.
 */
public class ChargeurDomaineTest {

    /**
     * Dossier temporaire créé par JUnit pour chaque test, puis supprimé.
     */
    @TempDir
    Path dossier;

    /**
     * Petit domaine correct qui sert de base aux tests d'erreur.
     */
    private static final String[] BASE = {
            "[DOMAINE]",
            "Domaine Test",
            "[POINTS]",
            "P1;Bas;1200;BAS_DE_STATION",
            "P2;Milieu;1800;GARE_REMONTEE",
            "P3;Haut;2400;SOMMET",
            "[PISTES]",
            "PI1;Correcte;P3;P1;ROUGE;8;2500;OUVERTE",
            "[REMONTEES]",
            "R1;Correcte;P1;P3;TELESIEGE;12;2200;1800;OUVERTE",
            "[SERVICES]",
            "S1;Restaurant;RESTAURANT;P2",
            "[BORNES]",
            "B1;P1"
    };

    // ---------- chargements corrects ----------

    /**
     * D1 : domaine_exemple, 8 points, 12 pistes, 6 remontées, 3 services, 1 borne.
     *
     * @throws Exception si le chargement échoue (le test échoue alors)
     */
    @Test
    public void d1ChargementCorrect() throws Exception {
        DomaineSkiable d = ChargeurDomaine.charger("donnees/domaine_exemple.txt");

        assertEquals("Domaine des Aiguilles", d.getNom());
        assertEquals(8, d.getPoints().size());
        assertEquals(12, d.getPistes().size());
        assertEquals(6, d.getRemontees().size());
        assertEquals(3, d.getServices().size());
        assertEquals(1, d.getBornes().size());
    }

    /**
     * D2 : domaine_grand, 22 points, 33 pistes, 20 remontées, 9 services, 3 bornes.
     *
     * @throws Exception si le chargement échoue (le test échoue alors)
     */
    @Test
    public void d2GrandDomaine() throws Exception {
        DomaineSkiable d = ChargeurDomaine.charger("donnees/domaine_grand.txt");

        assertEquals(22, d.getPoints().size());
        assertEquals(33, d.getPistes().size());
        assertEquals(20, d.getRemontees().size());
        assertEquals(9, d.getServices().size());
        assertEquals(3, d.getBornes().size());
    }

    /**
     * D3 : fichier introuvable, exception avec un message précis.
     */
    @Test
    public void d3FichierIntrouvable() {
        IOException e = assertThrows(IOException.class,
                () -> ChargeurDomaine.charger("donnees/n_existe_pas.txt"));

        assertTrue(e.getMessage().contains("introuvable"));
    }

    /**
     * D4 : fermer R1, sauvegarder, recharger : R1 est fermée et le reste est identique.
     *
     * @throws Exception si un chargement ou la sauvegarde échoue
     */
    @Test
    public void d4SauvegardePuisRechargement() throws Exception {
        DomaineSkiable avant = ChargeurDomaine.charger("donnees/domaine_exemple.txt");
        avant.changerEtat("R1", Etat.FERMEE);

        String copie = dossier.resolve("sauvegarde.txt").toString();
        ChargeurDomaine.sauvegarder(avant, copie);
        DomaineSkiable apres = ChargeurDomaine.charger(copie);

        assertEquals(Etat.FERMEE, apres.getLiaison("R1").getEtat());
        assertEquals(description(avant), description(apres));
    }

    /**
     * Complément de D4 : l'état fermé d'un service est sauvegardé puis relu (5e champ).
     *
     * @throws Exception si un chargement ou la sauvegarde échoue
     */
    @Test
    public void d4EtatServiceConserve() throws Exception {
        DomaineSkiable avant = ChargeurDomaine.charger("donnees/domaine_exemple.txt");
        avant.getPoint("P5").getServices().get(0).setOuvert(false);

        String copie = dossier.resolve("sauvegarde.txt").toString();
        ChargeurDomaine.sauvegarder(avant, copie);
        DomaineSkiable apres = ChargeurDomaine.charger(copie);

        assertFalse(apres.getPoint("P5").getServices().get(0).estOuvert());
    }

    /**
     * D5 : des lignes # et des lignes vides en plus ne changent rien au résultat.
     *
     * @throws Exception si un chargement ou l'écriture du fichier échoue
     */
    @Test
    public void d5CommentairesEtLignesVides() throws Exception {
        List<String> origine = Files.readAllLines(Paths.get("donnees/domaine_exemple.txt"), StandardCharsets.UTF_8);
        List<String> modifie = new ArrayList<>();
        for (String ligne : origine) {
            modifie.add("");
            modifie.add("   # commentaire ajouté");
            modifie.add(ligne);
        }
        Path fichier = dossier.resolve("commentaires.txt");
        Files.write(fichier, modifie, StandardCharsets.UTF_8);

        DomaineSkiable attendu = ChargeurDomaine.charger("donnees/domaine_exemple.txt");
        DomaineSkiable obtenu = ChargeurDomaine.charger(fichier.toString());

        assertEquals(description(attendu), description(obtenu));
    }

    // ---------- les 12 erreurs (D6 à D17) ----------

    /**
     * D6 / E1 : identifiant en double.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d6IdentifiantDouble() throws IOException {
        verifierErreur("[POINTS]", "P2;Doublon;1900;COL");
    }

    /**
     * D7 / E2 : altitude qui n'est pas un nombre.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d7ValeurNonNumerique() throws IOException {
        verifierErreur("[POINTS]", "P4;Col sans chiffre;deux mille;COL");
    }

    /**
     * D8 / E3 : type de point inconnu.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d8TypePointInconnu() throws IOException {
        verifierErreur("[POINTS]", "P5;Plage;1500;PLAGE");
    }

    /**
     * D9 / E4 : point d'arrivée inexistant.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d9PointInexistant() throws IOException {
        verifierErreur("[PISTES]", "PI2;Vers nulle part;P3;P9;BLEUE;6;1500;OUVERTE");
    }

    /**
     * D10 / E5 : piste qui monte.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d10PisteQuiMonte() throws IOException {
        verifierErreur("[PISTES]", "PI3;Piste montante;P1;P3;VERTE;10;2000;OUVERTE");
    }

    /**
     * D11 / E6 : niveau de piste inconnu.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d11NiveauInconnu() throws IOException {
        verifierErreur("[PISTES]", "PI4;Arc-en-ciel;P3;P2;VIOLETTE;5;1200;OUVERTE");
    }

    /**
     * D12 / E7 : champ manquant.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d12ChampManquant() throws IOException {
        verifierErreur("[PISTES]", "PI5;Incomplete;P2;P1;BLEUE;4;900");
    }

    /**
     * D13 / E8 : durée nulle.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d13DureeNulle() throws IOException {
        verifierErreur("[PISTES]", "PI6;Eclair;P2;P1;ROUGE;0;800;OUVERTE");
    }

    /**
     * D14 / E9 : remontée qui descend.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d14RemonteeQuiDescend() throws IOException {
        verifierErreur("[REMONTEES]", "R2;Remontee descendante;P3;P1;TELESKI;6;1000;900;OUVERTE");
    }

    /**
     * D15 / E10 : capacité négative.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d15CapaciteNegative() throws IOException {
        verifierErreur("[REMONTEES]", "R3;Capacite negative;P1;P2;TELESKI;5;700;-500;OUVERTE");
    }

    /**
     * D16 / E11 : état inconnu.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d16EtatInconnu() throws IOException {
        verifierErreur("[REMONTEES]", "R4;Etat bizarre;P2;P3;TELECABINE;8;1300;2000;EN_PANNE");
    }

    /**
     * D17 / E12 : borne sur un point inexistant.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void d17BornePointInexistant() throws IOException {
        verifierErreur("[BORNES]", "B2;P42");
    }

    // ---------- autres cas ----------

    /**
     * Le fichier fourni domaine_erreurs.txt est rejeté dès la 1re erreur (E1, ligne 15).
     */
    @Test
    public void fichierErreursRejete() {
        FormatFichierException e = assertThrows(FormatFichierException.class,
                () -> ChargeurDomaine.charger("donnees/domaine_erreurs.txt"));

        assertEquals(15, e.getLigne());
    }

    /**
     * L13 : fichier sans section [POINTS], exception explicite.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void l13SectionPointsAbsente() throws IOException {
        Path fichier = dossier.resolve("sans_points.txt");
        Files.write(fichier, List.of("[DOMAINE]", "Domaine sans points"), StandardCharsets.UTF_8);

        FormatFichierException e = assertThrows(FormatFichierException.class,
                () -> ChargeurDomaine.charger(fichier.toString()));

        assertTrue(e.getMessage().contains("[POINTS]"));
    }

    /**
     * L13 : fichier vide, exception explicite.
     *
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    @Test
    public void l13FichierVide() throws IOException {
        Path fichier = dossier.resolve("vide.txt");
        Files.write(fichier, new ArrayList<String>(), StandardCharsets.UTF_8);

        FormatFichierException e = assertThrows(FormatFichierException.class,
                () -> ChargeurDomaine.charger(fichier.toString()));

        assertTrue(e.getMessage().contains("vide"));
    }

    // ---------- outils ----------

    /**
     * Ajoute une ligne fausse à la fin d'une section du domaine BASE, puis vérifie
     * que le chargement lève l'exception avec le bon numéro de ligne.
     *
     * @param section     l'en-tête de la section (ex. "[PISTES]")
     * @param ligneFausse la ligne à ajouter
     * @throws IOException si le fichier temporaire ne peut pas être écrit
     */
    private void verifierErreur(String section, String ligneFausse) throws IOException {
        List<String> lignes = new ArrayList<>(List.of(BASE));

        // fin de la section : la prochaine ligne qui commence par '[' (ou la fin du fichier)
        int position = lignes.indexOf(section) + 1;
        while (position < lignes.size() && !lignes.get(position).startsWith("[")) {
            position++;
        }
        lignes.add(position, ligneFausse);
        int ligneAttendue = position + 1;

        Path fichier = dossier.resolve("erreur.txt");
        Files.write(fichier, lignes, StandardCharsets.UTF_8);

        FormatFichierException e = assertThrows(FormatFichierException.class,
                () -> ChargeurDomaine.charger(fichier.toString()));
        assertEquals(ligneAttendue, e.getLigne(), e.getMessage());
        assertTrue(e.getMessage().startsWith("Ligne " + ligneAttendue + " :"));
    }

    /**
     * Décrit tout le domaine dans un texte, pour comparer deux domaines facilement.
     *
     * @param d le domaine à décrire
     * @return la description complète (points, services, liaisons, bornes)
     */
    private static String description(DomaineSkiable d) {
        StringBuilder sb = new StringBuilder(d.getNom()).append('\n');
        for (Point p : d.getPoints()) {
            sb.append(p).append(' ').append(p.getType()).append('\n');
            for (Service s : p.getServices()) {
                sb.append("  ").append(s).append('\n');
            }
        }
        for (Liaison l : d.getLiaisons()) {
            sb.append(l).append(' ').append(l.getDuree()).append(' ').append(l.getLongueur())
                    .append(' ').append(l.getEtat()).append('\n');
        }
        sb.append(d.getBornes());
        return sb.toString();
    }
}
