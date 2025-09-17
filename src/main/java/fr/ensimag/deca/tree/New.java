package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.NEW;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.codegen.ErrorHandler;

/**
 * Représente une expression de création d'objet via `new` en Deca.
 * Cette classe vérifie le type, génère le code pour allouer et initialiser un nouvel objet, 
 * et appelle le constructeur associé si nécessaire.
 *
 * @author gl54
 * @date 01/01/2025
 */
public class New extends AbstractExpr{
	private AbstractIdentifier Class;
	public New(AbstractIdentifier Class)
	{
        this.Class=Class;
	}
/**
     * Vérifie que le type référencé par l'expression `new` est valide.
     * @param compiler Le compilateur contenant les environnements de type.
     * @param localEnv L'environnement local des variables et méthodes.
     * @param currentClass La classe actuelle dans laquelle s'inscrit l'expression.
     * @return Le type de la classe instanciée.
     * @throws ContextualError Si le type n'existe pas ou si ce n'est pas une classe.
     */
    @Override
	public Type verifyExpr(DecacCompiler compiler,EnvironmentExp localEnv, ClassDefinition currentClass)throws ContextualError {
			//il faut vérifier que le type existe dans env type et que c est une classe
			TypeDefinition type=(compiler.getEnvType().defOfType(Class.getName()));
			if (type==null){
				throw new ContextualError("ce type n'existe pas dans environnement type", getLocation());
			}
			else{
				if (!type.getType().isClass()){
					throw new ContextualError("new doit etre utilisée avec une classe", getLocation());
				}
				this.setType(type.getType());
				Class.setDefinition(compiler.getEnvType().defOfType(Class.getName()));
				return type.getType();
			}
		}
 /**
     * Génère le code d'initialisation et d'appel au constructeur pour la création d'un objet.
     * @param compiler Le compilateur contenant le gestionnaire de registres et pile.
     * @param op Le registre où sera stocké l'objet instancié.
     */
    @Override
	public void codeGenExpr(DecacCompiler compiler, GPRegister op) {
		if (compiler.getGestionPile().isInsideMethod()){
		compiler.getGestionPile().incrementerTailleMethode(3); //pour appeler init (restaurer op , lb ancien et pc)
		}
		else {
		compiler.getGestionPile().incrementerTaillePile(3);
		}
		compiler.addInstruction(new NEW(Class.getClassDefinition().getNumberOfFields() + 1, op));
		Label tasplein = new Label("tas_plein");
		ErrorHandler.addErrorLabel(compiler,tasplein,"le tas est plein");
        compiler.addInstruction(new BOV(tasplein));
		compiler.addInstruction(new LEA(Class.getClassDefinition().getOperand(), GPRegister.R0));
		compiler.addInstruction(new STORE(GPRegister.R0, new RegisterOffset(0, op)));
		
		if (!Class.getClassDefinition().getType().getName().toString().equals("Object")){
			compiler.addInstruction(new PUSH(op));
			compiler.addInstruction(new BSR(new Label("init."+Class.getClassDefinition().getType().getName().toString())));
			compiler.addInstruction(new POP(op));
		}
		if (compiler.getGestionPile().isInsideMethod()){
			compiler.getGestionPile().decrementerTailleMethode(3); //pour appeler init (restaurer op , lb ancien et pc)
			}
			else {
			compiler.getGestionPile().decrementerTaillePile(3);
			}



	}
    @Override
	public void decompile(IndentPrintStream s) {
		s.print("new ");
		Class.decompile(s);
		s.print("()");
	}
	@Override
	protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.Class.prettyPrint(s,prefix,true);
	}
	@Override
	protected void iterChildren(TreeFunction f) {
		Class.iter(f);
	}
}