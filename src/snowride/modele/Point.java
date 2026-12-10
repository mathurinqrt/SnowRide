package snowride.modele;

import java.util.ArrayList;
import java.util.List;

// Point = sommet du graphe. Un point = zéro ou plusieurs services (restaurant, sanitaires...)

public class Point {

    //Identifiant unique du point
    private String id;

    //Nom du point
    private String nom;

    //Altitude en mètres
    private int altitude;

    //Type du point
    private TypePoint type;

    //Services installés sur ce point
    private List<Service> services;

    //Crée un point sans service
    public Point(String id, String nom, int altitude, TypePoint type) {
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.type = type;
        this.services = new ArrayList<>();
    }

    //Ajoute un service sur ce point
    public void ajouterService(Service s) {
        services.add(s);
    }

    //return l'identifiant du point
    public String getId() {
        return id;
    }

    //return le nom du point
    public String getNom() {
        return nom;
    }

    //return l'altitude en mètres
    public int getAltitude() {
        return altitude;
    }

    //return le type du point
    public TypePoint getType() {
        return type;
    }

    //return la liste des services de ce point
    public List<Service> getServices() {
        return services;
    }

    //return une description courte
    @Override
    public String toString() {
        return id + " " + nom + " (" + altitude + " m)";
    }
}
