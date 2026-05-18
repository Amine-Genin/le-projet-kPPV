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
            System.out.println(metriques.toString());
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
         * Récupère toutes les classes observées dans les plis
         *
         * @return Ensemble des classes présentes
         */
        private Set<String> getToutesClasses() {
            Set<String> classes = new TreeSet<>();
            for (IndicateursDePerformances.Metriques metriques : metriquesParPli) {
                classes.addAll(metriques.classesOrdonnees);
            }
            return classes;
        }

        /**
         * Calcule la moyenne d'une métrique par classe sur tous les plis
         *
         * @param classesOrdonnees Classes à traiter
         * @param extracteur Fonction pour extraire la métrique d'un pli
         * @return Carte classe -> moyenne
         */
        private Map<String, Double> moyenneParClasse(Set<String> classesOrdonnees,
                                                     java.util.function.Function<IndicateursDePerformances.Metriques, Map<String, Double>> extracteur) {
            Map<String, Double> resultats = new LinkedHashMap<>();
            for (String classe : classesOrdonnees) {
                double somme = 0.0;
                for (IndicateursDePerformances.Metriques metriques : metriquesParPli) {
                    somme += extracteur.apply(metriques).getOrDefault(classe, 0.0);
                }
                resultats.put(classe, somme / metriquesParPli.size());
            }
            return resultats;
        }

        /**
         * Agrège les matrices de confusion de tous les plis
         *
         * @return Matrice de confusion totale
         */
        private Map<String, Map<String, Integer>> getMatriceConfusionTotale() {
            Set<String> classes = getToutesClasses();
            Map<String, Map<String, Integer>> totale = new LinkedHashMap<>();

            for (String classeReelle : classes) {
                Map<String, Integer> ligne = new LinkedHashMap<>();
                for (String classePredite : classes) {
                    ligne.put(classePredite, 0);
                }
                totale.put(classeReelle, ligne);
            }

            for (IndicateursDePerformances.Metriques metriques : metriquesParPli) {
                for (String classeReelle : metriques.classesOrdonnees) {
                    Map<String, Integer> ligne = metriques.matriceConfusion.getOrDefault(classeReelle, Collections.emptyMap());
                    Map<String, Integer> ligneTotale = totale.get(classeReelle);
                    for (String classePredite : metriques.classesOrdonnees) {
                        int valeur = ligne.getOrDefault(classePredite, 0);
                        ligneTotale.put(classePredite, ligneTotale.getOrDefault(classePredite, 0) + valeur);
                    }
                }
            }

            return totale;
        }

        /**
         * Formate une matrice de confusion pour affichage
         *
         * @param matrice Matrice à afficher
         * @return Texte formaté
         */
        private String formaterMatriceConfusion(Map<String, Map<String, Integer>> matrice) {
            Set<String> classes = matrice.keySet();
            StringBuilder sb = new StringBuilder();
            sb.append("\nMatrice de confusion globale :\n");
            sb.append(String.format("%-20s", "Réel\\Prédit"));
            for (String classe : classes) {
                sb.append(String.format("%-20s", classe));
            }
            sb.append("\n");

            for (String classeReelle : classes) {
                sb.append(String.format("%-20s", classeReelle));
                Map<String, Integer> ligne = matrice.getOrDefault(classeReelle, Collections.emptyMap());
                for (String classePredite : classes) {
                    sb.append(String.format("%-20d", ligne.getOrDefault(classePredite, 0)));
                }
                sb.append("\n");
            }
            return sb.toString();
        }
        
        /**
         * Affiche un résumé des résultats
         */
        public void afficherResume() {
            System.out.println("\n=== RESULTATS FINAUX ===");
            System.out.println("Accuracy moyenne: " + String.format("%.4f%%", getAccuracyMoyenne() * 100));
            System.out.println("Écart-type: " + String.format("%.4f%%", getAccuracyEcartType() * 100));
            System.out.println("Nombre de plis: " + nbPlis);

            Set<String> classes = getToutesClasses();
            if (!classes.isEmpty()) {
                System.out.println("\nMétriques moyennes par classe :");
                Map<String, Double> precisionMoyenne = moyenneParClasse(classes, m -> m.precision);
                Map<String, Double> rappelMoyen = moyenneParClasse(classes, m -> m.rappel);
                Map<String, Double> fMesureMoyenne = moyenneParClasse(classes, m -> m.fMesure);

                for (String classe : classes) {
                    System.out.println("Classe: " + classe);
                    System.out.println("  Précision moyenne: " + String.format("%.4f", precisionMoyenne.getOrDefault(classe, 0.0)));
                    System.out.println("  Rappel moyen:     " + String.format("%.4f", rappelMoyen.getOrDefault(classe, 0.0)));
                    System.out.println("  F-mesure moyenne: " + String.format("%.4f", fMesureMoyenne.getOrDefault(classe, 0.0)));
                }

                System.out.println(formaterMatriceConfusion(getMatriceConfusionTotale()));
            }
        }
    }
}
