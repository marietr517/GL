package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.ImmediateInteger;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.Label;


import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Full if/else if/else statement.
 *
 * @author gl54
 * @date 01/01/2025
 */
public class IfThenElse extends AbstractInst {
    
    private final AbstractExpr condition; 
    private final ListInst thenBranch;
    private ListInst elseBranch;

    public IfThenElse(AbstractExpr condition, ListInst thenBranch, ListInst elseBranch) {
        Validate.notNull(condition);
        Validate.notNull(thenBranch);
        Validate.notNull(elseBranch);
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }
    
    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
            this.condition.verifyCondition(compiler, localEnv, currentClass);
            this.thenBranch.verifyListInst(compiler, localEnv, currentClass, returnType);
            elseBranch.verifyListInst(compiler, localEnv, currentClass, returnType);       
    }
    public void setElse(ListInst elseBranch){
        Validate.notNull(elseBranch);
        this.elseBranch = elseBranch;
    }
    public ListInst getElse(){
        Validate.notNull(elseBranch);
        return this.elseBranch;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print("if (");
        this.condition.decompile(s);
        s.println(") {");
        s.indent();
        this.thenBranch.decompile(s);
        s.unindent();
        s.println("}");
        s.println(" else {");
        s.indent();
        elseBranch.decompile(s);
        s.unindent();
        s.print("}");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        condition.iter(f);
        thenBranch.iter(f);
        elseBranch.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        condition.prettyPrint(s, prefix, false);
        thenBranch.prettyPrint(s, prefix, false);
        elseBranch.prettyPrint(s, prefix, true);
    }

     @Override
    protected void codeGenInst(DecacCompiler compiler) {
    
    GPRegister R=compiler.getGestionReg().getRegistreLibre();
    
    this.condition.codeGenExpr(compiler, R);
    compiler.addInstruction(new CMP( new ImmediateInteger(0),R)); //cad si la condition est evaluee comme fausse
    
    Label LabelElse =new Label("Else_" + this.getLocation().getLine() + "_" + this.getLocation().getPositionInLine()); //pour generer des noms uniques
    compiler.addInstruction(new BEQ(LabelElse )); //on va faire un saut a l etiquette de else

    compiler.getGestionReg().libererRegistre(R.getNumber());

    this.thenBranch.codeGenListInst(compiler);
    Label endLabel = new Label("EndIf_" + this.getLocation().getLine() + "_" + this.getLocation().getPositionInLine());
    compiler.addInstruction(new BRA(endLabel));

    compiler.addLabel(LabelElse);
    this.elseBranch.codeGenListInst(compiler);
    
    compiler.addLabel(endLabel);
    }



}
