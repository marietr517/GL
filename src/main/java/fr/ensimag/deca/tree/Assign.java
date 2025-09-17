package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
/**
 * Représente une opération d'affectation dans le langage Deca, 
 * où une valeur est assignée à une lvalue (variable, champ, ou paramètre).
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Assign extends AbstractBinaryExpr {

    @Override
    public AbstractLValue getLeftOperand() {
        // The cast succeeds by construction, as the leftOperand has been set
        // as an AbstractLValue by the constructor.
        return (AbstractLValue)super.getLeftOperand();
    }

    public Assign(AbstractLValue leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

    /**
     * Vérifie les types de l'expression d'affectation.
     * @param compiler Le compilateur contenant les environnements de type.
     * @param localEnv L'environnement local des variables et méthodes.
     * @param currentClass La classe courante dans laquelle se situe l'affectation.
     * @return Le type de la cible de l'affectation.
     * @throws ContextualError Si une incompatibilité de type est détectée, ou si l'affectation est invalide.
     */
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        

        Type leftType = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);   //verifyexp d un  identificateur

        Type rightType = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass); 

        //dans le assign il faut vérifier que le membre left est soit une variable ou un field ou un paramètre
        if (this.getLeftOperand() instanceof Identifier){
            if(((Identifier)this.getLeftOperand()).getDefinition().isMethod()){
                throw new ContextualError("une méthode ne peut pas etre une lvalue ", getLocation());
            }
        }
        //le membre right devrait pas etre un appel méthode invalide
        if (this.getRightOperand() instanceof Identifier){
            if(((Identifier)this.getRightOperand()).getDefinition().isMethod()){
                throw new ContextualError("appel à une méthode invalide ", getLocation());
            }
        }
        //on ajoute une conversion en float si un des opérandes est un float 
        if (this.getLeftOperand().getType().isFloat() && this.getRightOperand().getType().isInt()) {
            this.setRightOperand(new ConvFloat(this.getRightOperand()));
            this.getRightOperand().setType(this.getLeftOperand().getType());
        }
        //cas assign invalide 
        if (!compiler.environmentType.assignCompatible(rightType,leftType) && !leftType.isNull()) {
            throw new ContextualError("Incompatibilité de type : " + rightType + " ne peut pas être assigné à " + leftType, 
                this.getLocation());
        }
        //set type
        this.setType(leftType);
        return leftType;
    }

    


    @Override
    protected String getOperatorName() {
        return "=";
    }

    @Override
	public void codeGenExpr(DecacCompiler compiler, GPRegister R) {

        //traiter aussi le cas d une selection
        getRightOperand().codeGenExpr(compiler, R);
        if (this.getLeftOperand() instanceof Selection){
            this.getLeftOperand().codeGenAssign(compiler,R);
        } else {
        //lvalue est un identifier
        Identifier id=(Identifier)this.getLeftOperand();
        id.getAdress(compiler);
		compiler.addInstruction(new STORE(R,((ExpDefinition)id.getExpDefinition()).getOperand()));
            
        }
}
}