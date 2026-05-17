package src;
import java.util.*;

/**
 * Classe responsable de la classification d'une instance
 * en utilisant le vote majoritaire des k plus proches voisins
 */
public class ClasseInstance {
    
    /**
     * Détermine la classe d'une instance en utilisant le vote majoritaire
     * des k plus proches voisins
     * 
     * @param k Nombre de plus proches voisins à considérer
     * @param distancesTriees Liste triée des distances et instances
     * @return La classe prédite par le vote majoritaire
     */
    public static String determinerClasse(int k, List<Dist_InstanceToInstance.DistanceInstance> distancesTriees) {
        if (k <= 0 || k > distancesTriees.size()) {
            throw new IllegalArgumentException("k doit être entre 1 et " + distancesTriees.size());
        }
        
        // Compter les votes pour chaque classe parmi les k plus proches voisins
        Map<String, Integer> votes = new HashMap<>();
        
        for (int i = 0; i < k; i++) {
            String classe = distancesTriees.get(i).instance.getValeurClasse();
            votes.put(classe, votes.getOrDefault(classe, 0) + 1);
        }
        
        // Trouver la classe avec le plus de votes
        String classeMajoritaire = null;
        int maxVotes = 0;
        
        for (Map.Entry<String, Integer> entree : votes.entrySet()) {
            if (entree.getValue() > maxVotes) {
                maxVotes = entree.getValue();
                classeMajoritaire = entree.getKey();
            }
        }
        
        return classeMajoritaire;
    }
    
    /**
     * Classifie plusieurs instances test
     * 
     * @param k Nombre de plus proches voisins
     * @param instancesTest Instances à classifier
     * @param corpus Ensemble d'entraînement
     * @return Liste des classes prédites
     */
    public static List<String> classerInstances(int k, List<Instance> instancesTest, List<Instance> corpus) {
        List<String> classesPredites = new ArrayList<>();
        
        for (Instance instanceTest : instancesTest) {
            // Calculer les distances avec le corpus
            List<Dist_InstanceToInstance.DistanceInstance> distances = 
                Dist_InstanceToInstance.calculerDistances(instanceTest, corpus);
            
            // Déterminer la classe par vote majoritaire
            String classePredit = determinerClasse(k, distances);
            classesPredites.add(classePredit);
        }
        
        return classesPredites;
    }
}
