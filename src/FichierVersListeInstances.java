package src;
import java.io.*;
import java.util.*;

/**
 * Classe responsable de la lecture d'un fichier .arff
 * et de la conversion en liste d'instances
 */
public class FichierVersListeInstances {
    
    /**
     * Lit un fichier .arff et retourne une liste d'instances
     * Les lignes commençant par @ ou % sont ignorées
     * 
     * @param cheminFichier Le chemin vers le fichier .arff
     * @return Liste contenant toutes les instances du dataset
     * @throws IOException Si le fichier ne peut pas être lu
     */
    public static List<Instance> lireFichierARFF(String cheminFichier) throws IOException {
        List<Instance> instances = new ArrayList<>();
        BufferedReader lecteur = new BufferedReader(new FileReader(cheminFichier));
        String ligne;
        boolean donneesCommencees = false;
        
        while ((ligne = lecteur.readLine()) != null) {
            // Ignorer les lignes vides
            ligne = ligne.trim();
            if (ligne.isEmpty()) {
                continue;
            }
            
            // Ignorer les commentaires (%)
            if (ligne.startsWith("%")) {
                continue;
            }
            
            // Les données commencent après @DATA
            if (ligne.equalsIgnoreCase("@DATA")) {
                donneesCommencees = true;
                continue;
            }
            
            // Ignorer les lignes de définition d'attributs (@)
            if (ligne.startsWith("@")) {
                continue;
            }
            
            // Traiter les données
            if (donneesCommencees) {
                Instance instance = parserLigneData(ligne);
                if (instance != null) {
                    instances.add(instance);
                }
            }
        }
        
        lecteur.close();
        return instances;
    }
    
    /**
     * Parse une ligne de données au format ARFF
     * Supposant que la dernière valeur est la classe
     * 
     * @param ligne La ligne à parser
     * @return Une nouvelle instance ou null si la ligne est invalide
     */
    private static Instance parserLigneData(String ligne) {
        // Diviser la ligne par des virgules
        String[] parties = ligne.split(",");
        
        if (parties.length < 2) {
            return null;
        }
        
        try {
            // Convertir tous les éléments sauf le dernier en double
            double[] attributs = new double[parties.length - 1];
            for (int i = 0; i < parties.length - 1; i++) {
                attributs[i] = Double.parseDouble(parties[i].trim());
            }
            
            // Le dernier élément est la classe
            String valeurClasse = parties[parties.length - 1].trim();
            
            return new Instance(attributs, valeurClasse);
        } catch (NumberFormatException e) {
            System.err.println("Erreur de parsing de la ligne: " + ligne);
            return null;
        }
    }
}
