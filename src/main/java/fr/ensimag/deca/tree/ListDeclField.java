package fr.ensimag.deca.tree;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.context.ClassDefinition;

public class ListDeclField extends TreeList<AbstractDeclField> {
	


    /**
     * Passe 2 : Vérifie chaque champ de la liste et calcule le nombre total de champs.
     *
     * Cette méthode effectue les étapes suivantes pour chaque champ de la liste :
     * - Valide que le champ est correctement défini (type valide, visibilité, etc.).
     * - Détermine l'indice du champ dans la classe (incluant les champs hérités).
     * 
     * @param compiler  Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param defclasse La définition de la classe contenant ces champs.
     * @return Le nombre de champs déclarés dans cette liste.
     * @throws ContextualError Si une erreur contextuelle est détectée (exemple : type invalide, doublon).
     */
	
	public  int verifyListField(DecacCompiler compiler,ClassDefinition defclasse )
            throws ContextualError{
		int nbfield=0;
		for(AbstractDeclField field : this.getList())
		{   nbfield++;
			field.verifyField(compiler,nbfield+defclasse.getSuperClass().getNumberOfFields(),defclasse);	
		}
		return nbfield;
	}

	    /**
     * Passe 3 : Vérifie le corps de chaque champ de la liste.
     *
     * Cette méthode vérifie les initialisations et les valeurs associées aux champs
     * dans le contexte d'une définition de classe.
     *
     * @param compiler  Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param defclasse La définition de la classe contenant ces champs.
     * @throws ContextualError Si une erreur contextuelle est détectée (exemple : initialisation invalide).
     */

	public  void verifyListFieldBody(DecacCompiler compiler,ClassDefinition defclasse )
            throws ContextualError{
		for(AbstractDeclField field : this.getList())
		{ 
			field.verifyFieldBody(compiler,defclasse);	
		}
	}


    @Override
    public void decompile(IndentPrintStream s) {
		for (AbstractDeclField f : this.getList()){
			f.decompile(s);
			s.println();
		}
    }
}    

	