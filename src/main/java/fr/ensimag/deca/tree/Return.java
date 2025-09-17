package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.Type;
/**
 * Classe représentant une instruction `return` dans une méthode.
 * - Vérifie que l'instruction est utilisée dans une méthode (et non dans un main).
 * - Vérifie la compatibilité entre le type retourné et le type attendu par la méthode.
 * - Génère le code pour retourner la valeur calculée ou terminer l'exécution.
 */

public class Return extends AbstractInst{
	private String comment;
	private AbstractExpr Expression;
	public Return(AbstractExpr Expression)
	{
		this.Expression=Expression;
	}
		/**
	 * Vérifie la validité contextuelle de l'instruction `return`.
	 * - S'assure que l'instruction est dans une méthode et non dans un bloc `main`.
	 * - Vérifie la compatibilité du type de l'expression avec le type de retour attendu.
	 * - Gère les conversions implicites, comme le passage de `int` à `float`.
	 *
	 * @param compiler Le compilateur contenant les environnements et les types.
	 * @param env L'environnement local des variables accessibles.
	 * @param Class La classe courante dans laquelle l'instruction apparaît.
	 * @param Type Le type attendu de la valeur retournée.
	 * @throws ContextualError Si une règle contextuelle est violée.
	 */

     @Override
	protected void verifyInst(DecacCompiler compiler,EnvironmentExp env, ClassDefinition Class, Type Type)
			throws ContextualError {
				//verifier que return n'est appelée dans un main 
				if(Class == null){
					throw new ContextualError("instruction return ne peut pas etre appelé en dehors d'une méthode",this.getLocation());
				}

				//verifier que le type est le type attendu par la méthode 
				if(Expression != null){
					Type returnType = Type ; 
					Type exprType = Expression.verifyExpr(compiler, env  , Class);
					if(!compiler.environmentType.subType(exprType,returnType )){
						throw new ContextualError("unexpected return type",this.getLocation());
					}
					if (exprType.isInt() && returnType.isFloat()) {
						this.setComment("type = int , conversion implicite en float");
					}
				} else {
					//pas d'expression 
					if(!Type.isVoid()){
						throw new ContextualError("attend un retour mais Return retourne un void ", this.getLocation());
					}
				}

            }
		/**
	 * Génère le code d'une instruction `return`.
	 * - Évalue l'expression de retour et stocke sa valeur dans le registre `R0`.
	 * - Ajoute une instruction de saut vers l'étiquette marquant la fin de la méthode.
	 *
	 * @param compiler Le compilateur utilisé pour générer le code.
	 */

    @Override
	protected void codeGenInst(DecacCompiler compiler)  {
		String nameClass=compiler.getGestionPile().getClasseCourante().getType().getName().toString();
		String nameMethod=compiler.getGestionPile().getMethodeCourante().getName().toString();
		this.Expression.codeGenExpr(compiler, GPRegister.R0);
		Label labelfin=new Label(("fin."+nameClass+"."+nameMethod));
		compiler.addInstruction(new BRA(labelfin));
		
		
	}
	
    @Override
	public void decompile(IndentPrintStream s) {
		s.print("return ");
		Expression.decompile(s);
		s.print(";");
	}

	@Override
	protected void prettyPrintChildren(PrintStream s, String prefix) {
    if (Expression != null) {
        Expression.prettyPrint(s, prefix, true);
        if (this.getComment() != null) {
            s.println(prefix + " (Comment: " + this.getComment() + ")");
        }
    }
	}
	public void setComment(String comment) {
    	this.comment = comment;
	}

	public String getComment() {
    	return comment;
	}


	@Override
	protected void iterChildren(TreeFunction f) {
		Expression.iter(f);
	}
}