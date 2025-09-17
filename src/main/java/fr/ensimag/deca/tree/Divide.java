package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.ErrorHandler;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.DIV;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.QUO;
import fr.ensimag.ima.pseudocode.Label;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Divide extends AbstractOpArith {
    public Divide(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }


    @Override
    protected String getOperatorName() {
        return "/";
    }
    
    
	protected Instruction operation(DecacCompiler compiler, DVal op1, GPRegister op2) {
		Label zeroDivErrorLabel = new Label("zero_div_error_");
		ErrorHandler.addErrorLabel(compiler,zeroDivErrorLabel,"Erreur : Division par zéro détectée à la ligne "+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine());
        GPRegister Rop2 = compiler.getGestionReg().getRegistreLibre();
		compiler.addInstruction(new LOAD(op1, Rop2));
		if (super.getType().isInt()){
			compiler.addInstruction(new CMP(new ImmediateInteger(0), Rop2));
		}
		else {
			compiler.addInstruction(new CMP(new ImmediateFloat(0), Rop2));
		}
        compiler.addInstruction(new BEQ(zeroDivErrorLabel));
		compiler.getGestionReg().libererRegistre(Rop2.getNumber());
        // Effectuer la division si aucune erreur
		if(super.getType().isInt()) {
			return new QUO(op1, op2);
		} else if(super.getType().isFloat()) {
			return new DIV(op1, op2);
		} else {
			throw new UnsupportedOperationException("Not supposed to be called");
		}

	}



}
