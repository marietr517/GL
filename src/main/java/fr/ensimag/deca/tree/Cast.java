package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.FLOAT;
import fr.ensimag.ima.pseudocode.instructions.INT;
import fr.ensimag.ima.pseudocode.instructions.LEA;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import java.io.PrintStream;
/**
 * Représente une opération de cast explicite dans le langage Deca, permettant de convertir 
 * une expression d'un type à un autre sous certaines contraintes de compatibilité.
 * 
 * @author gl54
 * @date 01/01/2025
 */

public class Cast extends AbstractExpr {

    final private AbstractIdentifier type;
    final private AbstractExpr expr;

    /**
     * Constructeur du Cast.
     * @param type Le type souhaité pour la conversion.
     * @param expr L'expression à convertir.
     */
    public Cast(AbstractIdentifier type, AbstractExpr expr) {
        this.type=type;
        this.expr = expr;
    }

    /**
     * Vérifie la validité du cast en termes de compatibilité des types.
     * @param compiler Le compilateur contenant les définitions des types.
     * @param localEnv L'environnement local des variables et méthodes.
     * @param currentClass La classe courante où se situe le cast.
     * @return Le type résultant après le cast.
     * @throws ContextualError Si le cast est invalide ou les types sont incompatibles.
     */
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv, ClassDefinition currentClass)
    throws ContextualError {

    Type exprType = this.expr.verifyExpr(compiler, localEnv, currentClass); //retourne le type de l expression initiale

    Type Typesouhaite = this.type.verifyType(compiler); //retourne le type souhaite

    boolean Castestvalide = !exprType.isVoid() && compiler.environmentType.castCompatible( Typesouhaite,exprType) ;
    if (!Castestvalide ) {
    throw new ContextualError(
    "Le type initial (" + exprType + ") ne peut pas se transformer en (" + Typesouhaite +")",
    this.getLocation()
    );
    }
    this.setType(Typesouhaite);
    this.type.setType(Typesouhaite);
    this.expr.setType(exprType); 
    return Typesouhaite;
    }


    @Override
    public void decompile(IndentPrintStream s) {
        s.print("(");
        type.decompile(s);
        s.print(") (");
        expr.decompile(s);
        s.print(")");
    }


    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.type.prettyPrint(s, prefix, false);
        this.expr.prettyPrint(s, prefix, true);
    }

    /**
     * Génère le code machine pour effectuer le cast explicite.
     * @param compiler Le compilateur contenant les instructions de code machine.
     * @param op Le registre dans lequel l'adresse de l'objet casté sera stocké.
     */
    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister op) {
        this.expr.codeGenExpr(compiler, op);

        Type type = this.getType();
        Type var = this.expr.getType();

        if (!type.sameType(var)) {
            if (type.isFloat() && var.isInt()) {
                compiler.addInstruction(new FLOAT(op, op)); 
            } else if (type.isInt() && var.isFloat()) {
                compiler.addInstruction(new INT(op, op)); 
            } else if((type.isClass() && var.isClassOrNull())){
                compiler.addInstruction(new CMP(new NullOperand(), op));
                compiler.addInstruction(new BEQ(new Label("Cast_Possible" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
                GPRegister R = compiler.getGestionReg().getRegistreLibre();
                compiler.addInstruction(new LOAD(new RegisterOffset(0, op),R));
                compiler.addLabel(new Label("Cast_Check" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine()));
                GPRegister R2 = compiler.getGestionReg().getRegistreLibre();
                compiler.addInstruction(new LEA(this.type.getClassDefinition().getOperand(), R2));
                compiler.addInstruction(new CMP(R,R2));
                compiler.addInstruction(new BEQ(new Label("Cast_Possible" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
                compiler.addInstruction(new CMP(new NullOperand(),R));
                compiler.addInstruction(new BEQ(new Label("Cast_Not_Possible" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine() )));
                compiler.addInstruction(new LOAD(new RegisterOffset(0, R),R));
                compiler.addInstruction(new BRA(new Label ("Cast_Check" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine())));
                compiler.addLabel(new Label("Cast_Not_Possible"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine()));
                compiler.addInstruction(new WSTR ("Erreur : Cast non possible"));
                compiler.addInstruction(new WNL());
                compiler.addInstruction(new ERROR());                
                compiler.addLabel(new Label("Cast_Possible" + this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine()));
                compiler.addLabel(new Label("Cast_End"+this.getLocation().getLine()+ "."+this.getLocation().getPositionInLine()));
                compiler.getGestionReg().libererRegistre(R.getNumber());
                compiler.getGestionReg().libererRegistre(R2.getNumber());
                
            } else{
                throw new UnsupportedOperationException("Cast from " + var + " to " + type + " is not supported.");
            }
        }
        
    }

}
