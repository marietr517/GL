package fr.ensimag.deca.tree;

import java.io.PrintStream;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.NullOperand;

/**
 * Classe représentant la déclaration d'un champ dans une classe.
 *
 * Cette classe implémente les fonctionnalités nécessaires pour la vérification contextuelle
 * et la génération de code associées à un champ. Elle gère également l'initialisation des champs
 * (explicite ou implicite) et les vérifications de type.
 *
 * @see AbstractDeclField
 */

public class DeclField extends AbstractDeclField {
	
	private AbstractIdentifier name;
	private AbstractIdentifier type;
	 /**
     * Initialisation du champ (explicite ou implicite).
     */
	private AbstractInitialization initialization;
	private Visibility visibility;
	

	 /**
     * Constructeur pour la déclaration d'un champ.
     *
     * @param visibility     La visibilité du champ (public ou protected).
     * @param type           Le type du champ.
     * @param name           Le nom du champ.
     * @param initialization L'initialisation associée au champ.
     */
	public DeclField(Visibility visibility,AbstractIdentifier type,AbstractIdentifier name,AbstractInitialization initialization)
	{
		this.name=name;
		this.type=type;
		this.initialization=initialization;
		this.visibility=visibility;
	}
	/**
     * Passe 1 : Vérifie la déclaration d'un champ dans une classe.
     *
     * Cette méthode vérifie que le type du champ est valide (non `void`), vérifie
     * les doublons de champs dans la classe et ajoute la définition du champ dans
     * les membres de la classe.
     *
     * @param compiler   Le compilateur Deca utilisé pour la vérification.
     * @param indicefield L'indice du champ dans la table des champs de la classe.
     * @param defclasse  La définition de la classe contenant le champ.
     * @throws ContextualError Si une erreur contextuelle est détectée (type invalide ou doublon).
     */

	public   void verifyField(DecacCompiler compiler,int indicefield,ClassDefinition defclasse)
            throws ContextualError{
			//vérification du type 
			Type typefield=this.type.verifyType(compiler);
            if (typefield.isVoid()){
                throw new ContextualError("le type de déclaration du champ ne doit pas etre un void",this.getLocation());
            }	
			FieldDefinition def=new FieldDefinition(typefield,this.getLocation(),visibility,defclasse,indicefield);
			//vérification de la redef du field 
			 // Vérifie les doublons dans les membres de la classe
			if (defclasse.getMembers().getKey(this.name.getName())!=null){

				throw new ContextualError("champ déja défini en classe courante ",this.getLocation());
			}
			else{
				try{
					defclasse.getMembers().declare(this.name.getName(),def);
				} 
				catch(DoubleDefException e){
					throw new ContextualError("champ déja défini en classe courante ou parent",this.getLocation());
				}
				
			}
			// Associe les informations nécessaires au champ
			this.name.setDefinition(def);
			this.type.setDefinition(compiler.environmentType.defOfType(this.type.getName()));
			this.name.setType(typefield);
			this.type.setType(typefield); 
			}
 /**
     * Passe 2 : Vérifie le corps d'un champ (son initialisation).
     *
     * Cette méthode vérifie la compatibilité des types entre le champ et son initialisation,
     * si elle est présente.
     *
     * @param compiler  Le compilateur Deca utilisé pour la vérification.
     * @param defclasse La définition de la classe contenant le champ.
     * @throws ContextualError Si une erreur contextuelle est détectée dans l'initialisation.
     */

	public   void verifyFieldBody(DecacCompiler compiler,ClassDefinition defclasse )throws ContextualError{
		//verifier le type de déclaration
		Type typefield=this.type.verifyType(compiler);
		//vérifer la comptabilité de type en cas d'initialisation
		try {
			this.initialization.verifyInitialization(compiler,typefield,defclasse.getMembers(),defclasse);
		} catch (ContextualError e) {
			throw e ;
		}

	}
	@Override
    public void decompile(IndentPrintStream s) {
		if(visibility.equals(Visibility.PROTECTED)){
			s.print("protected ");

		}
		type.decompile(s);
		s.print(" ");
		name.decompile(s);
		initialization.decompile(s);
		s.print(";");
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
		name.prettyPrint(s, prefix, false);
		initialization.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        name.iter(f);
		type.iter(f);
		initialization.iter(f);
    }

	 /**
     * Génère le code pour initialiser un champ sans héritage.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */

	@Override
	protected void codeGenFieldInitWithoutExtends(DecacCompiler compiler){
		String nameClass=name.getFieldDefinition().getContainingClass().getType().getName().toString();
		compiler.addComment("Initialisation de  " + nameClass+"."+name.getName().toString());
		if(initialization.estInitialise()) {
			Initialization init = (Initialization)initialization;
			init.getExpression().codeGenExpr(compiler,Register.R0);
			}
		else {
			this.ZeroParDefaut(compiler,Register.R0,type.getType());
		}
		compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), GPRegister.R1));
		compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(name.getFieldDefinition().getIndex(), GPRegister.R1)));

	}
	 /**
     * Définit une valeur par défaut pour un champ non initialisé.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @param reg      Le registre utilisé pour charger la valeur par défaut.
     * @param type     Le type du champ.
     */
	
	public void ZeroParDefaut(DecacCompiler compiler,  GPRegister reg,Type type) {
		if(type.isInt()) {
			compiler.addInstruction(new LOAD(new ImmediateInteger(0), reg));
		} else if(type.isFloat()) {
			compiler.addInstruction(new LOAD(new ImmediateFloat(0.0f), reg));
		} else if(type.isClass()) {
			compiler.addInstruction(new LOAD(new NullOperand(), reg));
		}else if(type.isBoolean()) {
			compiler.addInstruction(new LOAD(0, reg));
		}  else {
			throw new IllegalArgumentException("type non traitable");
		}
	}
	 /**
     * Génère le code pour initialiser un champ avec héritage.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @param bool     Indique si l'initialisation est implicite (true) ou explicite (false).
     */
	@Override
	protected void codeGenFieldInitExtends(DecacCompiler compiler, boolean bool){
		String nameClass=name.getFieldDefinition().getContainingClass().getType().getName().toString();
		// true c 'est une init implicite et false explicite
		if(bool){
			
			compiler.addComment("Initialisation de  " +nameClass+"."+ name.getName().toString());
			this.ZeroParDefaut(compiler,Register.R0,type.getType());
			compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(name.getFieldDefinition().getIndex(), GPRegister.R1)));
		}
		else {
			if(initialization.estInitialise()){
			compiler.addComment("Initialisation explicite de  " +nameClass+"."+ name.getName().toString());
			compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), GPRegister.R1));
			Initialization init = (Initialization)initialization;
			init.getExpression().codeGenExpr(compiler,Register.R0);
			compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(name.getFieldDefinition().getIndex(), GPRegister.R1)));
			}

		}

	}

}