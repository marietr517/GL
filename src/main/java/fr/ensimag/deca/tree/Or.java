package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.*;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Or extends AbstractOpBool {

    public Or(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "||";
    }

        /**
     * Génère le code pour évaluer une opération logique OR. 
     * Évalue les deux opérandes : si l'un des deux est vrai (1), stocke 1 dans `op`, sinon 0.
     */

    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister op) {
        String line = String.valueOf(getLocation().getLine()+"_" + this.getLocation().getPositionInLine());
        Label trueLabel = new Label("true_or_" + line);
        Label endLabel = new Label("end_or_" + line);
        getLeftOperand().codeGenExpr(compiler, op);
        compiler.addInstruction(new CMP(1, op)); 
        compiler.addInstruction(new BEQ(trueLabel)); 
        getRightOperand().codeGenExpr(compiler, op);
        compiler.addInstruction(new CMP(1, op)); 
        compiler.addInstruction(new BEQ(trueLabel)); 
        compiler.addInstruction(new LOAD(0, op));
        compiler.addInstruction(new BRA(endLabel)); 
        compiler.addLabel(trueLabel);
        compiler.addInstruction(new LOAD(1, op));
        compiler.addLabel(endLabel);
    }


}
