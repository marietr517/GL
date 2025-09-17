package fr.ensimag.deca.context;

import java.util.LinkedHashMap;
import fr.ensimag.deca.tools.SymbolTable.Symbol;

/**
 * Dictionary associating identifier's ExpDefinition to their names.
 * 
 * This is actually a linked list of dictionaries: each EnvironmentExp has a
 * pointer to a parentEnvironment, corresponding to superblock (eg superclass).
 * 
 * The dictionary at the head of this list thus corresponds to the "current" 
 * block (eg class).
 * 
 * Searching a definition (through method get) is done in the "current" 
 * dictionary and in the parentEnvironment if it fails. 
 * 
 * Insertion (through method declare) is always done in the "current" dictionary.
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class EnvironmentExp {
    // A FAIRE : implémenter la structure de donnée représentant un
    // environnement (association nom -> définition, avec possibilité
    // d'empilement).

    EnvironmentExp parentEnvironment;
    LinkedHashMap<Symbol, ExpDefinition> envexp=new  LinkedHashMap<Symbol, ExpDefinition>();
    public EnvironmentExp(EnvironmentExp parentEnvironment) {
        this.parentEnvironment = parentEnvironment;
    }
    public static class DoubleDefException extends Exception {
        private static final long serialVersionUID = -2733379901827316441L;
    }

    /**
     * Return the definition of the symbol in the environment, or null if the
     * symbol is undefined.
     */
    public ExpDefinition get(Symbol key) {
        ExpDefinition def = envexp.get(key);
        if (def != null) {
            return def; //on a trouvé le symbole dans l env actuel
        }
        if (parentEnvironment != null) {
            return this.parentEnvironment.get(key); //on va le chercher des manière récursive dans l env parent 
        }
        return null;

    }

    /**
     * Récupère la définition d'une expression associée à un symbole dans cet environnement.
     *
     * @param key Le symbole (`Symbol`) pour lequel on recherche une définition.
     * @return La définition d'expression (`ExpDefinition`) associée au symbole, ou null
     *         si le symbole n'est pas défini dans cet environnement.
     */
    public ExpDefinition getKey(Symbol key){
        return envexp.get(key);
    }

    /**
     * Retourne la table des définitions d'expressions de cet environnement.
     *
     * @return Une LinkedHashMap où la clé est un symbole (`Symbol`) et la valeur est
     *         sa définition associée (`ExpDefinition`).
     */

    public  LinkedHashMap<Symbol, ExpDefinition> getenvExp(){
        return envexp;
    }
    
    /**
     * Recherche récursive de l'environnement contenant la définition d'un symbole.
     *
     * Cette méthode recherche d'abord dans l'environnement courant si une définition
     * est associée au symbole donné. Si aucune définition n'est trouvée, elle continue
     * la recherche dans l'environnement parent (si disponible), de manière récursive.
     *
     * @param nom Le symbole (`Symbol`) à rechercher.
     * @return L'environnement (`EnvironmentExp`) contenant la définition associée au symbole,
     *         ou null si aucune définition n'est trouvée dans l'environnement courant ou ses parents.
     */
    
    public EnvironmentExp GetenvSuperClass(Symbol nom){
        //on cherche la def localement 
        ExpDefinition def = this.getKey(nom);
        if (def != null) {
            return this; //on a trouvé l 'env qui contient la def 
        }
        if (parentEnvironment != null) {
            return this.parentEnvironment.GetenvSuperClass(nom); //on va le chercher des manière récursive dans l env parent 
        }
        return null;

    }
    
    /**
     * Add the definition def associated to the symbol name in the environment.
     * 
     * Adding a symbol which is already defined in the environment,
     * - throws DoubleDefException if the symbol is in the "current" dictionary 
     * - or, hides the previous declaration otherwise.
     * 
     * @param name
     *            Name of the symbol to define
     * @param def
     *            Definition of the symbol
     * @throws DoubleDefException
     *             if the symbol is already defined at the "current" dictionary
     *
     */
    public void declare(Symbol name, ExpDefinition def) throws DoubleDefException {
        if (envexp.containsKey(name)) {
            throw new DoubleDefException(); // Levée de l'exception pour double définition
        }
        envexp.put(name, def);
    }

}
