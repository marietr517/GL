package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.LEA;
public class InstanceOf extends AbstractExpr{
	private AbstractIdentifier type;
	private AbstractExpr Expression;
	public InstanceOf(AbstractExpr Expression,AbstractIdentifier type)
	{
        this.type=type;
		this.Expression=Expression;
	}

    @Override
	public Type verifyExpr(DecacCompiler compiler,EnvironmentExp env, ClassDefinition Class)
			throws ContextualError {
				//vérifier l'expression
				Type exprType = Expression.verifyExpr(compiler, env, Class);

				//verifier que les type de l'expression est un type class
				if(!exprType.isClass()){
					throw new ContextualError("Opérateur InstanceOf ne peut etre utilisé que sur des types objets",this.getLocation());
				}

				//verifier que le type cible est bien defini 
				Type targetType = type.verifyType(compiler);

				// verifier que le type cible est classe
				if(!targetType.isClass()){
					throw new ContextualError("Le type cible de Instanceof n'est pas classe",this.getLocation());
				}

				//pas d'erreur -> retourne un boolean 
				this.setType(compiler.environmentType.BOOLEAN);		

				
                return this.getType();
            }
	/**
	 * Génère le code pour vérifier si un objet est une instance d'un type donné.
	 * Parcourt les types hérités pour comparer au type cible, avec gestion des cas null.
	 * Stocke le résultat (1 pour vrai, 0 pour faux) dans le registre donné.
	 */

    @Override
    public void codeGenExpr(DecacCompiler compiler,GPRegister op)  {
		this.Expression.codeGenExpr(compiler,op);
		compiler.addInstruction(new CMP(new NullOperand(),op)); 
		compiler.addInstruction(new BEQ(new Label("instanceof_false"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
		compiler.addInstruction(new LOAD(new RegisterOffset(0, op), op));
		GPRegister R = compiler.getGestionReg().getRegistreLibre();
		compiler.addInstruction(new LEA(type.getClassDefinition().getOperand(), R));
		compiler.addLabel(new Label("instanceof_check"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() ));
		compiler.addInstruction(new CMP(R,op));
		compiler.addInstruction(new BEQ(new Label("instanceof_true"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
		compiler.addInstruction(new CMP(new NullOperand(),op));
		compiler.addInstruction(new BEQ(new Label("instanceof_false"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
		compiler.addInstruction(new LOAD(new RegisterOffset(0, op), op));
		compiler.addInstruction(new BRA(new Label("instanceof_check" +this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));

		compiler.addLabel(new Label("instanceof_true"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() ));
		compiler.addInstruction(new LOAD(1,op)); 
		compiler.addInstruction(new BRA(new Label("instanceof_end"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() )));

		compiler.addLabel(new Label("instanceof_false"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() ));
		compiler.addInstruction(new LOAD(0,op)); 

		compiler.addLabel(new Label("instanceof_end"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() ));
        compiler.getGestionReg().libererRegistre(R.getNumber());

	}
	
	@Override
	public void decompile(IndentPrintStream s) {
		Expression.decompile(s);
		s.print(" instanceof ");
		type.decompile(s);
		s.print(")");
	
	}
	@Override
	protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.type.prettyPrint(s, prefix, false);
        this.Expression.prettyPrint(s, prefix, true);
	}
	@Override
	protected void iterChildren(TreeFunction f) {
		Expression.iter(f);
	}
}