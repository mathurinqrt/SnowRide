package snowride.application;

import snowride.modele.Chemin;
import snowride.modele.Liaison;

import java.util.List;
import java.util.Scanner;

/**
 * Vue de l'application (MVC) : tous les affichages et toutes les saisies passent par ici.
 * Une saisie invalide est redemandée ; aucune exception ne remonte vers l'utilisateur.
 */
public class VueConsole {

    /**
     * Lecteur du clavier.
     */
    private final Scanner scanner;

    /**
     * Crée la vue sur l'entrée standard.
     */
    public VueConsole() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Affiche le menu principal.
     */
    public void afficherMenuPrincipal() {
        System.out.println();
        System.out.println("===== MENU PRINCIPAL =====");
        System.out.println("1. Ouvrir une session usager");
        System.out.println("2. Ouvrir une session gestionnaire");
        System.out.println("3. Changer de session");
        System.out.println("4. Charger un autre fichier de domaine");
        System.out.println("0. Quitter");
    }

    /**
     * Affiche le menu d'une session.
     *
     * @param gestionnaire true pour le menu gestionnaire, false pour le menu usager
     */
    public void afficherMenu(boolean gestionnaire) {
        System.out.println();
        if (gestionnaire) {
            System.out.println("===== MENU GESTIONNAIRE =====");
            System.out.println("1. Informations du domaine");
            System.out.println("2. Ouvrir / fermer une piste ou une remontée");
            System.out.println("3. Simuler une fermeture (confirmer / annuler)");
            System.out.println("4. Mettre à jour un service");
            System.out.println("5. Analyse des capacités (flot, goulots, taux)");
            System.out.println("6. Modifier une capacité / doubler une remontée");
     System.out.println("7. Points trop éloignés d'un service (extension)");
            System.out.println("0. Retour");
        } else {
            System.out.println("===== MENU USAGER =====");
            System.out.println("1. Pistes et remontées disponibles");
            System.out.println("2. Rechercher un itinéraire");
            System.out.println("3. Rechercher un parcours de glisse");
            System.out.println("4. Définir mes critères");
     System.out.println("5. Service le plus proche : restaurant, poste de secours... (extension)");
            System.out.println("0. Retour");
        }
    }

    /**
     * Lit le numéro choisi dans un menu.
     *
     * @return le nombre saisi, ou -1 si la saisie n'est pas un nombre
     */
    public int lireChoix() {
        System.out.print("Votre choix : ");
        String ligne = lireLigne();
        try {
            return Integer.parseInt(ligne.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Pose une question et lit une ligne de texte.
     *
     * @param question le texte affiché avant la saisie
     * @return la ligne saisie, sans espaces au début et à la fin
     */
    public String lireTexte(String question) {
        System.out.print(question);
        return lireLigne().trim();
    }

    /**
     * Lit un entier entre deux bornes, en redemandant tant que la saisie est invalide.
     *
     * @param question le texte affiché avant la saisie
     * @param min      valeur minimale acceptée
     * @param max      valeur maximale acceptée
     * @return l'entier saisi
     */
    public int lireEntier(String question, int min, int max) {
        while (true) {
            String texte = lireTexte(question);
            try {
                int valeur = Integer.parseInt(texte);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
                afficherMessage("Valeur hors limites : entrez un nombre entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                afficherMessage("Saisie invalide : entrez un nombre entier.");
            }
        }
    }

    /**
     * Lit un nombre réel supérieur ou égal à un minimum, en redemandant tant que la saisie est invalide.
     * La virgule est acceptée comme séparateur décimal.
     *
     * @param question le texte affiché avant la saisie
     * @param min      valeur minimale acceptée
     * @return le nombre saisi
     */
    public double lireReel(String question, double min) {
        while (true) {
            String texte = lireTexte(question).replace(',', '.');
            try {
                double valeur = Double.parseDouble(texte);
                if (valeur >= min) {
                    return valeur;
                }
                afficherMessage("Valeur invalide : entrez un nombre supérieur ou égal à " + nombre(min) + ".");
            } catch (NumberFormatException e) {
                afficherMessage("Saisie invalide : entrez un nombre.");
            }
        }
    }

    /**
     * Pose une question fermée.
     *
     * @param question la question (sans le « (o/n) »)
     * @return true pour oui, false pour non
     */
    public boolean lireOuiNon(String question) {
        while (true) {
            String texte = lireTexte(question + " (o/n) : ").toLowerCase();
            if (texte.equals("o") || texte.equals("oui")) {
                return true;
            }
            if (texte.equals("n") || texte.equals("non")) {
                return false;
            }
            afficherMessage("Répondez par o ou n.");
        }
    }

    /**
     * Affiche un chemin étape par étape, puis ses totaux.
     * Exemple : « 1. R6 Téléski des Bois (Bas de station → Bois Joli) 7 min ».
     *
     * @param c le chemin à afficher
     */
    public void afficherChemin(Chemin c) {
        List<Liaison> liaisons = c.getLiaisons();
        for (int i = 0; i < liaisons.size(); i++) {
            Liaison l = liaisons.get(i);
            System.out.println((i + 1) + ". " + l.getId() + " " + l.getNom()
                    + " (" + l.getDepart().getNom() + " → " + l.getArrivee().getNom() + ") "
                    + nombre(l.getDuree()) + " min");
        }
        System.out.println("Total : " + nombre(c.getDureeTotale()) + " min, "
                + nombre(c.getLongueurTotale()) + " m, "
                + c.getNombreDescentes() + " descente(s)");
    }

    /**
     * Affiche un message sur une ligne.
     *
     * @param m le message
     */
    public void afficherMessage(String m) {
        System.out.println(m);
    }

    /**
     * Écrit un nombre sans « .0 » quand il est entier (22 au lieu de 22.0).
     *
     * @param x le nombre
     * @return le texte du nombre
     */
    public static String nombre(double x) {
        if (x == Math.floor(x) && !Double.isInfinite(x)) {
            return String.valueOf((long) x);
        }
        return String.format("%.1f", x);
    }

    /**
     * Lit une ligne au clavier. Si l'entrée est terminée, le programme s'arrête proprement.
     *
     * @return la ligne lue
     */
    private String lireLigne() {
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Fin de la saisie : au revoir.");
            System.exit(0);
        }
        return scanner.nextLine();
    }
}
