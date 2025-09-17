package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.instructions.*;
import java.io.PrintStream;
import org.apache.commons.lang.Validate;
import org.apache.log4j.Logger;

/**
 * Représente un programme complet en Deca.
 *
 * Cette classe inclut :
 * - Une liste de déclarations de classes.
 * - Un bloc principal contenant les instructions principales du programme.
 * 
 * Elle gère :
 * - La vérification contextuelle des classes et du bloc principal.
 * - La génération de code pour les tables des méthodes, les corps des classes, et le bloc principal.
 * - La décompilation pour obtenir une représentation textuelle lisible du programme.
 * 
 * @see AbstractProgram
 * @see ListDeclClass
 * @see AbstractMain
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class Program extends AbstractProgram {
    private static final Logger LOG = Logger.getLogger(Program.class);
    
     /**
     * Constructeur pour un programme complet.
     *
     * @param classes La liste des déclarations de classes.
     * @param main    Le bloc principal du programme.
     */
    public Program(ListDeclClass classes, AbstractMain main) {
        Validate.notNull(classes);
        Validate.notNull(main);
        this.classes = classes;
        this.main = main;
    }
     /**
     * Retourne la liste des classes déclarées dans le programme.
     *
     * @return Les déclarations de classes.
     */
    public ListDeclClass getClasses() {
        return classes;
    }
    /**
     * Retourne le bloc principal du programme.
     *
     * @return Le bloc principal.
     */
    public AbstractMain getMain() {
        return main;
    }

    private ListDeclClass classes;
    private AbstractMain main;

    /**
     * Vérifie le programme dans son ensemble (passes 1, 2, et 3).
     *
     * Cette méthode effectue les étapes suivantes :
     * - Passe 1 : Vérifie la déclaration des classes.
     * - Passe 2 : Vérifie les membres des classes.
     * - Passe 3 : Vérifie les corps des classes et les instructions du bloc principal.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer les vérifications.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
    @Override
    public void verifyProgram(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify program: start");
        // Vérification des déclarations de classes
        this.classes.verifyListClass(compiler);
        // Vérification des membres des classes
        this.classes.verifyListClassMembers(compiler);
        // Vérification des corps des classes
        this.classes.verifyListClassBody(compiler);
        // Vérification du bloc principal
        this.main.verifyMain(compiler);
        LOG.debug("verify program: end");
    }
    /**
     * Génère le code du programme complet.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Génération des tables des méthodes pour toutes les classes.
     * - Génération du code du bloc principal.
     * - Génération des corps des méthodes des classes.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    @Override
    public void codeGenProgram(DecacCompiler compiler) {
        // Génération des tables des méthodes pour les classes
        classes.codeGenMethodTableListClass(compiler);
        compiler.addComment("Main program");
        // Génération du code pour le bloc principal
        main.codeGenMain(compiler);
        // Ajout de l'instruction HALT à la fin du bloc principal
        compiler.addInstruction(new HALT());
        compiler.addComment("End Main program");
        // Génération des corps des méthodes des classes
        classes.codeGenMethodBody(compiler);
        
    }

    @Override
    public void decompile(IndentPrintStream s) {
        getClasses().decompile(s);
        getMain().decompile(s);
    }
    
    @Override
    protected void iterChildren(TreeFunction f) {
        classes.iter(f);
        main.iter(f);
    }
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        classes.prettyPrint(s, prefix, false);
        main.prettyPrint(s, prefix, true);
    }
}
