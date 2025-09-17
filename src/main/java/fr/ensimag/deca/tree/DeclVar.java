package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;

import java.io.PrintStream;
import org.apache.commons.lang.Validate;

/**
 * @author gl54
 * @date 01/01/2025
 */

/**
 * Classe représentant une déclaration de variable.
 *
 * Cette classe hérite de `AbstractDeclVar` et implémente les méthodes nécessaires
 * pour vérifier la déclaration contextuellement et générer le code d'initialisation.
 * 
 * @see AbstractDeclVar
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class DeclVar extends AbstractDeclVar {

    final private AbstractIdentifier type;
    final private AbstractIdentifier varName;
    final private AbstractInitialization initialization;

    /**
     * Constructeur pour une déclaration de variable.
     *
     * @param type          Le type de la variable (exemple : int, float).
     * @param varName       Le nom de la variable.
     * @param initialization L'initialisation associée à la variable.
     */
    public DeclVar(AbstractIdentifier type, AbstractIdentifier varName, AbstractInitialization initialization) {
        Validate.notNull(type);
        Validate.notNull(varName);
        Validate.notNull(initialization);
        this.type = type;
        this.varName = varName;
        this.initialization = initialization;
    }

    /**
     * Passe 3 : Vérifie la déclaration de la variable.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Vérifie que le type de la variable est valide et différent de `void`.
     * - Vérifie que le nom de la variable est unique dans l'environnement local.
     * - Vérifie la compatibilité de type entre la variable et son initialisation (si présente).
     *
     * @param compiler     Le compilateur Deca utilisé pour la vérification.
     * @param localEnv     L'environnement local dans lequel la variable est déclarée.
     * @param currentClass La classe courante, ou null si dans le bloc principal.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
    @Override
    protected void verifyDeclVar(DecacCompiler compiler,
            EnvironmentExp localEnv, ClassDefinition currentClass)
            throws ContextualError {
            // vérifier que le type est dans env_type et que le type est différent de void
            Type typevar=this.type.verifyType(compiler);
            if (typevar.isVoid()){
                throw new ContextualError("le type de déclaration ne doit pas etre un void",this.getLocation());
            }
            //vérifier que le nom des variable est unique dans local_env 
            VariableDefinition definition_var;
            try {
                definition_var=new VariableDefinition(typevar, this.varName.getLocation());
                localEnv.declare(this.varName.getName(),definition_var);
                this.varName.setDefinition(definition_var);
                this.varName.setType(typevar);
                this.type.setType(typevar);
            } catch (EnvironmentExp.DoubleDefException e) {
                throw new ContextualError("Le nom de la variable est déjà défini dans l'environnement local", this.getLocation());
            }
            //vérifer la comptabilité de type en cas d'initialisation
            try {
                this.initialization.verifyInitialization(compiler, typevar, localEnv, currentClass);
                } catch (ContextualError e) {
                throw e;
                }
    }

    
    @Override
    public void decompile(IndentPrintStream s) {
        this.type.decompile(s);
        s.print(" ");
        this.varName.decompile(s);
        this.initialization.decompile(s);
        s.println(";");
    }

    @Override
    protected
    void iterChildren(TreeFunction f) {
        type.iter(f);
        varName.iter(f);
        initialization.iter(f);
    }
    
    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        type.prettyPrint(s, prefix, false);
        varName.prettyPrint(s, prefix, false);
        initialization.prettyPrint(s, prefix, true);
    }

      /**
     * Génère le code pour initialiser la variable déclarée.
     *
     * Cette méthode gère :
     * - L'allocation de l'espace mémoire pour la variable dans la pile (méthode) ou dans les données globales.
     * - L'initialisation explicite si une valeur est spécifiée.
     * - L'initialisation par défaut si aucune valeur n'est spécifiée.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code (classe nulle ).
     */
    @Override
    public void codeGenDecl(DecacCompiler compiler){
        VariableDefinition def=this.varName.getVariableDefinition();
        DAddr adresse=null;
        if (compiler.getGestionPile().isInsideMethod()){
            compiler.getGestionReg().incrementeLB();
            compiler.getGestionPile().incrementerTailleMethode(1);
            int offset=compiler.getGestionReg().getLB();
            adresse=new RegisterOffset(offset,Register.LB);
        }
        else {
            compiler.getGestionReg().incrementeGB();
            compiler.getGestionPile().incrementerTaille();
            int offset=compiler.getGestionReg().getGB();
            adresse=new RegisterOffset(offset,Register.GB);
        
        }
        def.setOperand(adresse);
        
        if (!(this.initialization instanceof NoInitialization)) {
            Initialization init = (Initialization) this.initialization;
            GPRegister R = compiler.getGestionReg().getRegistreLibre();
            init.getExpression().codeGenExpr(compiler, R); 
            compiler.addInstruction(new STORE(R, adresse));
            compiler.getGestionReg().libererRegistre(R.getNumber());   
        }
        else {
            if(type.getType().isClass()) {
                GPRegister R = compiler.getGestionReg().getRegistreLibre();
                compiler.addInstruction(new LOAD(new NullOperand(),R));
                compiler.addInstruction(new STORE(R,adresse));
                compiler.getGestionReg().libererRegistre(R.getNumber());   
        }
        
    }


    }
}
