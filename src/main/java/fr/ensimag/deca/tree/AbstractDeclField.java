package fr.ensimag.deca.tree;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.DecacCompiler;
/**
 * Classe abstraite représentant la déclaration d'un champ dans une classe.
 *
 * Cette classe fait partie de l'arbre de syntaxe abstrait (AST) pour le compilateur Deca.
 * Elle définit les méthodes abstraites que chaque déclaration de champ doit implémenter,
 * couvrant la vérification contextuelle et la génération de code associée.
 * @author gl54
 * @date 01/01/2025
 */

public abstract class AbstractDeclField extends Tree{
    
    /**
     * Passe 2 : Vérifie la déclaration d'un champ dans une classe.
     *
     * Cette méthode est appelée pour effectuer la première passe de vérification contextuelle,
     * qui inclut la validation des types.
     *
     * @param compiler   Le compilateur Deca utilisé pour effectuer la vérification.
     * @param indicefield L'index du champ dans la table des champs de la classe.
     * @param classdef   La définition de la classe contenant le champ.
     * @throws ContextualError Si une erreur contextuelle est détectée dans la déclaration du champ.
     */
    public abstract  void verifyField(DecacCompiler compiler,int indicefield,ClassDefinition classdef ) throws ContextualError;
    

     /**
     * Passe 3 : Vérifie la partie "corps" d'un champ, y compris son initialisation.
     *
     * Cette méthode est utilisée pour la deuxième passe de vérification contextuelle.
     * Elle vérifie que les initialisations des champs respectent les contraintes de type
     * et autres règles contextuelles.
     *
     * @param compiler   Le compilateur Deca utilisé pour effectuer la vérification.
     * @param defclasse  La définition de la classe contenant le champ.
     * @throws ContextualError Si une erreur contextuelle est détectée dans le corps du champ.
     */
    public  abstract void verifyFieldBody(DecacCompiler compiler,ClassDefinition defclasse )throws ContextualError;

    /**
     * Génère le code pour initialiser un champ dans une classe sans héritage (classe autre que Object).
     *
     * Cette méthode est appelée pour générer le code d'initialisation des champs
     * dans une classe qui ne possède pas de classe parente (pas d'héritage).
     *
     * @param compiler Le compilateur Deca utilisé pour générer le code.
     */
	protected abstract void codeGenFieldInitWithoutExtends(DecacCompiler compiler);
	
    /**
     * Génère le code pour initialiser un champ dans une classe avec héritage.
     *
     * Cette méthode est appelée pour générer le code d'initialisation des champs
     * dans une classe qui hérite d'une autre classe. Elle peut également prendre
     * en compte un booléen indiquant une condition particulière.
     *
     * @param compiler Le compilateur Deca utilisé pour générer le code.
     * @param bool     Une condition supplémentaire à considérer lors de la génération de code(init implicite ou explicite).
     */
	protected abstract void codeGenFieldInitExtends(DecacCompiler compiler,boolean bool);
}
