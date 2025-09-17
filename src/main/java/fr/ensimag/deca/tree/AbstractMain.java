package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;

/**
 * Main block of a Deca program.
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractMain extends Tree {
    /**
     *
     * Cette méthode est responsable de produire le code correspondant aux
     * déclarations de variables locales et aux instructions du bloc principal.
     *
     * @param compiler Le compilateur Deca utilisé pour générer le code.
     */

    protected abstract void codeGenMain(DecacCompiler compiler);


    /**
     * Implements non-terminal "main" of [SyntaxeContextuelle] in pass 3 
     */
    protected abstract void verifyMain(DecacCompiler compiler) throws ContextualError;
}
