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
 * @author gl54
 * @date 01/01/2025
 */
/**
 * Représente une initialisation explicite d'une variable ou d'un champ.
 *
 * Une initialisation contient :
 * - Une expression assignée à une variable ou un champ lors de sa déclaration.
 *
 * Cette classe gère :
 * - La vérification contextuelle de l'expression utilisée pour l'initialisation.
 * - La décompilation de l'initialisation pour produire une représentation textuelle.
 * - La validation que la variable ou le champ est bien initialisé.
 *
 * @see AbstractInitialization
 * @see AbstractExpr
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class Initialization extends AbstractInitialization {

    public AbstractExpr getExpression() {
    return expression;
    }

    private AbstractExpr expression;

    public void setExpression(AbstractExpr expression) {
    Validate.notNull(expression);
    this.expression = expression;
    }

    public Initialization(AbstractExpr expression) {
    Validate.notNull(expression);
    this.expression = expression;
    }
    /**
         * Vérifie l'initialisation dans le cadre de la passe 3 de la vérification contextuelle.
         *
         * Cette méthode effectue les étapes suivantes :
         * - Vérifie que l'expression est valide dans l'environnement local.
         * - Vérifie la compatibilité du type de l'expression avec le type de la variable ou du champ.
         *
         * @param compiler     Le compilateur Deca utilisé pour effectuer les vérifications.
         * @param t            Le type de la variable ou du champ à initialiser.
         * @param localEnv     L'environnement local pour les vérifications.
         * @param currentClass La définition de la classe courante (null dans le main).
         * @throws ContextualError Si l'expression est invalide ou si le type est incompatible.
         */
    @Override
        protected void verifyInitialization(DecacCompiler compiler, Type t,
        EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
            if(expression instanceof Identifier){
                Identifier ident = (Identifier) expression;
                //vérifier si l'identificateur existe dans localenv
                if(localEnv.get(ident.getName()) == null){
                    throw new ContextualError("Identificateur " + ident.getName() + " inconnu dans cet environnement local", getLocation());
                }
                //vérifier si l'identificateur est une méthode
                if(localEnv.get(ident.getName()).isMethod() ){
                    throw new ContextualError("on n'initialise pas avec une méthode ", getLocation());
                }
            }

            this.expression = this.expression.verifyRValue(compiler, localEnv, currentClass, t);
        }


    @Override
    public void decompile(IndentPrintStream s) {
    s.print(" = ");
    this.expression.decompile(s);
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
    expression.iter(f);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    expression.prettyPrint(s, prefix, true);
    }
    @Override
    public  boolean estInitialise(){
        return true ;
    }
}


