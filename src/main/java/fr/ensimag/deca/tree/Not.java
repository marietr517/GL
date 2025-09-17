package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.*;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Not extends AbstractUnaryExpr {

    public Not(AbstractExpr operand) {
        super(operand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        /** vérifier le type de l'opérande */
        Type type1 = this.getOperand().verifyExpr(compiler, localEnv, currentClass);

        /** le type retourner est le meme de l'opérande
         * qui est le type booléen.
         */
        if (type1.isBoolean()) {
            this.setType(type1);
            return type1;
        } else {
            throw new ContextualError(" NOT applicable uniquement aux booléens ! ", getLocation());
        }

    }


    @Override
    protected String getOperatorName() {
        return "!";
    }
        /**
     * Génère le code pour évaluer une opération NOT logique. 
     * Compare l'opérande à 1 (vrai), puis stocke 0 (faux) ou 1 (vrai) dans le registre `op` en conséquence.
     */
    //ici le résultat de l'évaluation de notre expression sera stocké dans op
    @Override
	public void codeGenExpr(DecacCompiler compiler, GPRegister op) {
		this.getOperand().codeGenExpr(compiler, op); //dans op on a stocké l'évaluation de operand
		compiler.addInstruction(new CMP(1, op)); //on va comparer à 1:true 
		String line = String.valueOf(getLocation().getLine()+"_" + this.getLocation().getPositionInLine());
        Label falseLabel = new Label("false_not_" + line);
        Label endLabel = new Label("end_not_" + line);
        compiler.addInstruction(new BEQ(falseLabel));
        compiler.addInstruction(new LOAD(1, op));
        compiler.addInstruction(new BRA(endLabel)); 
        compiler.addLabel(falseLabel);
        compiler.addInstruction(new LOAD(0, op));
        compiler.addLabel(endLabel);
		
	}
}
