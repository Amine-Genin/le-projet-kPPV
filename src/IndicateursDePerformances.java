package src;
import java.util.*;

/**
 * Classe pour calculer les indicateurs de performance du modèle k-PPV
 * Calcule: Accuracy, Précision, Rappel et F-mesure
 */
public class IndicateursDePerformances {
    
    /**
     * Classe interne pour stocker les métriques
     */
    public static class Metriques {
        public double accuracy;
        public Map<String, Double> precision;  // Précision par classe
        public Map<String, Double> rappel;     // Rappel par classe
        public Map<String, Double> fMesure;    // F-mesure par classe
        public Map<String, Map<String, Integer>> matriceConfusion; // Matrice de confusion
        public List<String> classesOrdonnees; // Liste ordonnée des classes
        
        /**
         * Constructeur
         */
        public Metriques() {
            this.precision = new HashMap<>();
            this.rappel = new HashMap<>();
            this.fMesure = new HashMap<>();
            this.matriceConfusion = new LinkedHashMap<>();
            this.classesOrdonnees = new ArrayList<>();
        }

        /**
         * Construit une représentation textuelle de la matrice de confusion
         *
         * @return La matrice de confusion formatée en texte
         */
        private String formaterMatriceConfusion() {
            StringBuilder sb = new StringBuilder();
            sb.append("\nMatrice de confusion :\n");
            sb.append(String.format("%-20s", "Réel\\Prédit"));

            for (String classe : classesOrdonnees) {
                sb.append(String.format("%-20s", classe));
            }
            sb.append("\n");

            for (String classeReelle : classesOrdonnees) {
                sb.append(String.format("%-20s", classeReelle));
                Map<String, Integer> ligne = matriceConfusion.getOrDefault(classeReelle, Collections.emptyMap());
                for (String classePredite : classesOrdonnees) {
                    sb.append(String.format("%-20d", ligne.getOrDefault(classePredite, 0)));
                }
                sb.append("\n");
            }

            return sb.toString();
        }
        
        /**
         * Affiche les métriques de manière lisible
         */
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== METRIQUES DE PERFORMANCE ===\n");
            sb.append(String.format("Accuracy: %.4f%%\n", accuracy * 100));
            sb.append("\nMétriques par classe:\n");
            
            for (String classe : precision.keySet()) {
                sb.append(String.format("Classe: %s\n", classe));
                sb.append(String.format("  Précision: %.4f\n", precision.getOrDefault(classe, 0.0)));
                sb.append(String.format("  Rappel:    %.4f\n", rappel.getOrDefault(classe, 0.0)));
                sb.append(String.format("  F-mesure:  %.4f\n", fMesure.getOrDefault(classe, 0.0)));
            }

            if (!classesOrdonnees.isEmpty()) {
                sb.append(formaterMatriceConfusion());
            }
            
            return sb.toString();
        }
    }
    
    /**
     * Calcule l'accuracy (taux de bonnes prédictions)
     * 
     * @param reelles Liste des classes réelles
     * @param predites Liste des classes prédites
     * @return L'accuracy entre 0 et 1
     */
    public static double calculerAccuracy(List<String> reelles, List<String> predites) {
        if (reelles.size() != predites.size()) {
            throw new IllegalArgumentException("Les listes doivent avoir la même taille");
        }
        
        int bonnesClasses = 0;
        for (int i = 0; i < reelles.size(); i++) {
            if (reelles.get(i).equals(predites.get(i))) {
                bonnesClasses++;
            }
        }
        
        return (double) bonnesClasses / reelles.size();
    }
    
    /**
     * Calcule la matrice de confusion
     * 
     * @param reelles Classes réelles
     * @param predites Classes prédites
     * @return Matrice de confusion
     */
    private static Map<String, Map<String, Integer>> calculerMatriceConfusion(
            List<String> reelles, List<String> predites) {
        Map<String, Map<String, Integer>> matrice = new HashMap<>();
        
        for (int i = 0; i < reelles.size(); i++) {
            String real = reelles.get(i);
            String pred = predites.get(i);
            
            matrice.putIfAbsent(real, new HashMap<>());
            Map<String, Integer> ligne = matrice.get(real);
            ligne.put(pred, ligne.getOrDefault(pred, 0) + 1);
        }
        
        return matrice;
    }
    
    /**
     * Calcule la précision, rappel et F-mesure pour chaque classe
     * 
     * @param reelles Classes réelles
     * @param predites Classes prédites
     * @return Objet Metriques contenant toutes les métriques
     */
    public static Metriques calculerMetriques(List<String> reelles, List<String> predites) {
        Metriques metriques = new Metriques();
        
        // Calculer l'accuracy
        metriques.accuracy = calculerAccuracy(reelles, predites);
        
        // Récupérer toutes les classes uniques
        Set<String> classes = new TreeSet<>(reelles);
        classes.addAll(predites);
        metriques.classesOrdonnees.addAll(classes);
        
        // Calculer la matrice de confusion
        Map<String, Map<String, Integer>> matrice = calculerMatriceConfusion(reelles, predites);
        for (String classeReelle : metriques.classesOrdonnees) {
            Map<String, Integer> ligne = new LinkedHashMap<>();
            Map<String, Integer> ligneSource = matrice.getOrDefault(classeReelle, Collections.emptyMap());
            for (String classePredite : metriques.classesOrdonnees) {
                ligne.put(classePredite, ligneSource.getOrDefault(classePredite, 0));
            }
            metriques.matriceConfusion.put(classeReelle, ligne);
        }
        
        // Calculer les métriques pour chaque classe
        for (String classe : metriques.classesOrdonnees) {
            int tp = 0;  // True Positive
            int fp = 0;  // False Positive
            int fn = 0;  // False Negative
            
            // TP: classe prédite correctement
            if (matrice.containsKey(classe) && matrice.get(classe).containsKey(classe)) {
                tp = matrice.get(classe).get(classe);
            }
            
            // FP: classe prédite mais mauvaise
            for (String real : matrice.keySet()) {
                if (!real.equals(classe) && matrice.get(real).containsKey(classe)) {
                    fp += matrice.get(real).get(classe);
                }
            }
            
            // FN: classe non prédite mais correcte
            if (matrice.containsKey(classe)) {
                for (String pred : matrice.get(classe).keySet()) {
                    if (!pred.equals(classe)) {
                        fn += matrice.get(classe).get(pred);
                    }
                }
            }
            
            // Calculer précision = TP / (TP + FP)
            double precision = (tp + fp == 0) ? 0.0 : (double) tp / (tp + fp);
            metriques.precision.put(classe, precision);
            
            // Calculer rappel = TP / (TP + FN)
            double rappel = (tp + fn == 0) ? 0.0 : (double) tp / (tp + fn);
            metriques.rappel.put(classe, rappel);
            
            // Calculer F-mesure = 2 * (précision * rappel) / (précision + rappel)
            double fMesure = 0.0;
            if (precision + rappel > 0) {
                fMesure = 2.0 * (precision * rappel) / (precision + rappel);
            }
            metriques.fMesure.put(classe, fMesure);
        }
        
        return metriques;
    }
}
