package fr.ensimag.deca.codegen;

import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.context.ClassDefinition;
    /**
     * Gestionnaire de la pile pour le compilateur Deca.
     * 
     * Cette classe gère la pile utilisée lors de la génération de code, 
     * en tenant compte de la taille courante de la pile et de sa taille maximale.
     * Elle inclut également des mécanismes pour gérer la pile utilisée dans les méthodes,
     * ainsi que des informations sur la méthode et la classe courantes.
     * 
     * @author gl54
     * @date 01/01/2025
     */
public class GestionPile {

    
    // Taille actuelle et maximale de la pile principale
    private int tailleCourante = 0; // Taille actuelle de la pile
    private int tailleMaxPile = 0; // Taille maximale atteinte de la pile lors du traitement du codegen

     // Gestion spécifique à la pile d'une méthode
     private int tailleMethodeCourante = 0; // Taille actuelle de la pile dans une méthode
     private int tailleMaxMehtode = 0;      // Taille maximale atteinte dans une méthode
     private boolean insideMethod = false; // Indique si on est dans une méthode
 
     // Méthode courante et classe courante
     private Symbol methodeCourante = null;          // Symbole représentant la méthode courante
     private ClassDefinition classeCourante = null; // Définition de la classe courante
    
    /**
     * Retourne si l'on est actuellement dans une méthode.
     *
     * @return Vrai si l'on est dans une méthode, faux sinon
     */
    
    public boolean isInsideMethod() {
        return insideMethod;
    }
    
    public void setInsideMethod(boolean insideMethod) {
        this.insideMethod = insideMethod;
    }
    /**
     * Incrémente la taille courante de la pile dans une méthode.
     * Met à jour la taille maximale si nécessaire.
     *
     * @param nb Nombre à ajouter à la taille courante
     */
    public void incrementerTailleMethode(int nb) {
        tailleMethodeCourante+=nb;
        if (tailleMethodeCourante > tailleMaxMehtode) {
            tailleMaxMehtode = tailleMethodeCourante;
        }
    }
    /**
     * Décrémente la taille courante de la pile dans une méthode.
     * Vérifie que la taille courante ne devient pas négative.
     *
     * @param nb Nombre à soustraire de la taille courante
     * @throws IllegalStateException Si la pile est dépilée au-delà de sa taille
     */

    public void decrementerTailleMethode(int nb) {
        tailleMethodeCourante=tailleMethodeCourante-nb;
        if (tailleMethodeCourante < 0) {
            throw new IllegalStateException("Pile dépilée au-delà de sa taille actuelle dans une méthode ");
        }
    }

     /**
     * Réinitialise la gestion de la pile pour une méthode.
     */
    public void InitMethodeAzero(){
        tailleMethodeCourante = 0;
        tailleMaxMehtode=0;
    }
    /**
     * Retourne la taille maximale atteinte par la pile d'une méthode.
     *
     * @return Taille maximale de la pile d'une méthode
     */
    public int getTailleMaxPileMethode() {
        return tailleMaxMehtode;
    }

    /**
     * Définit la méthode courante.
     *
     * @param methodeCourante Symbole représentant la méthode courante
     */
    public void setMethodeCourante(Symbol methodeCourante) {
        this.methodeCourante = methodeCourante;
    }
    /**
     * Retourne la méthode courante.
     *
     * @return Symbole représentant la méthode courante
     */
    public Symbol getMethodeCourante() {
        return methodeCourante;
    }

     /**
     * Définit la classe courante.
     *
     * @param classeCourante Définition de la classe courante
     */
    public void setClasseCourante(ClassDefinition classeCourante) {
        this.classeCourante = classeCourante;
    }
    /**
     * Retourne la classe courante.
     *
     * @return Définition de la classe courante
     */
    public ClassDefinition getClasseCourante() {
        return classeCourante;
    }

    /**
     * Incrémente la taille courante de la pile de 1.
     * Si la taille courante dépasse la taille maximale enregistrée,
     * met à jour la taille maximale.
     */
    public void incrementerTaille() {
        tailleCourante++;
        if (tailleCourante > tailleMaxPile) {
            tailleMaxPile = tailleCourante;
        }
    }

    /**
     * Décrémente la taille courante de la pile de 1.
     * Vérifie que la taille courante ne devient pas négative.
     *
     * @throws IllegalStateException Si la pile est dépilée au-delà de sa taille
     */
    public void decrementerTaille() {
        tailleCourante--;
        if (tailleCourante < 0) {
            throw new IllegalStateException("Pile dépilée au-delà de sa taille actuelle");
        }
    }
     /**
     * Incrémente la taille courante de la pile principale par un nombre donné.
     * Met à jour la taille maximale si nécessaire.
     *
     * @param nb Nombre à ajouter à la taille courante
     */
    public void incrementerTaillePile(int nb) {
        tailleCourante=tailleCourante+nb;
        if (tailleCourante > tailleMaxPile) {
            tailleMaxPile = tailleCourante;
        }
    }

     /**
     * Décrémente la taille courante de la pile principale.
     * Vérifie que la taille courante ne devient pas négative.
     *
     * @throws IllegalStateException Si la pile est dépilée au-delà de sa taille
     */
    public void decrementerTaillePile(int nb) {
        tailleCourante=tailleCourante-nb;
        if (tailleCourante < 0) {
            throw new IllegalStateException("Pile dépilée au-delà de sa taille actuelle");
        }
    }

    /**
     * Retourne la taille maximale atteinte par la pile.
     *
     * @return La taille maximale de la pile
     */
    public int getTailleMaxPile() {
        return tailleMaxPile;
    }

    /**
     * Retourne la taille courante de la pile.
     *
     * @return La taille courante de la pile
     */
    public int getTailleCourante() {
        return tailleCourante;
    }

    /**
     * Réinitialise la gestion de la pile en remettant à zéro
     * la taille courante et la taille maximale.
     */
    public void resetPile() {
        tailleCourante = 0;
        tailleMaxPile = 0;
    }

    
}
