package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.REM;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.ErrorHandler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Modulo extends AbstractOpArith {

    public Modulo(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                /** les deux types à vérifier ! */
                Type type1 = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
                Type type2 = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
                //modulos fonctionne que sur les entiers 
                 if (type1.isInt() && type2.isInt()){
                    this.setType(type1);
                    return type1;
                 } else {
                    throw new ContextualError("types incompatibles ! Modulo fonctionne avec les entiers uniquement ! ", getLocation());
                 }
    }        

    @Override
    protected String getOperatorName() {
        return "%";
    }

        /**
     * Génère l'instruction pour l'opération modulo, avec vérification de division par zéro. 
     * Lève une erreur si le dénominateur est nul et retourne l'instruction REM sinon.
     */
    @Override
    protected Instruction operation(DecacCompiler compiler, DVal op1, GPRegister op2) {
		Label modzeroErrorLabel = new Label("mod_zero_error_");
		ErrorHandler.addErrorLabel(compiler,modzeroErrorLabel,"Erreur : modulos zero détectée à la ligne " + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine());
        GPRegister Rop2 = compiler.getGestionReg().getRegistreLibre();
		compiler.addInstruction(new LOAD(op1, Rop2));
		if (super.getType().isInt()){
			compiler.addInstruction(new CMP(new ImmediateInteger(0), Rop2));
		}
		else {
			compiler.addInstruction(new CMP(new ImmediateFloat(0), Rop2));
		}
        compiler.addInstruction(new BEQ(modzeroErrorLabel));
		compiler.getGestionReg().libererRegistre(Rop2.getNumber());
        // Effectuer la division si aucune erreur
		return new REM(op1, op2);

	}

}
