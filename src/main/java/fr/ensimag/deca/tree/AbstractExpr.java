package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.instructions.WFLOAT;
import fr.ensimag.ima.pseudocode.instructions.WFLOATX;
import fr.ensimag.ima.pseudocode.instructions.WINT;

import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Expression, i.e. anything that has a value.
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractExpr extends AbstractInst {
    /**
     * @return true if the expression does not correspond to any concrete token
     * in the source code (and should be decompiled to the empty string).
     */
    boolean isImplicit() {
        return false;
    }

    /**
     * Get the type decoration associated to this expression (i.e. the type computed by contextual verification).
     */
    public Type getType() {
        return type;
    }

    protected void setType(Type type) {
        Validate.notNull(type);
        this.type = type;
    }
    private Type type;

    @Override
    protected void checkDecoration() {
        if (getType() == null) {
            throw new DecacInternalError("Expression " + decompile() + " has no Type decoration");
        }
    }

    /**
     * Verify the expression for contextual error.
     * 
     * implements non-terminals "expr" and "lvalue" 
     *    of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  (contains the "env_types" attribute)
     * @param localEnv
     *            Environment in which the expression should be checked
     *            (corresponds to the "env_exp" attribute)
     * @param currentClass
     *            Definition of the class containing the expression
     *            (corresponds to the "class" attribute)
     *             is null in the main bloc.
     * @return the Type of the expression
     *            (corresponds to the "type" attribute)
     */
    public abstract Type verifyExpr(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError;

    /**
     * Verify the expression in right hand-side of (implicit) assignments 
     * 
     * implements non-terminal "rvalue" of [SyntaxeContextuelle] in pass 3
     *
     * @param compiler  contains the "env_types" attribute
     * @param localEnv corresponds to the "env_exp" attribute
     * @param currentClass corresponds to the "class" attribute
     * @param expectedType corresponds to the "type1" attribute            
     * @return this with an additional ConvFloat if needed...
     */
    public AbstractExpr verifyRValue(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass, 
            Type expectedType)
            throws ContextualError {
            Type type_current=this.verifyExpr(compiler, localEnv, currentClass);
            if(!type_current.sameType(expectedType)){
                if(type_current.isInt() && expectedType.isFloat()){
                    ConvFloat conv=new ConvFloat(this);
                    conv.setType(expectedType);
                    return(conv);
                }
                else if (!type_current.isNull()) {
                    if(!((type_current.isClass()&& expectedType.isClass())&&(((ClassType)type_current).isSubClassOf((ClassType)expectedType)))){
                    throw new ContextualError("le cast ici n'est pas possible", this.getLocation());
                    }
                }
            }
            return(this);
            }
            
    
    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
            this.verifyExpr(compiler, localEnv, currentClass);
    }

    /**
     * Verify the expression as a condition, i.e. check that the type is
     * boolean.
     *
     * @param localEnv
     *            Environment in which the condition should be checked.
     * @param currentClass
     *            Definition of the class containing the expression, or null in
     *            the main program.
     */
    void verifyCondition(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
        Type type=this.verifyExpr(compiler, localEnv, currentClass);
        if(!type.isBoolean()){
            throw new ContextualError("la condition doit être de type boolean",this.getLocation());
        }

    }

    /**
     * Generate code to print the expression
     *
     * @param compiler
     */
    protected void codeGenPrint(DecacCompiler compiler,boolean printHex) {
    	this.codeGenExpr(compiler,Register.R1);
        Instruction printInst;
    	if(this.type.isFloat()){
        if (printHex){
            printInst=new WFLOATX();
        }
        else {
            printInst=new WFLOAT();   
        }
        } 
        else {
        printInst = new WINT();
        }
    	compiler.addInstruction(printInst);
    }
        /**
     * Génère le code machine pour l'instruction courante.
     *
     * Cette méthode suit les étapes suivantes :
     * 1. Alloue un registre libre à partir de la gestion des registres du compilateur.
     * 2. Génère le code de l'expression associée à l'instruction et stocke le résultat dans le registre alloué.
     * 3. Libère le registre utilisé une fois l'expression évaluée, le rendant disponible pour d'autres instructions.
     *
     * @param compiler Le compilateur Deca utilisé pour gérer la génération de code.
     */

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        GPRegister op = compiler.getGestionReg().getRegistreLibre();
        this.codeGenExpr(compiler,op);
        compiler.getGestionReg().libererRegistre(op.getNumber());
    }
    public abstract void codeGenExpr(DecacCompiler compiler, GPRegister op);

    @Override
    protected void decompileInst(IndentPrintStream s) {
        decompile(s);
    }

    @Override
    protected void prettyPrintType(PrintStream s, String prefix) {
        Type t = getType();
        if (t != null) {
            s.print(prefix);
            s.print("type: ");
            s.print(t);
            s.println();
        }
    }
}
