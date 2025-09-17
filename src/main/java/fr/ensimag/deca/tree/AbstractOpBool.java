package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;

/**
 *
 * @author gl54
 * @date 01/01/2025
 */
public abstract class AbstractOpBool extends AbstractBinaryExpr {

    public AbstractOpBool(AbstractExpr leftOperand, AbstractExpr rightOperand) {
        super(leftOperand, rightOperand);
    }
    /**
     * Vérifie les types des opérandes de l'opération logique dans le contexte donné.
     *
     * Cette méthode s'assure que :
     * 1. Les deux opérandes sont de type `boolean`.
     * 2. Aucun des opérandes n'est un appel de méthode invalide.
     *
     * @param compiler      Le compilateur Deca utilisé pour la vérification.
     * @param localEnv      L'environnement local contenant les variables et méthodes visibles.
     * @param currentClass  La classe courante (peut être null dans le contexte du main).
     * @return Le type résultant de l'opération (`boolean` si la vérification réussit).
     * @throws ContextualError Si les types des opérandes sont incompatibles ou
     *         si un opérande est un appel de méthode invalide.
     */
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                        /** vérifier les types des deux opérandes */
                        Type type1 = this.getLeftOperand().verifyExpr(compiler, localEnv, currentClass);
                        Type type2 = this.getRightOperand().verifyExpr(compiler, localEnv, currentClass);
                        //cas ou l'un des opérandes est un appel invalide à une méthode
                        if (this.getLeftOperand() instanceof Identifier){
                            if(((Identifier)this.getLeftOperand()).getDefinition().isMethod()){
                                throw new ContextualError("appel à une méthode invalide ", getLocation());
                            }
                        }
                        if (this.getRightOperand() instanceof Identifier){
                            if(((Identifier)this.getRightOperand()).getDefinition().isMethod()){
                                throw new ContextualError("appel à une méthode invalide ", getLocation());
                            }
                        }
                        if (type1.isBoolean() && type2.isBoolean()){
                            this.setType(type1);
                            return type1;
                        } else {
                            throw new ContextualError("types incompatibles !", getLocation());
                        }
                }
    
}
