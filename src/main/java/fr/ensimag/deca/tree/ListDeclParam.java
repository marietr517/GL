package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import java.util.*;

public class ListDeclParam extends TreeList<AbstractDeclParam>{
    /**
     * Passe 2 : Vérifie chaque paramètre de la liste et génère la signature associée.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Valide le type de chaque paramètre en appelant `verifyParam` sur chacun d'eux.
     * - Ajoute chaque type valide à une signature qui sera utilisée pour définir la méthode.
     * 
     * @param compiler Le compilateur Deca contenant les informations globales (types, environnement).
     * @return Une instance de `Signature` contenant les types des paramètres dans l'ordre.
     * @throws ContextualError Si une erreur contextuelle est détectée (exemple : type invalide).
     */
    public  Signature verifyListParam(DecacCompiler compiler )
            throws ContextualError{
        Signature signature=new Signature();
        int index=1;
		for(AbstractDeclParam param : this.getList())
		{   
            Type type=param.verifyParam(compiler,index);
            signature.add(type);
            index++;
        
        }
        return signature;
	}
    /**
     * Passe 3 : Vérifie le corps de chaque paramètre et l'ajoute à l'environnement local.
     *
     * Cette méthode assure que :
     * - Chaque paramètre est correctement ajouté à l'environnement courant.
     * - Aucun doublon de nom de paramètre n'est présent dans l'environnement.
     * 
     * @param compiler   Le compilateur Deca utilisé pour la vérification.
     * @param currentEnv L'environnement courant dans lequel les paramètres sont ajoutés.
     * @throws ContextualError Si une erreur contextuelle est détectée (par exemple, nom de paramètre en double).
     */

    public  void verifyListParamBody(DecacCompiler compiler,EnvironmentExp currentEnv)
            throws ContextualError{
		for(AbstractDeclParam param : this.getList())
		{   
            param.verifyParamBody(compiler,currentEnv);
        }
	}

    @Override
    public void decompile(IndentPrintStream s) {
        Iterator<AbstractDeclParam> it = this.getList().iterator();
        while(it.hasNext()){
            it.next().decompile(s);
            if(it.hasNext()){
                s.print(", ");
            }
        }
    }
}
