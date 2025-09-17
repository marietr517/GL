package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.ErrorHandler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.LabelOperand;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.BRA;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.POP;
import fr.ensimag.ima.pseudocode.instructions.PUSH;
import fr.ensimag.ima.pseudocode.instructions.RTS;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.TSTO;

import org.apache.log4j.Logger;

/**
 * Représente une liste de déclarations de classes.
 *
 * Cette classe gère :
 * - La vérification contextuelle des classes (passes 1, 2, et 3).
 * - La génération des tables des méthodes pour chaque classe.
 * - La génération des corps des méthodes, y compris la méthode `equals` de la classe `Object`.
 * 
 * @see AbstractDeclClass
 * @see TreeList
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class ListDeclClass extends TreeList<AbstractDeclClass> {
    private static final Logger LOG = Logger.getLogger(ListDeclClass.class);
    

    @Override
    public void decompile(IndentPrintStream s) {
        for (AbstractDeclClass c : getList()) {
            c.decompile(s);
            s.println();
        }
    }

    /**
     * Pass 1 of [SyntaxeContextuelle]
     */
    void verifyListClass(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClass: start");
        for (AbstractDeclClass c : getList()) {
            c.verifyClass(compiler);
        }
        LOG.debug("verify listClass: end");
    }

    /**
     * Pass 2 of [SyntaxeContextuelle]
     */
    public void verifyListClassMembers(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClassMembers: start");
        for (AbstractDeclClass c : getList()) {
            c.verifyClassMembers(compiler);
        }
        LOG.debug("verify listClassMembers: end");
    }
    
    /**
     * Pass 3 of [SyntaxeContextuelle]
     */
    public void verifyListClassBody(DecacCompiler compiler) throws ContextualError {
        LOG.debug("verify listClassMembersBody: start");
        for (AbstractDeclClass c : getList()) {
            c.verifyClassBody(compiler);
        }
        LOG.debug("verify listClassMembersBody: end");
    }

    /**
     * Génère les tables des méthodes pour chaque classe.
     *
     * Cette méthode initialise la table des méthodes de la classe `Object`, puis parcourt
     * toutes les classes pour générer leurs tables respectives.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */

    public void codeGenMethodTableListClass(DecacCompiler compiler) {
    	compiler.addComment("Construction des tables des methodes");
    	 // Initialisation pour la classe Object
        compiler.addComment("table de méthode object");
        ClassDefinition defClass=(ClassDefinition)compiler.getEnvType().defOfType(compiler.createSymbol("Object"));
        compiler.getGestionReg().incrementeGB();
        compiler.getGestionPile().incrementerTaille();
        compiler.getGestionPile().incrementerTaille();
        defClass.buildMethodTable();
        // Stocke les informations de la classe Object
        defClass.setOperand(new RegisterOffset(1,Register.GB));
        compiler.addInstruction(new LOAD(new NullOperand(),Register.R0));
        compiler.addInstruction(new STORE(Register.R0,defClass.getOperand()));
        MethodDefinition methode=(MethodDefinition)defClass.getMembers().getenvExp().get(compiler.createSymbol("equals"));
        methode.setLabel(new Label("code.Object.equals"));
    	compiler.getGestionReg().incrementeGB();
    	compiler.addInstruction(new LOAD(new LabelOperand(methode.getLabel()), Register.R0));
    	compiler.addInstruction(new STORE(Register.R0, new RegisterOffset(compiler.getGestionReg().getGB(), Register.GB)));
        // Génère les tables pour les autres classes
    	for(AbstractDeclClass classe : this.getList()) {
    		classe.codeGenMethodTableClass(compiler);
    	}
    }
    /**
     * Génère le code pour les corps des méthodes de chaque classe.
     *
     * Cette méthode inclut également la génération du code pour la méthode
     * `equals` de la classe `Object`.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */

    public void codeGenMethodBody(DecacCompiler compiler) {
         // Génère le code de la méthode equals pour Object
        this.codeEquals(compiler);
        // Génère le code des méthodes pour les autres classes
        for(AbstractDeclClass classe : this.getList()) {
    		classe.codeGenMethodBody(compiler);
    	}

    }
    /**
     * Génère le code de la méthode `equals` pour la classe `Object`.
     *
     * Cette méthode compare les adresses de deux objets pour déterminer
     * s'ils sont égaux.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    public void codeEquals(DecacCompiler compiler){
        compiler.addComment("code de la méthode equals de la classe Object");
        compiler.addLabel(new Label("code.Object.equals"));
        compiler.addInstruction(new TSTO(1));
        Label pilepleine = new Label("pile_pleine");
		ErrorHandler.addErrorLabel(compiler,pilepleine,"la pile est pleine");
        compiler.addInstruction(new BOV(pilepleine));
        compiler.addInstruction(new PUSH(GPRegister.getR(2)));
        compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), GPRegister.getR(2)));
        compiler.addInstruction(new LOAD(new RegisterOffset(-3, GPRegister.LB), Register.R0));
        compiler.addInstruction(new CMP(GPRegister.getR(2), Register.R0));
        compiler.addInstruction(new BEQ(new Label("object.EqualTrue")));
        compiler.addInstruction(new LOAD(0, GPRegister.R0));
        compiler.addInstruction(new BRA(new Label("equals.End")));
        compiler.addLabel(new Label("object.EqualTrue"));
        compiler.addInstruction(new LOAD(1, GPRegister.R0));
        compiler.addLabel(new Label("equals.End"));
        compiler.addInstruction(new POP(GPRegister.getR(2)));
		compiler.addInstruction(new RTS());

    }

}