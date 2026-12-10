package snowride.modele;

// Critère que l'on cherche à minimiser lors d'une recherche de chemin
// Durée totale en minutes (critère par défaut)
// La longueur totale en mètres
// Le nombre de pistes empruntées

public enum CritereOptimisation {
    DUREE,
    LONGUEUR,
    NOMBRE_DESCENTES
}
