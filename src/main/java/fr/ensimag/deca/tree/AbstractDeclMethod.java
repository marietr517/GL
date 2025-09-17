package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * Classe abstraite représentant la déclaration d'une méthode dans une classe.
 *
 * Cette classe fait partie de l'arbre de syntaxe abstrait (AST) pour le compilateur Deca.
 * Elle définit les méthodes abstraites nécessaires pour la vérification contextuelle
 * et la génération de code associée à une méthode.
 *
 * 
 * @author gl54
 */
public abstract class AbstractDeclMethod extends Tree {
    
/**
     * Passe 2 : Vérifie la déclaration d'une méthode dans une classe.
     *
     * Cette méthode est utilisée pour valider la signature d'une méthode (nom, type de retour,
     * paramètres) et l'enregistrer dans l'environnement courant de la classe.
     *
     * @param compiler    Le compilateur Deca utilisé pour effectuer la vérification.
     * @param indicemethod L'indice de la méthode dans la table des méthodes de la classe.
     * @param classdef    La définition de la classe contenant la méthode.
     * @return True si la vérification est réussie, False sinon.
     * @throws ContextualError Si une erreur contextuelle est détectée dans la déclaration de la méthode.
     */ 
    public abstract  boolean verifyMethod(DecacCompiler compiler,int indicemethod,ClassDefinition classdef ) throws ContextualError;

    /**
     * Passe 3 : Vérifie le corps de la méthode dans une classe.
     *
     * Cette méthode vérifie le corps de la méthode, y compris les instructions, en utilisant
     * l'environnement courant de la méthode. Elle s'assure que toutes les instructions
     * respectent les règles contextuelles.
     *
     * @param compiler   Le compilateur Deca utilisé pour effectuer la vérification.
     * @param currentEnv L'environnement des expressions courant pour la méthode.
     * @param classdef   La définition de la classe contenant la méthode.
     * @throws ContextualError Si une erreur contextuelle est détectée dans le corps de la méthode.
     */
    public abstract  void verifyMethodBody(DecacCompiler compiler,EnvironmentExp currentEnv,ClassDefinition classdef ) throws ContextualError;
    /**
     * Génère le code pour le corps d'une méthode.
     *
     * Cette méthode génère les instructions nécessaires pour le corps de la méthode,
     * en tenant compte de la définition de la classe contenant cette méthode.
     *
     * @param compiler   Le compilateur Deca utilisé pour générer le code.
     * @param defclasse  La définition de la classe contenant la méthode.
     */
    protected abstract void codeGenMethodBody(DecacCompiler compiler,ClassDefinition defclasse);

}
