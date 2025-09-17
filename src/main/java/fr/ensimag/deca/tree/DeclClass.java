package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.ima.pseudocode.instructions.TSTO;
import fr.ensimag.deca.tools.SymbolTable.Symbol;

import org.apache.log4j.Logger;

import java.util.LinkedHashMap;
import java.io.PrintStream;

import fr.ensimag.deca.context.ClassDefinition;

/**
 * Declaration of a class (<code>class name extends superClass {members}<code>).
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class DeclClass extends AbstractDeclClass {
    //ajout des attributs 
    private AbstractIdentifier name;
    private AbstractIdentifier superclass;
    private ListDeclMethod Listmethod;
	private ListDeclField Listfield;
    private static final Logger LOG = Logger.getLogger(DeclClass.class);

     /**
     * Constructeur pour une déclaration de classe.
     *
     * @param name       Le nom de la classe.
     * @param superClass La superclasse de cette classe.
     * @param Listmethod La liste des méthodes déclarées dans cette classe.
     * @param Listfield  La liste des champs déclarés dans cette classe.
     */

    public DeclClass(AbstractIdentifier name , AbstractIdentifier superClass , ListDeclMethod Listmethod , ListDeclField Listfield)
	{
		this.name=name;
		this.superclass=superClass;
		this.Listmethod=Listmethod;
		this.Listfield=Listfield;	
	}


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("class ");
        name.decompile(s);
        s.print(" extends ");
        superclass.decompile(s);
        s.println(" {");
        s.indent();
        Listfield.decompile(s);
        Listmethod.decompile(s);
        s.unindent();
        s.println("}");
    }

    /**
     * Passe 1 : Vérifie la déclaration de la classe.
     *
     * Cette méthode vérifie l'existence de la superclasse, valide son type
     * et ajoute la nouvelle classe dans l'environnement des types.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer la vérification.
     * @throws ContextualError Si la déclaration de la classe est invalide.
     */
    @Override
    protected void verifyClass(DecacCompiler compiler) throws ContextualError {
        try {
            LOG.debug("verify super class: start");
            Type type=this.superclass.verifyType(compiler);
            if (!type.isClass()){
                LOG.debug("superclass inexistante");
                throw new ContextualError("Le champ superClass doit être une classe", this.getLocation());
            }
        
        }catch (ContextualError e){

        throw new ContextualError("Super classe introuvable",this.getLocation());
        }
        try{
            LOG.debug("definition de la classe ");
            ClassType classType = new ClassType(this.name.getName(),this.getLocation(),superclass.getClassDefinition());
            ClassDefinition classDef = new ClassDefinition(classType,this.getLocation(),superclass.getClassDefinition());
            classType.setDefinition(classDef);
            compiler.getEnvType().AddClassType(this.name.getName(),classDef);
            this.name.setDefinition(classDef);
            this.name.setType(classType);
            } 
            catch(Exception e){
                throw new ContextualError("classe deja définie", getLocation());
            }
            
    }  
    /**
     * Passe 2 : Vérifie les membres de la classe (champs et méthodes).
     *
     * Cette méthode met à jour le nombre total de champs et de méthodes
     * en tenant compte de ceux hérités de la superclasse.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer la vérification.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
    @Override
    protected void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError {
        //on doit récupérer avant la définition de la classe 
        ClassDefinition defclasse=this.name.getClassDefinition();
        int nbfields=this.Listfield.verifyListField(compiler,defclasse);
        int nbmethods=this.Listmethod.verifyListMethod(compiler,defclasse);
        defclasse.setNumberOfFields(nbfields+defclasse.getSuperClass().getNumberOfFields());
        defclasse.setNumberOfMethods(nbmethods+defclasse.getSuperClass().getNumberOfMethods());
        // a vérifier 
    }
    /**
     * Passe 3 : Vérifie le contenu de la classe.
     *
     * Cette méthode valide les corps des méthodes et les initialisations des champs.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer la vérification.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
    @Override
    protected void verifyClassBody(DecacCompiler compiler) throws ContextualError {
        ClassDefinition classdef=this.name.getClassDefinition();
        this.Listfield.verifyListFieldBody(compiler, classdef);
        this.Listmethod.verifyListMethodBody(compiler, classdef);

    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        name.prettyPrint(s, prefix, false);
        superclass.prettyPrint(s, prefix, false);
        Listfield.prettyPrint(s, prefix, false);
        Listmethod.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        name.iter(f);
        superclass.iter(f);
        Listfield.iter(f);
        Listmethod.iter(f);
    }
 /**
     * Génère la table des méthodes associée à cette classe.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
	protected void codeGenMethodTableClass(DecacCompiler compiler) {
        compiler.addComment("table de méthode "+this.name.getName().toString());
        ClassDefinition defClass=this.name.getClassDefinition();
        defClass.buildMethodTable();
        LinkedHashMap<Symbol, Symbol>  methodTable=defClass.getMethodTable();
        compiler.getGestionReg().incrementeGB();
        compiler.getGestionPile().incrementerTaille();
        defClass.setOperand(new RegisterOffset(compiler.getGestionReg().getGB(),Register.GB));
        compiler.addInstruction(new LEA(defClass.getSuperClass().getOperand(), Register.R0));
        compiler.addInstruction(new STORE(Register.R0, defClass.getOperand()));
        //pour chaque méthode ajouter son label et les instructions associées
        for(Symbol method : methodTable.keySet()) {
            MethodDefinition methode=(MethodDefinition)defClass.getMembers().get(method);
            methode.setLabel(new Label("code."+methodTable.get(method).toString()+"."+method.toString()));
    		compiler.getGestionReg().incrementeGB();
            compiler.getGestionPile().incrementerTaille();
    		compiler.addInstruction(new LOAD(new LabelOperand(methode.getLabel()), Register.R0));
    		compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(compiler.getGestionReg().getGB(), Register.GB)));
    }
}
    /**
     * Génère le code pour l'initialisation des champs de la classe.
     *
     * Cette méthode crée une étiquette pour la méthode d'initialisation de la classe
     * et appelle les fonctions nécessaires pour initialiser les champs, en prenant en
     * compte l'héritage.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */ 
    protected void codeGenClassinit(DecacCompiler compiler) {
        compiler.addComment("Initialiasation des champs de  "+this.name.getName().toString());
        compiler.addLabel(new Label("init."+this.name.getName().toString()));
        if (!superclass.getName().toString().equals("Object")){
            this.codeGenClassinitExtends(compiler);
        }
        else {
            this.codeGenClassinitWithoutExtends(compiler);
        }
        //fin de l init 
        compiler.addInstruction(new RTS());
    }

        /**
     * Génère le code pour initialiser les champs d'une classe sans héritage.
     *
     * Cette méthode initialise uniquement les champs déclarés localement dans la classe.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    protected void codeGenClassinitWithoutExtends(DecacCompiler compiler) {
        for(AbstractDeclField field :  Listfield.getList()) {
            field.codeGenFieldInitWithoutExtends(compiler);
    }
    }

        /**
     * Génère le code pour initialiser les champs d'une classe avec héritage.
     *
     * Cette méthode effectue les étapes suivantes :
     * 1. Vérifie que la pile dispose d'assez d'espace pour les registres nécessaires (LB, PC, R1).
     * 2. Initialise les champs déclarés localement dans la classe.
     * 3. Appelle la méthode d'initialisation de la superclasse.
     * 4. Réinitialise les champs de la classe avec une initialisation explicite si nécessaire.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    protected void codeGenClassinitExtends(DecacCompiler compiler) {
        compiler.addInstruction(new TSTO(new ImmediateInteger(3))); //LB et PC et R1
        Label pilepleine = new Label("pile_pleine");
        compiler.addInstruction(new BOV(pilepleine));
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), GPRegister.R1));
        for(AbstractDeclField field :  Listfield.getList()) {
            field.codeGenFieldInitExtends(compiler,true);
        }
        compiler.addComment("Appel de l'initialisation des champs hérités de " + superclass.getName().toString());
		compiler.addInstruction(new PUSH(GPRegister.R1));
		compiler.addInstruction(new BSR(new Label("init."+superclass.getName().toString())));
		compiler.addInstruction(new SUBSP(new ImmediateInteger(1)));
        for(AbstractDeclField field :  Listfield.getList()) {
            field.codeGenFieldInitExtends(compiler,false);
        }
    }

    /**
     * Génère le code pour le corps des méthodes définies dans cette classe.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    public void codeGenMethodBody(DecacCompiler compiler) {
        ClassDefinition defClass=this.name.getClassDefinition();
        compiler.getGestionPile().setClasseCourante(defClass);
        this.codeGenClassinit(compiler);
        for(AbstractDeclMethod method :  Listmethod.getList()) {
            method.codeGenMethodBody(compiler,defClass);
        }
        compiler.getGestionPile().setClasseCourante(null);
    }

}
