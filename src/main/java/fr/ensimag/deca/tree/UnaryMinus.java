package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.OPP;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 * @author gl54
 * @date 01/01/2025
 */
public class UnaryMinus extends AbstractUnaryExpr {

    public UnaryMinus(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /** vérifier le type de l'opérande */
        Type type1 = this.getOperand().verifyExpr(compiler, localEnv, currentClass);

        /** le type retourner est le meme de l'opérande */
        if (type1.isInt() || type1.isFloat()) {
            this.setType(type1);
            return type1;
        } else {
            throw new ContextualError(" type non applicable à MINUS ! ", getLocation());
        }
}           


    @Override
    protected String getOperatorName() {
        return "-";
    }

    public  void codeGenExpr(DecacCompiler compiler, GPRegister op){
        this.getOperand().codeGenExpr(compiler, op);
        compiler.addInstruction(new OPP(op,op));

    }


}
