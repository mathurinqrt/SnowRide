package snowride.modele;

/**
 * Construit en mémoire le « Domaine des Aiguilles » (domaine_exemple.txt),
 * pour tester le modèle sans passer par le chargeur de fichiers.
 * Les valeurs sont recopiées de donnees/domaine_exemple.txt.
 */
public class DomaineAiguilles {

    /**
     * Crée un nouveau domaine des Aiguilles, tout ouvert.
     * Chaque appel renvoie un domaine neuf : un test ne gêne pas les autres.
     *
     * @return le domaine construit
     */
    public static DomaineSkiable creer() {
        DomaineSkiable d = new DomaineSkiable("Domaine des Aiguilles");

        // points (sommets du graphe)
        Point p1 = new Point("P1", "Sommet de l'Aiguille", 2700, TypePoint.SOMMET);
        Point p2 = new Point("P2", "Col du Loup", 2350, TypePoint.COL);
        Point p3 = new Point("P3", "Crete des Lacs", 2400, TypePoint.SOMMET);
        Point p4 = new Point("P4", "Gare du Soleil", 1900, TypePoint.GARE_REMONTEE);
        Point p5 = new Point("P5", "Lac Blanc", 2000, TypePoint.GARE_REMONTEE);
        Point p6 = new Point("P6", "Plateau des Marmottes", 1600, TypePoint.GARE_REMONTEE);
        Point p7 = new Point("P7", "Bois Joli", 1400, TypePoint.GARE_REMONTEE);
        Point p8 = new Point("P8", "Bas de station", 1200, TypePoint.BAS_DE_STATION);
        d.ajouterPoint(p1);
        d.ajouterPoint(p2);
        d.ajouterPoint(p3);
        d.ajouterPoint(p4);
        d.ajouterPoint(p5);
        d.ajouterPoint(p6);
        d.ajouterPoint(p7);
        d.ajouterPoint(p8);

        // pistes (arcs qui descendent)
        d.ajouterLiaison(new Piste("PI1", "Le Mur", p1, p2, Niveau.NOIRE, 4, 1100, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI2", "Les Cretes", p1, p3, Niveau.ROUGE, 5, 1500, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI3", "La Combe", p2, p4, Niveau.BLEUE, 6, 1900, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI4", "Le Couloir", p2, p6, Niveau.ROUGE, 5, 1700, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI5", "Lac Blanc", p3, p5, Niveau.BLEUE, 4, 1200, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI6", "Le Ravin", p3, p7, Niveau.NOIRE, 6, 1900, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI7", "Les Pres", p4, p6, Niveau.VERTE, 7, 1500, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI8", "La Foret", p5, p7, Niveau.ROUGE, 5, 1600, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI9", "Le Retour", p6, p8, Niveau.BLEUE, 8, 2200, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI10", "Le Chemin", p7, p8, Niveau.VERTE, 9, 2000, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI11", "La Directe", p4, p8, Niveau.BLEUE, 6, 2100, Etat.OUVERTE));
        d.ajouterLiaison(new Piste("PI12", "Le Schuss", p4, p8, Niveau.ROUGE, 4, 1800, Etat.OUVERTE));

        // remontées (arcs qui montent)
        d.ajouterLiaison(new Remontee("R1", "Telecabine du Soleil", p8, p4, TypeRemontee.TELECABINE, 10, 1800, 2400, Etat.OUVERTE));
        d.ajouterLiaison(new Remontee("R2", "Telesiege de l'Aiguille", p4, p1, TypeRemontee.TELESIEGE, 8, 1500, 1800, Etat.OUVERTE));
        d.ajouterLiaison(new Remontee("R3", "Teleski du Loup", p6, p2, TypeRemontee.TELESKI, 9, 1100, 900, Etat.OUVERTE));
        d.ajouterLiaison(new Remontee("R4", "Telesiege des Lacs", p7, p3, TypeRemontee.TELESIEGE, 11, 2100, 2000, Etat.OUVERTE));
        d.ajouterLiaison(new Remontee("R5", "Teleski du Lac", p5, p3, TypeRemontee.TELESKI, 5, 700, 800, Etat.OUVERTE));
        d.ajouterLiaison(new Remontee("R6", "Teleski des Bois", p8, p7, TypeRemontee.TELESKI, 7, 1200, 1000, Etat.OUVERTE));

        // services (rattachés à un point, ce ne sont pas des sommets)
        p4.ajouterService(new Service("S1", "Refuge du Soleil", TypeService.SALLE_HORS_SAC));
        p5.ajouterService(new Service("S2", "Restaurant du Lac", TypeService.RESTAURANT));
        p6.ajouterService(new Service("S3", "Sanitaires des Marmottes", TypeService.SANITAIRES));

        // borne
        d.ajouterBorne(new Borne("B1", p8));

        return d;
    }
}
