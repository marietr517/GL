package fr.ensimag.deca.context;

import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;


/**
 * Type defined by a class.
 *
 * @author gl54
 * @date 01/01/2025
 */
public class ClassType extends Type {
    
    protected ClassDefinition definition;
    
    public ClassDefinition getDefinition() {
        return this.definition;
    }
    public void setDefinition(ClassDefinition definition) {
        this.definition=definition;
    }
            
    @Override
    public ClassType asClassType(String errorMessage, Location l) {
        return this;
    }

    @Override
    public boolean isClass() {
        return true;
    }

    @Override
    public boolean isClassOrNull() {
        return true;
    }

    /**
     * Standard creation of a type class.
     */
    public ClassType(Symbol className, Location location, ClassDefinition superClass) {
        super(className);
        this.definition = new ClassDefinition(this, location, superClass);
    }

    /**
     * Creates a type representing a class className.
     * (To be used by subclasses only)
     */
    protected ClassType(Symbol className) {
        super(className);
    }
    

    @Override
    public boolean sameType(Type otherType) {
        return otherType.isClass() && this.getDefinition()==((ClassType)otherType).getDefinition();
    }

    /**
     * Return true if potentialSuperClass is a superclass of this class.
     */
    public boolean isSubClassOf(ClassType potentialSuperClass) {
    if(this.toString().equals("Object")){
        return false;
    } else {
        if (potentialSuperClass.toString().equals("Object")){
            return true;
        }
        else {
            if (this.sameType(potentialSuperClass)){
                return true;
            }
            else {
                return this.getDefinition().getSuperClass().getType().isSubClassOf(potentialSuperClass);
            }
        }

    }





    }


}
