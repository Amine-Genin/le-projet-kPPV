package src;
import java.util.*;

/**
 * Classe pour implémenter la validation croisée (k-fold cross-validation)
 * Évalue le modèle k-PPV en divisant les données en k plis
 */
public class CrossValidationKNN {
    
    private int nbPlis;  // Nombre de plis pour la validation croisée
    private int k;       // Paramètre k pour l'algorithme k-PPV
    
    /**
     * Constructeur
     * @param nbPlis Nombre de plis (généralement 5 ou 10)
     * @param k Paramètre k pour l'algorithme k-PPV
     */
    public CrossValidationKNN(int nbPlis, int k) {
        this.nbPlis = nbPlis;
        this.k = k;
    }
    
    /**
     * Divise les données en nbPlis plis stratifiés
     * Essaie de maintenir les proportions des classes dans chaque pli
     * 
     * @param instances Toutes les instances
     * @return Liste de nbPlis plis
     */
    private List<List<Instance>> creerPlis(List<Instance> instances) {
        // Grouper les instances par classe
        Map<String, List<Instance>> instancesParClasse = new HashMap<>();
        for (Instance instance : instances) {
            String classe = instance.getValeurClasse();
            instancesParClasse.putIfAbsent(classe, new ArrayList<>());
            instancesParClasse.get(classe).add(instance);
        }
        
        // Créer les plis vides
        List<List<Instance>> plis = new ArrayList<>();
        for (int i = 0; i < nbPlis; i++) {
            plis.add(new ArrayList<>());
        }
        
        // Distribuer les instances par classe de manière stratifiée
        for (String classe : instancesParClasse.keySet()) {
            List<Instance> instancesClasse = instancesParClasse.get(classe);
            
            // Mélanger les instances de la classe
            Collections.shuffle(instancesClasse);
            
            // Distribuer dans les plis
            for (int i = 0; i < instancesClasse.size(); i++) {
                int indexPli = i % nbPlis;
                plis.get(indexPli).add(instancesClasse.get(i));
            }
        }
        
        return plis;
    }
    
    /**
     * Effectue la validation croisée
     * 
     * @param instances Toutes les instances du dataset
     * @return Statistiques de performance moyennes sur tous les plis
     */
    public ResultatsValidationCroisee effectuerValidationCroisee(List<Instance> instances) {
        System.out.println("=== VALIDATION CROISEE K-FOLD ===");
        System.out.println("Nombre de plis: " + nbPlis);
        System.out.println("Valeur de k (PPV): " + k);
        System.out.println();
        
        List<List<Instance>> plis = creerPlis(instances);
        ResultatsValidationCroisee resultats = new ResultatsValidationCroisee(nbPlis);
        
        // Pour chaque pli
        for (int i = 0; i < nbPlis; i++) {
            System.out.println("--- Pli " + (i + 1) + " ---");
            
            // Ensemble de test = pli i
            List<Instance> test = plis.get(i);
            
            // Ensemble d'entraînement = tous les autres plis
            List<Instance> train = new ArrayList<>();
            for (int j = 0; j < nbPlis; j++) {
                if (i != j) {
                    train.addAll(plis.get(j));
                }
            }
            
            // Prédictions sur l'ensemble de test
            List<String> classesPredites = ClasseInstance.classerInstances(k, test, train);
            
            // Classes réelles
            List<String> classesReelles = new ArrayList<>();
            for (Instance instance : test) {
                classesReelles.add(instance.getValeurClasse());
            }
            
            // Calculer les métriques pour ce pli
            IndicateursDePerformances.Metriques metriques = 
                IndicateursDePerformances.calculerMetriques(classesReelles, classesPredites);
            
            resultats.ajouterPli(metriques);
            
            System.out.println("Accuracy: " + String.format("%.4f%%", metriques.accuracy * 100));
            System.out.println();
        }
        
        return resultats;
    }
    
    /**
     * Classe interne pour stocker les résultats de la validation croisée
     */
    public static class ResultatsValidationCroisee {
        private List<IndicateursDePerformances.Metriques> metriquesParPli;
        private int nbPlis;
        
        /**
         * Constructeur
         * @param nbPlis Nombre de plis
         */
        public ResultatsValidationCroisee(int nbPlis) {
            this.metriquesParPli = new ArrayList<>();
            this.nbPlis = nbPlis;
        }
        
        /**
         * Ajoute les métriques d'un pli
         * @param metriques Les métriques du pli
         */
        public void ajouterPli(IndicateursDePerformances.Metriques metriques) {
            metriquesParPli.add(metriques);
        }
        
        /**
         * Calcule l'accuracy moyenne
         * @return Accuracy moyenne
         */
        public double getAccuracyMoyenne() {
            double somme = 0;
            for (IndicateursDePerformances.Metriques m : metriquesParPli) {
                somme += m.accuracy;
            }
            return somme / metriquesParPli.size();
        }
        
        /**
         * Calcule l'écart-type de l'accuracy
         * @return Écart-type
         */
        public double getAccuracyEcartType() {
            double moyenne = getAccuracyMoyenne();
            double sommeCarres = 0;
            
            for (IndicateursDePerformances.Metriques m : metriquesParPli) {
                double diff = m.accuracy - moyenne;
                sommeCarres += diff * diff;
            }
            
            double variance = sommeCarres / metriquesParPli.size();
            return Math.sqrt(variance);
        }
        
        /**
         * Affiche un résumé des résultats
         */
        public void afficherResume() {
            System.out.println("\n=== RESULTATS FINAUX ===");
            System.out.println("Accuracy moyenne: " + String.format("%.4f%%", getAccuracyMoyenne() * 100));
            System.out.println("Écart-type: " + String.format("%.4f%%", getAccuracyEcartType() * 100));
            System.out.println("Nombre de plis: " + nbPlis);
        }
    }
}
