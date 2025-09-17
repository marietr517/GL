package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * Variable declaration
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractDeclVar extends Tree {
    
    /**
     * Implements non-terminal "decl_var" of [SyntaxeContextuelle] in pass 3
     * @param compiler contains "env_types" attribute
     * @param localEnv 
     *   its "parentEnvironment" corresponds to the "env_exp_sup" attribute
     *   in precondition, its "current" dictionary corresponds to 
     *      the "env_exp" attribute
     *   in postcondition, its "current" dictionary corresponds to 
     *      the synthetized attribute
     * @param currentClass 
     *          corresponds to the "class" attribute (null in the main bloc).
     */    
    protected abstract void verifyDeclVar(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;
    /**
     * Génère le code pour initialiser la variable déclarée.
     *
     * Cette méthode gère :
     * - L'allocation de l'espace mémoire pour la variable.
     * - L'initialisation explicite si une valeur est spécifiée.
     * - L'initialisation par défaut (null, 0, etc.) si aucune valeur n'est spécifiée.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    protected abstract void codeGenDecl(DecacCompiler compiler);
}
