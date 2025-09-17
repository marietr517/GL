package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.tools.IndentPrintStream;
/**
 * Représente une liste de déclarations de méthodes pour une classe.
 *
 * Cette classe gère :
 * - La vérification contextuelle des méthodes déclarées dans une classe.
 * - La gestion des redéfinitions de méthodes héritées.
 * - La création d'environnements locaux pour chaque méthode lors de la vérification.
 * 
 * @see AbstractDeclMethod
 * @see TreeList
 * @see ClassDefinition
 * 
 * @author gl54
 * @date 01/01/2025
 */

public class ListDeclMethod extends TreeList<AbstractDeclMethod> {
    /**
     * Passe 2 : Vérifie les déclarations de méthodes dans la liste.
     *
     * Cette méthode effectue les étapes suivantes pour chaque méthode de la liste :
     * - Vérifie si la méthode est correctement déclarée dans la classe.
     * - Gère les redéfinitions de méthodes héritées.
     * - Incrémente le compteur de méthodes uniquement pour les nouvelles méthodes.
     * 
     * @param compiler  Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param defclasse La définition de la classe contenant ces méthodes.
     * @return Le nombre total de nouvelles méthodes définies dans cette classe.
     * @throws ContextualError Si une erreur contextuelle est détectée (exemple : signature incompatible).
     */
    public  int verifyListMethod(DecacCompiler compiler,ClassDefinition defclasse )
            throws ContextualError{
		int nbMethod=0;
		for(AbstractDeclMethod method : this.getList())
		{  
			boolean testredef=method.verifyMethod(compiler,nbMethod+defclasse.getSuperClass().getNumberOfMethods(),defclasse);
			if (!testredef){
				nbMethod++;
			}
		}
		return nbMethod;
	}
	/**
     * Passe 3 : Vérifie les corps des méthodes.
     *
     * Cette méthode crée un environnement local pour chaque méthode, qui inclut les
     * membres de la classe courante, et vérifie les instructions contenues dans le corps
     * de chaque méthode.
     * 
     * @param compiler  Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param defclasse La définition de la classe contenant ces méthodes.
     * @throws ContextualError Si une erreur contextuelle est détectée dans le corps d'une méthode.
     */
	public  void verifyListMethodBody(DecacCompiler compiler,ClassDefinition defclasse )
            throws ContextualError{
		 
			for(AbstractDeclMethod method : this.getList())
			{   
				 // Crée un environnement local pour la méthode (basé sur les membres de la classe)
				EnvironmentExp envmethode=new EnvironmentExp(defclasse.getMembers()); 
				// Vérifie le corps de la méthode
				method.verifyMethodBody(compiler,envmethode,defclasse);
					
			}
	}
    @Override
    public void decompile(IndentPrintStream s) {
		for(AbstractDeclMethod m : this.getList()){
			m.decompile(s);
			s.println();
		}
    }


}
