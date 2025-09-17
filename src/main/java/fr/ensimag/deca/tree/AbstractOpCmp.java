package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.BooleanType;

/**
 * Représente une opération de comparaison (e.g. ==, !=, <, <=, >, >=).
 * 
 * Cette classe abstraite assure la vérification contextuelle des opérandes,
 * ainsi que la génération de code pour évaluer l'expression.
 * Elle est conçue pour être étendue par des classes spécifiques représentant
 * les différentes opérations de comparaison.
 * 
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractOpCmp extends AbstractBinaryExpr {

    public AbstractOpCmp(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }
 /**
     * Vérifie les types des opérandes de l'expression de comparaison.
     *
     * @param compiler      Le compilateur Deca utilisé pour la vérification.
     * @param localEnv      L'environnement local contenant les variables visibles.
     * @param currentClass  La classe courante (peut être null pour le main).
     * @return Le type résultant de l'opération (`boolean` si la vérification réussit).
     * @throws ContextualError Si les types des opérandes sont incompatibles
     *         ou si les opérateurs ne sont pas autorisés pour ces types.
     */
    @Override
public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,ClassDefinition currentClass) throws ContextualError {

    Type type1 = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
    Type type2 = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
    if (type1.isInt() && type2.isFloat()) {
        setLeftOperand(new ConvFloat(this.getLeftOperand()));
        type1 = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
    } else if (type2.isInt() && type1.isFloat()) {
        setRightOperand(new ConvFloat(this.getRightOperand()));
        type2 = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
    } else if ( ((type1.isBoolean() && type2.isBoolean())) || ( (type1.isClassOrNull() && type2.isClassOrNull()) )){
        verifyComparisonOperators(); 
    } else if (!type1.sameType(type2)) {
        throw new ContextualError("Types incompatibles pour l'expression de comparaison", getLocation());
    }
    return setBooleanType(compiler);
}
/**
     * Définit le type de l'expression comme `boolean`.
     *
     * @param compiler Le compilateur Deca.
     * @return Le type boolean.
     */
    private Type setBooleanType(DecacCompiler compiler) {
        Type type = new BooleanType(compiler.createSymbol("boolean"));
        this.setType(type);
        return type;
    }

   /**
     * Vérifie si l'opérateur utilisé est valide pour des comparaisons entre classes et null.
     *
     * @throws ContextualError Si l'opérateur est invalide.
     */
    private void verifyComparisonOperators() throws ContextualError {
        String operator = this.getOperatorName();
        if (!operator.equals("==") && !operator.equals("!=")) {
            throw new ContextualError("Seuls les opérateurs == et != sont autorisés pour les comparaisons entre classes et null", getLocation());
        }
    }

    
    
    protected abstract Instruction operation(GPRegister op1);    
       /**
     * Génère le code pour évaluer une expression de comparaison.
     *
     * @param compiler Le compilateur Deca.
     * @param Rop1     Le registre où le résultat de la comparaison est stocké.
     */   
    @Override
    public void codeGenExpr(DecacCompiler compiler,GPRegister Rop1) {
        if (Valeur(getRightOperand())) {
            DVal dval = getValeur(getRightOperand());
            getLeftOperand().codeGenExpr(compiler, Rop1); // Évaluer LeftOperand
            compiler.addInstruction(new CMP(dval,Rop1));
            compiler.addInstruction(this.operation(Rop1)); // Effectuer l'opération directement
        }
            else{
            if(compiler.getGestionReg().registreLibreExiste()) {
                // Gestion classique avec deux registres
                getLeftOperand().codeGenExpr(compiler, Rop1);
                GPRegister Rop2 = compiler.getGestionReg().getRegistreLibre();
                getRightOperand().codeGenExpr(compiler, Rop2);
                compiler.addInstruction(new CMP(Rop2, Rop1));
                compiler.addInstruction(this.operation(Rop1));
                compiler.getGestionReg().libererRegistre(Rop2.getNumber());

            }else{
                // Gestion avec pile si pas assez de registres
                getLeftOperand().codeGenExpr(compiler,Rop1);
                compiler.addInstruction(new PUSH(Rop1));
                compiler.getGestionPile().incrementerTaille();
                getRightOperand().codeGenExpr(compiler,Rop1);
                compiler.addInstruction(new LOAD(Rop1, Register.R0));
                compiler.addInstruction(new POP(Rop1));
                compiler.getGestionPile().decrementerTaille();
                compiler.addInstruction(new CMP(Rop1,Register.R0));
                compiler.addInstruction(this.operation(Rop1));
            }
        }
    }
    private boolean Valeur(AbstractExpr expr) {
            return expr instanceof IntLiteral || expr instanceof FloatLiteral;
        }
    private DVal getValeur(AbstractExpr expr) {
    if (expr instanceof IntLiteral) {
        IntLiteral intLiteral = (IntLiteral) expr;
        return new ImmediateInteger(intLiteral.getValue());
        } 
    else if (expr instanceof FloatLiteral) {
            FloatLiteral floatLiteral = (FloatLiteral) expr;
            return new ImmediateFloat(floatLiteral.getValue());
        }
        throw new IllegalArgumentException("De cette expression on peut pas extraire une valeur");
        }
}
