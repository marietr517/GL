package fr.ensimag.deca.tree;

import java.io.PrintStream;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.context.*;
/**
 * Représente le corps d'une méthode dans un programme Deca.
 *
 * Le corps d'une méthode peut contenir :
 * - Une liste de déclarations de variables locales.
 * - Une liste d'instructions.
 *
 * Cette classe gère :
 * - La vérification contextuelle des déclarations et instructions.
 * - La génération de code pour l'exécution du corps de la méthode.
 * 
 * @see AbstractMethodBody
 * @see ListDeclVar
 * @see ListInst
 * 
 * @author gl54
 * @date 01/01/2025
 */

public class MethodBody extends AbstractMethodBody {
    

	private ListDeclVar listDeclVar;
	private ListInst listInst;
	/**
     * Constructeur pour le corps d'une méthode.
     *
     * @param listDeclVar Liste des déclarations de variables locales.
     * @param listInst    Liste des instructions de la méthode.
     */
	public MethodBody(ListDeclVar listDeclVar, ListInst listInst)
	{
		this.listDeclVar=listDeclVar;
		this.listInst=listInst;
	}

    @Override
    public void decompile(IndentPrintStream s) {
        s.println(" {");
        s.indent();
        listDeclVar.decompile(s);
        listInst.decompile(s);
        s.unindent();
        s.println("}");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.listDeclVar.prettyPrint(s, prefix, false);
		this.listInst.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        listInst.iter(f);
		listDeclVar.iter(f);
    }
    /**
     * Vérifie le corps de la méthode.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Vérifie que les déclarations de variables locales sont valides.
     * - Vérifie que les instructions respectent les règles contextuelles, y compris
     *   le type de retour de la méthode.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param env      L'environnement local pour les variables.
     * @param classdef La définition de la classe contenant la méthode.
     * @param returnt  Le type de retour attendu pour la méthode.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
    @Override
	public void verifyMethodBody(DecacCompiler compiler,EnvironmentExp env,ClassDefinition classdef,Type returnt)
		    throws ContextualError{
		this.listDeclVar.verifyListDeclVariable(compiler,env,classdef);
        this.listInst.verifyListInst(compiler, env, classdef,returnt);
	}
    /**
     * Génère le code pour le corps de la méthode.
     *
     * Cette méthode génère le code pour :
     * - Les déclarations de variables locales (allocation d'espace mémoire).
     * - Les instructions de la méthode.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    @Override
    public void codeGenMethodBody(DecacCompiler compiler){
        this.listDeclVar.codeGenDecl(compiler);
        this.listInst.codeGenListInst(compiler);
    }


}
