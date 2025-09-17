package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;


public class ThisLiteral extends AbstractExpr {
    private final boolean impl; // Attribut indiquant si le nœud est implicite

    public ThisLiteral() {
        this.impl =false;
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass) throws ContextualError {
        
        if (currentClass == null) {              // Verifier que this ne peut pas etre utilisé dans le programme principal
            throw new ContextualError("Usage interdit de 'this' dans le programme principal", this.getLocation());
        }
        this.setType(currentClass.getType());     // Le type de this est celui de la classe courante
        return this.getType();
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("this");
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
        return "This";
    }

    public  void codeGenExpr(DecacCompiler compiler, GPRegister op){
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), op));
    }

}

