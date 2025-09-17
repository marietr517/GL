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
public class And extends AbstractOpBool {

    public And(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    protected String getOperatorName() {
        return "&&";
    }
        /**
     * Génère le code pour une expression logique "ET" (`&&`).
     * Si l'opérande gauche est `false`, le résultat est immédiatement `false`. Sinon, l'opérande droite est évaluée. 
     * Utilise des étiquettes pour gérer les sauts conditionnels : `falseLabel` (si une condition est `false`) et `endLabel` (fin).
     * Le résultat (`1` pour `true` ou `0` pour `false`) est chargé dans le registre `op`.
     */
    
        @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister op) {
        String line = String.valueOf(getLocation().getLine()+"_" + this.getLocation().getPositionInLine());
        Label falseLabel = new Label("false_and_" + line);
        Label endLabel = new Label("end_and_" + line);
        getLeftOperand().codeGenExpr(compiler, op); 
        compiler.addInstruction(new CMP(0, op));  
        compiler.addInstruction(new BEQ(falseLabel)); 
        getRightOperand().codeGenExpr(compiler, op); 
        compiler.addInstruction(new CMP(0, op));   
        compiler.addInstruction(new BEQ(falseLabel)); 
        compiler.addInstruction(new LOAD(1, op));  
        compiler.addInstruction(new BRA(endLabel)); 
        compiler.addLabel(falseLabel);
        compiler.addInstruction(new LOAD(0, op));  
        compiler.addLabel(endLabel);
    }   
     
}
