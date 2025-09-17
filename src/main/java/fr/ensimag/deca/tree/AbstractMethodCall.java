package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.Type;

public abstract class AbstractMethodCall extends AbstractExpr{
    private AbstractExpr Var;
    private AbstractIdentifier nomMethode;
    private ListExpr listArg;

    public AbstractMethodCall(AbstractExpr Var, AbstractIdentifier nomMethode, ListExpr listArg){
        this.Var=Var;
        this.nomMethode=nomMethode;
        this.listArg=listArg;
    }

    @Override
	public Type verifyExpr(DecacCompiler compiler,EnvironmentExp env, ClassDefinition Class)
			throws ContextualError {
                return nomMethode.getType();

            }

    @Override
    public void codeGenExpr(DecacCompiler compiler,GPRegister op)  {
        //nothing to be done 
    }
    @Override
	public void decompile(IndentPrintStream s) {
	
	}
	@Override
	protected void prettyPrintChildren(PrintStream s, String prefix) {
		if (this.Var != null) {
			this.Var.prettyPrint(s, prefix, true);
		}
        this.nomMethode.prettyPrint(s, prefix, false);
        this.listArg.prettyPrint(s, prefix, true);
	}
	@Override
	protected void iterChildren(TreeFunction f) {
		
	}
} 