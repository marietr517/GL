package fr.ensimag.deca.context;

import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.DAddr;

/**
 * Definition associated to identifier in expressions.
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class ExpDefinition extends Definition {


    public ExpDefinition(Type type, Location location) {
        super(type, location);
    }

    public void setOperand(DAddr operand) {
        this.operand = operand;
    }

    public DAddr getOperand() {
        return operand;
    }
    private DAddr operand;

}
