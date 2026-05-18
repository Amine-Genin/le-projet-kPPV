package src;
import java.util.Comparator;

/**
 * Classe Comparateur pour trier les instances par distance
 * Implémente Comparator pour être utilisée avec Collections.sort()
 * 
 * Permet de trier les DistanceInstance du plus petit au plus grand
 * (distances croissantes)
 */
public class DistanceComparator implements Comparator<Dist_InstanceToInstance.DistanceInstance> {
    
    /**
     * Compare deux DistanceInstance en fonction de leurs distances
     * 
     * @param dist1 Première instance avec distance
     * @param dist2 Deuxième instance avec distance
     * @return Valeur négative si dist1 < dist2
     *         Valeur zéro si dist1 == dist2
     *         Valeur positive si dist1 > dist2
     */
    @Override
    public int compare(Dist_InstanceToInstance.DistanceInstance dist1, 
                       Dist_InstanceToInstance.DistanceInstance dist2) {
        // Comparer les distances en ordre croissant (du plus petit au plus grand)
        return Double.compare(dist1.distance, dist2.distance);
    }
    
    /**
     * Trie une liste de DistanceInstance en ordre croissant
     * 
     * Méthode utilitaire pour faciliter le tri
     * 
     * @param distances Liste des distances à trier
     * @return Liste triée (modifiée sur place)
     */
    public static java.util.List<Dist_InstanceToInstance.DistanceInstance> trier(
            java.util.List<Dist_InstanceToInstance.DistanceInstance> distances) {
        // Utiliser ce comparateur pour trier
        java.util.Collections.sort(distances, new DistanceComparator());
        return distances;
    }
}
