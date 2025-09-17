package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * Représente le bloc principal d'un programme Deca.
 *
 * Le bloc principal contient :
 * - Une liste de déclarations de variables locales.
 * - Une liste d'instructions à exécuter.
 *
 * Cette classe gère :
 * - La vérification contextuelle des déclarations et instructions du bloc principal.
 * - La génération de code pour exécuter le contenu du bloc principal.
 *
 * @see AbstractMain
 * @see ListDeclVar
 * @see ListInst
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class Main extends AbstractMain {
    private static final Logger LOG = Logger.getLogger(Main.class);
    
    private ListDeclVar declVariables;
    private ListInst insts;
    public Main(ListDeclVar declVariables,
            ListInst insts) {
        Validate.notNull(declVariables);
        Validate.notNull(insts);
        this.declVariables = declVariables;
        this.insts = insts;
    }
    /**
     * Vérifie le bloc principal dans le cadre de la passe 3 de la vérification contextuelle.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Crée un environnement d'expression local pour le bloc principal.
     * - Vérifie les déclarations de variables dans cet environnement.
     * - Vérifie les instructions dans cet environnement.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer les vérifications.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */

    @Override
    protected void verifyMain(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify Main: start");
        // A FAIRE: Appeler méthodes "verify*" de ListDeclVarSet et ListInst.
        // Vous avez le droit de changer le profil fourni pour ces méthodes
        // (mais ce n'est à priori pas nécessaire).
        //ici on devra creer un env exp pour le main  non ?????            ??????
        try {
            EnvironmentExp mainEnv = new EnvironmentExp(null);
            this.declVariables.verifyListDeclVariable(compiler, mainEnv, null);
            this.insts.verifyListInst(compiler, mainEnv, null,null);
        }catch (ContextualError ce) {throw ce;}
        LOG.debug("verify Main: end");
    }
     /**
     * Génère le code pour le bloc principal.
     *
     * Cette méthode génère le code pour :
     * - Les déclarations de variables locales.
     * - Les instructions du bloc principal.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */

    @Override
    protected void codeGenMain(DecacCompiler compiler) {
        // A FAIRE: traiter les déclarations de variables.
        //declVariables.codeGenListDeclVar(compiler);   //cette fonction est à définir !!!
        compiler.addComment("Beginning of main instructions:");
        declVariables.codeGenDecl(compiler);
        insts.codeGenListInst(compiler);
    }
    
    @Override
    public void decompile(IndentPrintStream s) {
        s.println("{");
        s.indent();
        declVariables.decompile(s);
        insts.decompile(s);
        s.unindent();
        s.println("}");
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        declVariables.iter(f);
        insts.iter(f);
    }
 
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        declVariables.prettyPrint(s, prefix, false);
        insts.prettyPrint(s, prefix, true);
    }
}
