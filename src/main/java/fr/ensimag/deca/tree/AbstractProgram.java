package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;

/**
 * Entry point for contextual verifications and code generation from outside the package.
 * 
 * @author gl54
 * @date 01/01/2025
 *
 */
public abstract class AbstractProgram extends Tree {
    /**
     * Cette méthode effectue les étapes nécessaires pour s'assurer que :
     * - Les déclarations de classes, variables et méthodes sont valides.
     * - Les instructions du programme respectent les règles contextuelles.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer la vérification contextuelle.
     * @throws ContextualError Si des erreurs contextuelles sont détectées.
     */
    public abstract void verifyProgram(DecacCompiler compiler) throws ContextualError;
     /**
     * Cette méthode traduit les déclarations et instructions du programme en code machine
     * en utilisant les fonctionnalités offertes par le compilateur Deca.
     * 
     * La génération de code suppose que le programme a été vérifié sans erreurs contextuelles
     * préalablement à son exécution.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    public abstract void codeGenProgram(DecacCompiler compiler) ;

}
