package fr.ensimag.deca.tree;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
/**
 * Classe abstraite représentant la déclaration d'un paramètre dans une méthode.
 *
 * Cette classe fait partie de l'arbre de syntaxe abstrait (AST) pour le compilateur Deca.
 * Elle définit les méthodes abstraites nécessaires pour la vérification contextuelle
 * d'un paramètre, notamment sa déclaration et son corps.
 * 
 * @author gl54
 */
public abstract class AbstractDeclParam extends Tree{
    
    /**
     * Passe 2 : Vérifie la déclaration d'un paramètre dans une méthode.
     *
     * Cette méthode valide la déclaration d'un paramètre en effectuant les vérifications suivantes :
     * - S'assure que le type du paramètre est valide et non `void`.
     * - Prépare les informations nécessaires pour le paramètre, comme sa définition et son emplacement mémoire.
     *
     * @param compiler Le compilateur Deca contenant les informations globales, comme les types.
     * @param index    L'indice du paramètre dans la liste des paramètres de la méthode.
     * @return Le type du paramètre vérifié.
     * @throws ContextualError Si une erreur contextuelle est détectée, par exemple :
     *                         - Type invalide.
     *                         - Nom de paramètre déjà utilisé.
     */
    public abstract Type verifyParam(DecacCompiler compiler,int index) throws ContextualError;

    /**
     * Passe 3 : Ajoute le paramètre à l'environnement local des expressions.
     *
     * Cette méthode vérifie que le nom du paramètre est unique dans l'environnement courant
     * et ajoute sa définition dans cet environnement.
     *
     * @param compiler   Le compilateur Deca utilisé pour la vérification.
     * @param currentEnv L'environnement local dans lequel le paramètre est déclaré.
     * @throws ContextualError Si une erreur contextuelle est détectée, par exemple :
     *                         - Nom de paramètre déjà déclaré dans l'environnement courant.
     */

    public  abstract void verifyParamBody(DecacCompiler compiler,EnvironmentExp currentEnv) throws ContextualError;
}
