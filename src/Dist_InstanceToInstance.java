package src;
import java.util.*;

/**
 * Classe pour calculer la distance euclidienne entre une instance
 * et toutes les instances du corpus, puis retourner les distances triées
 */
public class Dist_InstanceToInstance {
    
    /**
     * Classe interne pour stocker une instance avec sa distance
     */
    public static class DistanceInstance implements Comparable<DistanceInstance> {
        public Instance instance;
        public double distance;
        
        /**
         * Constructeur
         * @param instance L'instance
         * @param distance La distance à l'instance test
         */
        public DistanceInstance(Instance instance, double distance) {
            this.instance = instance;
            this.distance = distance;
        }
        
        /**
         * Comparaison pour le tri (ordre croissant des distances)
         */
        @Override
        public int compareTo(DistanceInstance autre) {
            return Double.compare(this.distance, autre.distance);
        }
    }
    
    /**
     * Calcule la distance euclidienne entre deux vecteurs d'attributs
     * 
     * @param attributs1 Premier vecteur
     * @param attributs2 Deuxième vecteur
     * @return La distance euclidienne
     */
    public static double calculerDistanceEuclidienne(double[] attributs1, double[] attributs2) {
        if (attributs1.length != attributs2.length) {
            throw new IllegalArgumentException("Les vecteurs doivent avoir la même dimension");
        }
        
        double sommeCarres = 0.0;
        for (int i = 0; i < attributs1.length; i++) {
            double difference = attributs1[i] - attributs2[i];
            sommeCarres += difference * difference;
        }
        
        return Math.sqrt(sommeCarres);
    }
    
    /**
     * Calcule les distances entre une instance test et toutes les instances du corpus
     * Retourne une liste triée par distances croissantes
     * 
     * @param instanceTest L'instance à classifier
     * @param corpus La liste de toutes les instances d'entraînement
     * @return Liste triée des distances et instances associées
     */
    public static List<DistanceInstance> calculerDistances(Instance instanceTest, List<Instance> corpus) {
        List<DistanceInstance> distances = new ArrayList<>();
        
        // Calculer la distance entre l'instance test et chaque instance du corpus
        for (Instance instance : corpus) {
            double distance = calculerDistanceEuclidienne(
                instanceTest.getAttributs(), 
                instance.getAttributs()
            );
            distances.add(new DistanceInstance(instance, distance));
        }
        
        // Trier par distances croissantes
        Collections.sort(distances);
        
        return distances;
    }
}
