package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * Print statement (print, println, ...).
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractPrint extends AbstractInst {

    private boolean printHex;
    private ListExpr arguments = new ListExpr();
    
    abstract String getSuffix();

    public AbstractPrint(boolean printHex, ListExpr arguments) {
        Validate.notNull(arguments);
        this.arguments = arguments;
        this.printHex = printHex;
    }

    public ListExpr getArguments() {
        return arguments;
    }
        /**
     * Vérifie la validité contextuelle de l'instruction d'affichage.
     *
     * Cette méthode s'assure que :
     * - Les expressions passées en arguments sont valides dans l'environnement donné.
     * - Chaque expression est de type affichable (int, float ou string).
     * 
     * Étapes principales :
     * 1. Parcourt la liste des expressions passées en arguments.
     * 2. Vérifie chaque expression via `verifyExpr` dans l'environnement local, la classe courante et le compilateur.
     * 3. Vérifie que le type de chaque expression est un type affichable (int, float ou string).
     * 4. Met à jour le type de chaque expression pour refléter les résultats de la vérification.
     *
     * @param compiler     Le compilateur Deca utilisé pour effectuer la vérification contextuelle.
     * @param localEnv     L'environnement local dans lequel les expressions sont vérifiées.
     * @param currentClass La définition de la classe courante (null si le contexte est le main).
     * @param returnType   Le type de retour attendu (non utilisé ici, mais requis par la signature de la méthode).
     * @throws ContextualError Si une expression a un type non affichable ou si une autre erreur contextuelle est détectée.
     */
    @Override
    protected void verifyInst(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass, Type returnType)
            throws ContextualError {
        for(AbstractExpr expr:this.getArguments().getList()){
           Type type=expr.verifyExpr(compiler, localEnv, currentClass);
           if(!(type.isFloat()||type.isInt()||type.isString()))
    		{
    			throw new ContextualError(String.format("Le type %s n'est pas affichable", type),this.getLocation());
    		}
            expr.setType(type);
        }
                
    }

    @Override
    protected void codeGenInst(DecacCompiler compiler) {
        for (AbstractExpr a : getArguments().getList()) {
            a.codeGenPrint(compiler,printHex);
        }
    }

    private boolean getPrintHex() {
        return printHex;
    }

    @Override
    public void decompile(IndentPrintStream s) {
        String mot = "print" + getSuffix();
        if (getPrintHex()) {
            mot += "x";
        }
        s.print(mot + "(");
        boolean first = true;
        for (AbstractExpr expr : this.arguments.getList()) {
            if (!first) {
                s.print(", "); 
            }
            expr.decompile(s); 
            first = false;
        }
        s.print(");");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        arguments.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        arguments.prettyPrint(s, prefix, true);
    }

}
