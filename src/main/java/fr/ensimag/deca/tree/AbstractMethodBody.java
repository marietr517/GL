package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;

public abstract class AbstractMethodBody extends Tree {

    /**
     * Vérifie la validité contextuelle du corps de la méthode.
     *
     * @param compiler  Le compilateur Deca utilisé pour les vérifications.
     * @param env       L'environnement local des variables et méthodes.
     * @param classdef  La définition de la classe contenant la méthode.
     * @param returnt   Le type de retour attendu pour la méthode.
     * @throws ContextualError Si des erreurs contextuelles sont détectées.
     */
    public abstract  void verifyMethodBody(DecacCompiler compiler,EnvironmentExp env,ClassDefinition classdef,Type returnt) throws ContextualError;

    /**
     * Génère le code machine pour le corps de la méthode.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */

    public abstract void codeGenMethodBody(DecacCompiler compiler);

}

