package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.NullType;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public class NullLiteral extends AbstractExpr {
 

    @Override
	public Type verifyExpr(DecacCompiler compiler,EnvironmentExp environmentExp, ClassDefinition currentClass) throws ContextualError {
		Type type=new NullType(compiler.createSymbol("null"));
		this.setType(type);
		return type;
	}


    @Override
	public void decompile(IndentPrintStream s) {
		s.print("null");
	}

    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    String prettyPrintNode() {
        return " ";
    }
    public  void codeGenExpr(DecacCompiler compiler, GPRegister op){
        compiler.addInstruction(new LOAD(new NullOperand(), op));

    }
   


}
