package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.GPRegister;

/**
 * Left-hand side value of an assignment.
 * 
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractLValue extends AbstractExpr {
    public abstract void codeGenAssign(DecacCompiler compiler,GPRegister op) ;
}
