# Implémentation de l'algorithme k-PPV (k Plus Proches Voisins) en Java

## Description du Projet

Ce projet implémente complètement l'algorithme de classification **k-Plus Proches Voisins (k-PPV)** ou **k-Nearest Neighbors (k-NN)** en Java. Il utilise le dataset Iris au format ARFF (Attribute-Relation File Format) de Weka.

## Structure du Projet

Le projet contient les classes suivantes :

### 1. **Instance.java**
- Représente une instance du dataset
- Contient un tableau d'attributs numériques et une classe associée
- Getters pour accéder aux attributs et à la classe

### 2. **FichierVersListeInstances.java**
- Lit un fichier au format .arff
- Parse les attributs numériques et la classe
- Ignore les lignes commençant par `@` et `%`
- Retourne une `List<Instance>`

### 3. **Dist_InstanceToInstance.java**
- Calcule la distance euclidienne entre deux instances
- Classe interne `DistanceInstance` pour stocker les distances
- Retourne une liste triée des distances

### 4. **DistanceComparator.java**
- Implémente `Comparator<Dist_InstanceToInstance.DistanceInstance>`
- Trie les distances du plus petit au plus grand
- Peut être utilisé avec `Collections.sort(...)`

### 5. **ClasseInstance.java**
- Classifie une instance en utilisant le vote majoritaire
- Prend en compte les k plus proches voisins
- Supporte la classification de plusieurs instances

### 6. **IndicateursDePerformances.java**
- Calcule l'accuracy (taux de bonnes prédictions)
- Calcule la précision, rappel et F-mesure pour chaque classe
- Classe interne `Metriques` pour stocker les résultats
- Crée une matrice de confusion

### 7. **CrossValidationKNN.java**
- Implémente la validation croisée k-fold stratifiée
- Divise les données en k plis
- Maintient les proportions des classes dans chaque pli
- Calcule les statistiques moyennes

### 8. **kPPV2.java** (Classe Principale)
- Orchestre l'exécution complète
- Charge le dataset
- Effectue la validation croisée
- Affiche les résultats

## Fichiers Fournis

- **iris.arff** : Dataset Iris avec 150 instances et 3 classes
  - Iris-setosa (50 instances)
  - Iris-versicolor (50 instances)
  - Iris-virginica (50 instances)

## Installation et Utilisation

### Prérequis
- Java JDK 8 ou supérieur
- Eclipse IDE (ou tout compilateur Java)

### Étapes

1. **Créer un projet Eclipse**
   - Fichier → Nouveau → Projet Java
   - Nommer le projet "kPPV"

2. **Ajouter les fichiers**
   - Copier tous les fichiers .java dans le dossier `src`
   - Vérifier que chaque fichier commence par `package src;`
   - Placer le fichier `iris.arff` à la racine du projet

3. **Compiler**
   - Clic droit sur le projet → Build Project

4. **Exécuter**
   - Clic droit sur kPPV2.java → Run As → Java Application

## Configuration

Pour modifier les paramètres, éditez kPPV2.java :

```java
// Chemin du dataset (par défaut: iris.arff)
private static final String CHEMIN_DATASET = "iris.arff";

// Paramètre k (nombre de voisins, par défaut: 3)
private static final int K = 3;

// Nombre de plis pour la validation croisée (par défaut: 5)
private static final int NB_PLIS = 5;
```

La classe `DistanceComparator` est utilisée pour trier les objets `DistanceInstance` par distance croissante lors du calcul des voisins les plus proches.

## Format du Fichier ARFF

Le format ARFF utilisé :

```
@RELATION iris
@ATTRIBUTE sepallength REAL
@ATTRIBUTE sepalwidth REAL
@ATTRIBUTE petallength REAL
@ATTRIBUTE petalwidth REAL
@ATTRIBUTE class {Iris-setosa,Iris-versicolor,Iris-virginica}
@DATA
5.1,3.5,1.4,0.2,Iris-setosa
...
```

Chaque ligne de données contient :
- Les valeurs numériques des attributs séparées par des virgules
- La classe en dernier

## Résultats Attendus

L'exécution affiche :
- Nombre d'instances chargées
- Classes présentes
- Résultats pour chaque pli de validation croisée
- Accuracy moyenne et écart-type final
- Précision, rappel et F-mesure moyennes par classe
- Matrice de confusion globale

Exemple de sortie :
```
====================================
    ALGORITHME K-PPV (k-NN)
====================================

1. Chargement du dataset...
   Fichier: iris.arff
   Nombre d'instances chargées: 150
   Classes présentes: [Iris-virginica, Iris-setosa, Iris-versicolor]

2. Validation croisée en cours...
--- Pli 1 ---
Accuracy: 96.6667%
...

3. Résultats:
=== RESULTATS FINAUX ===
Accuracy moyenne: 96.0000%
Écart-type: 2.1082%
```

## Utilisation Personnalisée

Pour tester avec vos propres données :

```java
// Dans kPPV2.java, appelez:
testerAvecEnsemblesPersonnalises("chemin/train.arff", "chemin/test.arff");
```

## Métriques de Performance Expliquées

- **Accuracy** : Proportion de prédictions correctes
- **Précision** : TP / (TP + FP) - Exactitude pour une classe
- **Rappel** : TP / (TP + FN) - Complétude pour une classe
- **F-mesure** : 2 × (Précision × Rappel) / (Précision + Rappel)
- **Matrice de confusion** : tableau réel/prédit qui montre où le modèle se trompe

Où :
- TP (True Positive) : Correctement classé en la classe
- FP (False Positive) : Mal classé en la classe
- FN (False Negative) : Manqué pour la classe

## Améliorations Possibles

1. Normaliser les attributs avant le calcul de distance
2. Implémenter d'autres distances (Manhattan, Minkowski)
3. Ajouter une validation du paramètre k optimal
4. Supporter des datasets plus volumineux avec indexation spatiale
5. Optimiser avec KD-Tree ou Ball-Tree

## Notes

- L'algorithme utilise la distance euclidienne
- La validation croisée est stratifiée (préserve les proportions de classes)
- Les votes égaux utilisent la première classe rencontrée
- Le projet est organisé dans le package `src`

## Commandes utiles

```bash
javac -d bin src/*.java
java -cp bin src.kPPV2
```