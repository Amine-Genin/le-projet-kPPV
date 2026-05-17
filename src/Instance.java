package src;
/**
 * Classe représentant une instance du dataset
 * avec ses attributs et sa classe associée
 */
public class Instance {
    double[] attributs;  // Tableau des valeurs d'attributs
    String valeurClasse; // Classe de l'instance
    
    /**
     * Constructeur de la classe Instance
     * @param attributs Tableau des valeurs numériques
     * @param valeurClasse La classe de l'instance
     */
    public Instance(double[] attributs, String valeurClasse) {
        this.attributs = attributs;
        this.valeurClasse = valeurClasse;
    }
    
    /**
     * Getter pour les attributs
     * @return tableau des attributs
     */
    public double[] getAttributs() {
        return attributs;
    }
    
    /**
     * Getter pour la classe
     * @return valeur de la classe
     */
    public String getValeurClasse() {
        return valeurClasse;
    }
}
