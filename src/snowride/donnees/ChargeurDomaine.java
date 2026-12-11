package snowride.donnees;

import snowride.modele.Borne;
import snowride.modele.DomaineSkiable;
import snowride.modele.Etat;
import snowride.modele.Niveau;
import snowride.modele.Piste;
import snowride.modele.Point;
import snowride.modele.Remontee;
import snowride.modele.Service;
import snowride.modele.TypePoint;
import snowride.modele.TypeRemontee;
import snowride.modele.TypeService;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lecture et écriture d'un fichier de domaine skiable (format du rendu 3).
 * <ul>
 *   <li>sections dans l'ordre : [DOMAINE] [POINTS] [PISTES] [REMONTEES] [SERVICES] [BORNES] ;</li>
 *   <li>champs séparés par ';', lignes # = commentaires, lignes vides ignorées ;</li>
 *   <li>au premier problème, on lève une {@link FormatFichierException}
 *       et le domaine n'est pas chargé.</li>
 * </ul>
 */
public class ChargeurDomaine {

    /**
     * Noms des sections, dans l'ordre imposé par le format.
     */
    private static final String[] SECTIONS = {"DOMAINE", "POINTS", "PISTES", "REMONTEES", "SERVICES", "BORNES"};

    /**
     * Aucune section lue pour l'instant (ou section inconnue).
     */
    private static final int AUCUNE = -1;
    /**
     * Indice de la section [DOMAINE] dans SECTIONS.
     */
    private static final int DOMAINE = 0;
    /**
     * Indice de la section [POINTS] dans SECTIONS.
     */
    private static final int POINTS = 1;
    /**
     * Indice de la section [PISTES] dans SECTIONS.
     */
    private static final int PISTES = 2;
    /**
     * Indice de la section [REMONTEES] dans SECTIONS.
     */
    private static final int REMONTEES = 3;
    /**
     * Indice de la section [SERVICES] dans SECTIONS.
     */
    private static final int SERVICES = 4;

    /**
     * Constructeur privé : la classe ne contient que des méthodes static.
     */
    private ChargeurDomaine() {
    }

    /**
     * Charge un domaine depuis un fichier texte.
     *
     * @param chemin chemin du fichier (ex. "donnees/domaine_exemple.txt")
     * @return le domaine chargé
     * @throws IOException            si le fichier est introuvable ou illisible
     * @throws FormatFichierException à la première donnée incorrecte (avec le numéro de ligne)
     */
    public static DomaineSkiable charger(String chemin) throws IOException, FormatFichierException {
        Path fichier = Paths.get(chemin);
        if (!Files.exists(fichier)) {
            throw new FileNotFoundException("Fichier introuvable : " + chemin);
        }
        List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);

        DomaineSkiable domaine = null;
        int section = AUCUNE;
        boolean sectionPointsVue = false;
        boolean fichierVide = true;
        // tous les identifiants déjà lus (points, liaisons, services, bornes)
        Set<String> identifiants = new HashSet<>();

        for (int i = 0; i < lignes.size(); i++) {
            int numero = i + 1;
            String ligne = enleverBom(lignes.get(i)).trim();

            // on saute les lignes vides et les commentaires
            if (ligne.isEmpty() || ligne.startsWith("#")) {
                continue;
            }
            fichierVide = false;

            // début d'une nouvelle section
            if (ligne.startsWith("[")) {
                int nouvelle = indiceSection(ligne);
                if (nouvelle == AUCUNE) {
                    throw new FormatFichierException(numero, "section inconnue : " + ligne);
                }
                if (nouvelle <= section) {
                    throw new FormatFichierException(numero, "section en double ou dans le mauvais ordre : " + ligne);
                }
                if (nouvelle > DOMAINE && domaine == null) {
                    throw new FormatFichierException(numero, "le nom du domaine manque (section [DOMAINE] absente ou vide)");
                }
                if (nouvelle == POINTS) {
                    sectionPointsVue = true;
                }
                section = nouvelle;
                continue;
            }

            // ligne de données : on découpe et on enlève les espaces autour des champs
            String[] champs = ligne.split(";", -1);
            for (int c = 0; c < champs.length; c++) {
                champs[c] = champs[c].trim();
            }

            if (section == AUCUNE) {
                throw new FormatFichierException(numero, "ligne en dehors de toute section : " + ligne);
            } else if (section == DOMAINE) {
                if (domaine != null) {
                    throw new FormatFichierException(numero, "un seul nom de domaine est attendu");
                }
                domaine = new DomaineSkiable(ligne);
            } else if (section == POINTS) {
                lirePoint(domaine, champs, numero, identifiants);
            } else if (section == PISTES) {
                lirePiste(domaine, champs, numero, identifiants);
            } else if (section == REMONTEES) {
                lireRemontee(domaine, champs, numero, identifiants);
            } else if (section == SERVICES) {
                lireService(domaine, champs, numero, identifiants);
            } else {
                lireBorne(domaine, champs, numero, identifiants);
            }
        }

        // vérifications sur le fichier entier
        if (fichierVide) {
            throw new FormatFichierException(0, "Fichier vide : " + chemin);
        }
        if (domaine == null) {
            throw new FormatFichierException(0, "Section [DOMAINE] absente ou sans nom");
        }
        if (!sectionPointsVue) {
            throw new FormatFichierException(0, "Section [POINTS] absente");
        }
        return domaine;
    }

    /**
     * Réécrit le fichier du domaine au même format, avec les états à jour.
     * Les commentaires d'origine sont perdus : on écrit une ligne d'en-tête par section.
     * Les services ont toujours leur 5e champ (OUVERT ou FERME).
     *
     * @param d      le domaine à sauvegarder
     * @param chemin chemin du fichier à écrire
     * @throws IOException si l'écriture échoue
     */
    public static void sauvegarder(DomaineSkiable d, String chemin) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add("# SnowRide - fichier sauvegardé par l'application");

        lignes.add("[DOMAINE]");
        lignes.add("# nom");
        lignes.add(d.getNom());

        lignes.add("[POINTS]");
        lignes.add("# id;nom;altitude;type");
        for (Point p : d.getPoints()) {
            lignes.add(p.getId() + ";" + p.getNom() + ";" + p.getAltitude() + ";" + p.getType());
        }

        lignes.add("[PISTES]");
        lignes.add("# id;nom;depart;arrivee;niveau;duree;longueur;etat");
        for (Piste pi : d.getPistes()) {
            lignes.add(pi.getId() + ";" + pi.getNom() + ";" + pi.getDepart().getId() + ";"
                    + pi.getArrivee().getId() + ";" + pi.getNiveau() + ";" + nombre(pi.getDuree()) + ";"
                    + nombre(pi.getLongueur()) + ";" + pi.getEtat());
        }

        lignes.add("[REMONTEES]");
        lignes.add("# id;nom;depart;arrivee;type;duree;longueur;capacite;etat");
        for (Remontee r : d.getRemontees()) {
            lignes.add(r.getId() + ";" + r.getNom() + ";" + r.getDepart().getId() + ";"
                    + r.getArrivee().getId() + ";" + r.getType() + ";" + nombre(r.getDuree()) + ";"
                    + nombre(r.getLongueur()) + ";" + r.getCapacite() + ";" + r.getEtat());
        }

        lignes.add("[SERVICES]");
        lignes.add("# id;nom;type;point;etat");
        // un service ne connaît pas son point : on passe par les points
        for (Point p : d.getPoints()) {
            for (Service s : p.getServices()) {
                lignes.add(s.getId() + ";" + s.getNom() + ";" + s.getType() + ";" + p.getId() + ";"
                        + etatService(s));
            }
        }

        lignes.add("[BORNES]");
        lignes.add("# id;point");
        for (Borne b : d.getBornes()) {
            lignes.add(b.getId() + ";" + b.getEmplacement().getId());
        }

        Files.write(Paths.get(chemin), lignes, StandardCharsets.UTF_8);
    }

    // ---------- lecture de chaque type de ligne ----------

    /**
     * Lit une ligne de [POINTS] : id;nom;altitude;type.
     *
     * @param d      le domaine en cours de construction
     * @param champs les champs de la ligne
     * @param numero numéro de la ligne
     * @param ids    identifiants déjà utilisés
     * @throws FormatFichierException si la ligne est incorrecte
     */
    private static void lirePoint(DomaineSkiable d, String[] champs, int numero, Set<String> ids)
            throws FormatFichierException {
        verifierNombreChamps(champs, 4, numero);
        verifierIdentifiant(champs[0], ids, numero);
        int altitude = lireEntier(champs[2], "l'altitude", numero);
        TypePoint type = lireTypePoint(champs[3], numero);
        d.ajouterPoint(new Point(champs[0], champs[1], altitude, type));
    }

    /**
     * Lit une ligne de [PISTES] : id;nom;depart;arrivee;niveau;duree;longueur;etat.
     * Vérifie aussi que la piste descend.
     *
     * @param d      le domaine en cours de construction
     * @param champs les champs de la ligne
     * @param numero numéro de la ligne
     * @param ids    identifiants déjà utilisés
     * @throws FormatFichierException si la ligne est incorrecte
     */
    private static void lirePiste(DomaineSkiable d, String[] champs, int numero, Set<String> ids)
            throws FormatFichierException {
        verifierNombreChamps(champs, 8, numero);
        verifierIdentifiant(champs[0], ids, numero);
        Point depart = lirePointExistant(d, champs[2], numero);
        Point arrivee = lirePointExistant(d, champs[3], numero);
        Niveau niveau = lireNiveau(champs[4], numero);
        double duree = lireDecimalPositif(champs[5], "la durée", numero);
        double longueur = lireDecimalPositif(champs[6], "la longueur", numero);
        Etat etat = lireEtat(champs[7], numero);

        // une piste doit descendre
        if (depart.getAltitude() <= arrivee.getAltitude()) {
            throw new FormatFichierException(numero, "la piste " + champs[0] + " ne descend pas ("
                    + depart.getAltitude() + " m -> " + arrivee.getAltitude() + " m)");
        }
        d.ajouterLiaison(new Piste(champs[0], champs[1], depart, arrivee, niveau, duree, longueur, etat));
    }

    /**
     * Lit une ligne de [REMONTEES] : id;nom;depart;arrivee;type;duree;longueur;capacite;etat.
     * Vérifie aussi que la remontée monte et que sa capacité est positive.
     *
     * @param d      le domaine en cours de construction
     * @param champs les champs de la ligne
     * @param numero numéro de la ligne
     * @param ids    identifiants déjà utilisés
     * @throws FormatFichierException si la ligne est incorrecte
     */
    private static void lireRemontee(DomaineSkiable d, String[] champs, int numero, Set<String> ids)
            throws FormatFichierException {
        verifierNombreChamps(champs, 9, numero);
        verifierIdentifiant(champs[0], ids, numero);
        Point depart = lirePointExistant(d, champs[2], numero);
        Point arrivee = lirePointExistant(d, champs[3], numero);
        TypeRemontee type = lireTypeRemontee(champs[4], numero);
        double duree = lireDecimalPositif(champs[5], "la durée", numero);
        double longueur = lireDecimalPositif(champs[6], "la longueur", numero);
        int capacite = lireEntier(champs[7], "la capacité", numero);
        if (capacite <= 0) {
            throw new FormatFichierException(numero, "la capacité doit être positive : " + capacite);
        }
        Etat etat = lireEtat(champs[8], numero);

        // une remontée doit monter
        if (depart.getAltitude() >= arrivee.getAltitude()) {
            throw new FormatFichierException(numero, "la remontée " + champs[0] + " ne monte pas ("
                    + depart.getAltitude() + " m -> " + arrivee.getAltitude() + " m)");
        }
        d.ajouterLiaison(new Remontee(champs[0], champs[1], depart, arrivee, type, duree, longueur, capacite, etat));
    }

    /**
     * Lit une ligne de [SERVICES] : id;nom;type;point, avec un 5e champ facultatif
     * OUVERT ou FERME. Sans 5e champ, le service est ouvert.
     *
     * @param d      le domaine en cours de construction
     * @param champs les champs de la ligne
     * @param numero numéro de la ligne
     * @param ids    identifiants déjà utilisés
     * @throws FormatFichierException si la ligne est incorrecte
     */
    private static void lireService(DomaineSkiable d, String[] champs, int numero, Set<String> ids)
            throws FormatFichierException {
        if (champs.length != 4 && champs.length != 5) {
            throw new FormatFichierException(numero, "4 ou 5 champs attendus, " + champs.length + " trouvés");
        }
        verifierIdentifiant(champs[0], ids, numero);
        TypeService type = lireTypeService(champs[2], numero);
        Point point = lirePointExistant(d, champs[3], numero);

        boolean ouvert = true;
        if (champs.length == 5) {
            if (champs[4].equals("OUVERT")) {
                ouvert = true;
            } else if (champs[4].equals("FERME")) {
                ouvert = false;
            } else {
                throw new FormatFichierException(numero, "état de service inconnu : " + champs[4]
                        + " (OUVERT ou FERME attendu)");
            }
        }
        point.ajouterService(new Service(champs[0], champs[1], type, ouvert));
    }

    /**
     * Lit une ligne de [BORNES] : id;point.
     *
     * @param d      le domaine en cours de construction
     * @param champs les champs de la ligne
     * @param numero numéro de la ligne
     * @param ids    identifiants déjà utilisés
     * @throws FormatFichierException si la ligne est incorrecte
     */
    private static void lireBorne(DomaineSkiable d, String[] champs, int numero, Set<String> ids)
            throws FormatFichierException {
        verifierNombreChamps(champs, 2, numero);
        verifierIdentifiant(champs[0], ids, numero);
        Point point = lirePointExistant(d, champs[1], numero);
        d.ajouterBorne(new Borne(champs[0], point));
    }

    // ---------- vérifications communes ----------

    /**
     * Vérifie le nombre de champs de la ligne.
     *
     * @param champs  les champs de la ligne
     * @param attendu nombre de champs attendu
     * @param numero  numéro de la ligne
     * @throws FormatFichierException si le nombre est différent
     */
    private static void verifierNombreChamps(String[] champs, int attendu, int numero)
            throws FormatFichierException {
        if (champs.length != attendu) {
            throw new FormatFichierException(numero, attendu + " champs attendus, " + champs.length + " trouvés");
        }
    }

    /**
     * Vérifie que l'identifiant n'est pas vide et n'a pas déjà été utilisé, puis le retient.
     *
     * @param id     l'identifiant lu
     * @param ids    identifiants déjà utilisés
     * @param numero numéro de la ligne
     * @throws FormatFichierException si l'identifiant est vide ou en double
     */
    private static void verifierIdentifiant(String id, Set<String> ids, int numero)
            throws FormatFichierException {
        if (id.isEmpty()) {
            throw new FormatFichierException(numero, "identifiant vide");
        }
        if (ids.contains(id)) {
            throw new FormatFichierException(numero, "identifiant déjà utilisé : " + id);
        }
        ids.add(id);
    }

    /**
     * Cherche un point qui doit déjà exister.
     *
     * @param d      le domaine en cours de construction
     * @param id     identifiant du point
     * @param numero numéro de la ligne
     * @return le point demandé
     * @throws FormatFichierException si le point n'existe pas
     */
    private static Point lirePointExistant(DomaineSkiable d, String id, int numero)
            throws FormatFichierException {
        Point p = d.getPoint(id);
        if (p == null) {
            throw new FormatFichierException(numero, "point inexistant : " + id);
        }
        return p;
    }

    /**
     * Lit un nombre entier.
     *
     * @param texte  le texte à lire
     * @param quoi   ce que représente le nombre (pour le message)
     * @param numero numéro de la ligne
     * @return l'entier lu
     * @throws FormatFichierException si le texte n'est pas un nombre
     */
    private static int lireEntier(String texte, String quoi, int numero) throws FormatFichierException {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(numero, "valeur non numérique pour " + quoi + " : \"" + texte + "\"");
        }
    }

    /**
     * Lit un nombre décimal strictement positif (durée, longueur).
     *
     * @param texte  le texte à lire
     * @param quoi   ce que représente le nombre (pour le message)
     * @param numero numéro de la ligne
     * @return le nombre lu
     * @throws FormatFichierException si le texte n'est pas un nombre ou si le nombre est nul ou négatif
     */
    private static double lireDecimalPositif(String texte, String quoi, int numero)
            throws FormatFichierException {
        double valeur;
        try {
            valeur = Double.parseDouble(texte);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(numero, "valeur non numérique pour " + quoi + " : \"" + texte + "\"");
        }
        if (valeur <= 0) {
            throw new FormatFichierException(numero, quoi + " doit être strictement positive : " + texte);
        }
        return valeur;
    }

    // ---------- lecture des énumérations ----------
    // valueOf lève une IllegalArgumentException si le texte ne correspond à aucune valeur

    /**
     * Lit un type de point.
     *
     * @param texte  le texte à lire
     * @param numero numéro de la ligne
     * @return le type lu
     * @throws FormatFichierException si le type est inconnu
     */
    private static TypePoint lireTypePoint(String texte, int numero) throws FormatFichierException {
        try {
            return TypePoint.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(numero, "type de point inconnu : " + texte);
        }
    }

    /**
     * Lit un niveau de piste.
     *
     * @param texte  le texte à lire
     * @param numero numéro de la ligne
     * @return le niveau lu
     * @throws FormatFichierException si le niveau est inconnu
     */
    private static Niveau lireNiveau(String texte, int numero) throws FormatFichierException {
        try {
            return Niveau.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(numero, "niveau de piste inconnu : " + texte);
        }
    }

    /**
     * Lit un type de remontée.
     *
     * @param texte  le texte à lire
     * @param numero numéro de la ligne
     * @return le type lu
     * @throws FormatFichierException si le type est inconnu
     */
    private static TypeRemontee lireTypeRemontee(String texte, int numero) throws FormatFichierException {
        try {
            return TypeRemontee.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(numero, "type de remontée inconnu : " + texte);
        }
    }

    /**
     * Lit un type de service.
     *
     * @param texte  le texte à lire
     * @param numero numéro de la ligne
     * @return le type lu
     * @throws FormatFichierException si le type est inconnu
     */
    private static TypeService lireTypeService(String texte, int numero) throws FormatFichierException {
        try {
            return TypeService.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(numero, "type de service inconnu : " + texte);
        }
    }

    /**
     * Lit l'état d'une liaison.
     *
     * @param texte  le texte à lire
     * @param numero numéro de la ligne
     * @return l'état lu (OUVERTE ou FERMEE)
     * @throws FormatFichierException si l'état est inconnu
     */
    private static Etat lireEtat(String texte, int numero) throws FormatFichierException {
        try {
            return Etat.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(numero, "état inconnu : " + texte);
        }
    }

    // ---------- petits outils ----------

    /**
     * Cherche le numéro d'une section à partir de son en-tête.
     *
     * @param ligne la ligne d'en-tête (ex. "[POINTS]")
     * @return l'indice de la section dans SECTIONS, ou AUCUNE si elle est inconnue
     */
    private static int indiceSection(String ligne) {
        for (int i = 0; i < SECTIONS.length; i++) {
            if (ligne.equals("[" + SECTIONS[i] + "]")) {
                return i;
            }
        }
        return AUCUNE;
    }

    /**
     * Écrit un nombre sans ".0" s'il est entier, pour garder le format d'origine.
     *
     * @param x le nombre
     * @return le texte du nombre (4.0 donne "4")
     */
    private static String nombre(double x) {
        if (x == Math.rint(x)) {
            return String.valueOf((long) x);
        }
        return String.valueOf(x);
    }

    /**
     * Donne l'état d'un service au format du fichier.
     *
     * @param s le service
     * @return "OUVERT" ou "FERME"
     */
    private static String etatService(Service s) {
        if (s.estOuvert()) {
            return "OUVERT";
        }
        return "FERME";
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
