package src;
import java.io.IOException;
import java.util.*;

/**
 * Classe principale qui orchestre l'exécution de l'algorithme k-PPV
 * Charge les données, effectue la validation croisée et affiche les résultats
 */
public class kPPV2 {
    
    // Chemin du fichier dataset
    private static final String CHEMIN_DATASET = "iris.arff";
    
    // Paramètre k pour l'algorithme (nombre de plus proches voisins)
    private static final int K = 3;
    
    // Nombre de plis pour la validation croisée
    private static final int NB_PLIS = 5;
    
    /**
     * Méthode principale
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        try {
            System.out.println("====================================");
            System.out.println("    ALGORITHME K-PPV (k-NN)");
            System.out.println("====================================\n");
            
            // Étape 1: Charger les données
            System.out.println("1. Chargement du dataset...");
            System.out.println("   Fichier: " + CHEMIN_DATASET);
            List<Instance> instances = FichierVersListeInstances.lireFichierARFF(CHEMIN_DATASET);
            System.out.println("   Nombre d'instances chargées: " + instances.size());
            
            // Afficher les classes du dataset
            Set<String> classes = new HashSet<>();
            for (Instance instance : instances) {
                classes.add(instance.getValeurClasse());
            }
            System.out.println("   Classes présentes: " + classes);
            System.out.println();
            
            // Étape 2: Effectuer la validation croisée
            System.out.println("2. Validation croisée en cours...");
            System.out.println();
            
            CrossValidationKNN validationCroisee = new CrossValidationKNN(NB_PLIS, K);
            CrossValidationKNN.ResultatsValidationCroisee resultats = 
                validationCroisee.effectuerValidationCroisee(instances);
            
            // Étape 3: Afficher les résultats
            System.out.println("\n3. Résultats:");
            resultats.afficherResume();
            
            System.out.println("\n====================================");
            System.out.println("FIN DE L'EXÉCUTION");
            System.out.println("====================================");
            
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du fichier: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Teste le modèle sur un ensemble personnalisé
     * @param cheminTrainSet Chemin du fichier d'entraînement
     * @param cheminTestSet Chemin du fichier de test
     */
    public static void testerAvecEnsemblesPersonnalises(String cheminTrainSet, String cheminTestSet) {
        try {
            System.out.println("====================================");
            System.out.println("    TEST AVEC ENSEMBLES PERSONNALISES");
            System.out.println("====================================\n");
            
            // Charger les ensembles
            System.out.println("Chargement de l'ensemble d'entraînement...");
            List<Instance> train = FichierVersListeInstances.lireFichierARFF(cheminTrainSet);
            System.out.println("Nombre d'instances: " + train.size());
            
            System.out.println("\nChargement de l'ensemble de test...");
            List<Instance> test = FichierVersListeInstances.lireFichierARFF(cheminTestSet);
            System.out.println("Nombre d'instances: " + test.size());
            
            // Prédictions
            System.out.println("\nClassification en cours (k=" + K + ")...");
            List<String> classesPredites = ClasseInstance.classerInstances(K, test, train);
            
            // Classes réelles
            List<String> classesReelles = new ArrayList<>();
            for (Instance instance : test) {
                classesReelles.add(instance.getValeurClasse());
            }
            
            // Afficher les résultats
            System.out.println("\nRésultats:");
            for (int i = 0; i < test.size(); i++) {
                System.out.println("Instance " + (i + 1) + ": Réelle=" + classesReelles.get(i) + 
                                 ", Prédite=" + classesPredites.get(i));
            }
            
            // Métriques
            IndicateursDePerformances.Metriques metriques = 
                IndicateursDePerformances.calculerMetriques(classesReelles, classesPredites);
            
            System.out.println("\n" + metriques.toString());
            
        } catch (IOException e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
