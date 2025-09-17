package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.DVal;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateFloat;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FloatType;
import fr.ensimag.deca.codegen.ErrorHandler;

    /**
     * Représente une opération arithmétique binaire (+, -, *, /).
     *
     * Cette classe fournit des méthodes pour vérifier les types des opérandes
     * (vérification contextuelle) et générer le code machine correspondant.
     * Les sous-classes devront définir la méthode abstraite `operation` qui
     * retourne l'instruction spécifique à l'opération arithmétique.
     * 
     * @author gl54
     * @date 01/01/2025
     */
public abstract class AbstractOpArith extends AbstractBinaryExpr {

    /**
     * Constructeur pour une opération arithmétique binaire.
     *
     * @param leftOperand  L'opérande gauche de l'opération.
     * @param rightOperand L'opérande droite de l'opération.
     */

    public AbstractOpArith(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }

     /**
     * Vérifie les types des opérandes dans le contexte donné.
     *
     * @param compiler      Le compilateur Deca utilisé pour la vérification.
     * @param localEnv      L'environnement local des variables et méthodes.
     * @param currentClass  La classe actuelle (peut être null dans le main).
     * @return Le type résultant de l'opération (int ou float).
     * @throws ContextualError Si les types des opérandes sont incompatibles ou
     *         si une erreur contextuelle est détectée.
     */
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                /** vérifier les types des deux opérandes */
                Type type1 = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
                Type type2 = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
                //cas ou l'un des opérandes est un appel invalide à une méthode
                if (this.getLeftOperand() instanceof Identifier){
                    if(((Identifier)this.getLeftOperand()).getDefinition().isMethod()){
                        throw new ContextualError("appel à une méthode invalide ", getLocation());
                    }
                }
                if (this.getRightOperand() instanceof Identifier){
                    if(((Identifier)this.getRightOperand()).getDefinition().isMethod()){
                        throw new ContextualError("appel à une méthode invalide ", getLocation());
                    }
                }

                /** le type à retourner est déduit d'après la partie
                * signature des opérateurs page 76.
                */
        
                /** si les deux opérandes sont de type int,
                 * le type retourné est entier.
                 */
                if (type1.isInt() && type2.isInt()){
                    this.setType(type1);
                    return type1;
                } 
                /** si l'un des deux types est float alors le
                * type retourné est float.
                */
                else if ((type1.isInt() && type2.isFloat()) || 
                (type1.isFloat() && type2.isInt()) ||
                (type1.isFloat() && type2.isFloat())) {
        
                    /** conversion vers float avec la classe convFloat */
     
                    if (type1.isInt()) {setLeftOperand(new ConvFloat(this.getLeftOperand()));
                    this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);}
                    if (type2.isInt()) {setRightOperand(new ConvFloat(this.getRightOperand()));
                    this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);}
                    
                    Type type = new FloatType(compiler.createSymbol("float"));
                    this.setType(type);
                    return type;
                } else {
                    throw new ContextualError("types incompatibles !", getLocation());
                }
                
            }
    // Méthodes utilitaires pour vérifier et récupérer les valeurs des opérandes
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
    /**
     * Définit l'instruction spécifique à l'opération arithmétique.
     *
     * @param compiler Le compilateur Deca utilisé.
     * @param op1      Le premier opérande (constant ou registre).
     * @param op2      Le registre contenant l'opérande gauche (et le résultat).
     * @return L'instruction correspondant à l'opération.
     */
    protected abstract Instruction operation(DecacCompiler compiler,DVal op1, GPRegister op2);

    /**
     * Génère le code machine pour l'opération arithmétique.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @param Rop1     Le registre où le résultat de l'opération sera stocké.
     */
    @Override
    public void codeGenExpr(DecacCompiler compiler,GPRegister Rop1) {
        Label overflow = new Label("overflow");
		ErrorHandler.addErrorLabel(compiler,overflow,"dépassement dans le calcul:overflow");
        if (Valeur(getRightOperand())) {
            // Si le second opérande est une constante, on peut optimiser
            DVal dval = getValeur(getRightOperand());
            getLeftOperand().codeGenExpr(compiler, Rop1); // Évaluer LeftOperand
            compiler.addInstruction(this.operation(compiler,dval, Rop1)); // Effectuer l'opération directement
        }
            else{
                 // Gestion classique avec deux registres
            if(compiler.getGestionReg().registreLibreExiste()) {
                getLeftOperand().codeGenExpr(compiler, Rop1);
                GPRegister Rop2 = compiler.getGestionReg().getRegistreLibre();
                getRightOperand().codeGenExpr(compiler, Rop2);
                compiler.addInstruction(this.operation(compiler,Rop2, Rop1));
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
                compiler.addInstruction(this.operation(compiler,Register.R0,Rop1));
            }
        }
        if(this.getOperatorName()=="+"|| this.getOperatorName()=="*"||this.getOperatorName()=="-"){
            compiler.addInstruction(new BOV(overflow));
        }
    }
}
        