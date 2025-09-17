package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;

/**
 * Class declaration.
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractDeclClass extends Tree {

    /**
     * Pass 1 of [SyntaxeContextuelle]. Verify that the class declaration is OK
     * without looking at its content.
     */
    protected abstract void verifyClass(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Pass 2 of [SyntaxeContextuelle]. Verify that the class members (fields and
     * methods) are OK, without looking at method body and field initialization.
     */
    protected abstract void verifyClassMembers(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Pass 3 of [SyntaxeContextuelle]. Verify that instructions and expressions
     * contained in the class are OK.
     */
    protected abstract void verifyClassBody(DecacCompiler compiler)
            throws ContextualError;

    /**
     * Génère la table des méthodes associée à cette classe.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    protected abstract void codeGenMethodTableClass(DecacCompiler compiler) ;

     /**
     * Génère le corps des méthodes définies dans cette classe.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    public abstract void codeGenMethodBody(DecacCompiler compiler);

}
