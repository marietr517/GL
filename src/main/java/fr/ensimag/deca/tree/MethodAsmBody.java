package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.InlinePortion;
import fr.ensimag.deca.context.*;

/**
 * Représente un corps de méthode en assembleur dans un programme Deca.
 *
 * Cette classe permet de définir une méthode dont le corps est directement fourni sous forme
 * d'instructions assembleur spécifiées par une chaîne de caractères.
 *
 * @see AbstractMethodBody
 * @see StringLiteral
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class MethodAsmBody extends AbstractMethodBody {
    private StringLiteral inst;

    /**
     * Constructeur pour un corps de méthode en assembleur.
     *
     * @param string Chaîne contenant les instructions assembleur.
     */
    public MethodAsmBody(StringLiteral string)
	{
		this.inst=string;
	}

	@Override
    public void decompile(IndentPrintStream s) {
        s.print(" asm(");
        inst.decompile(s);
        s.println(");");
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.inst.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        inst.iter(f);
    }
     /**
     * Vérifie le corps de la méthode en assembleur.
     *
     * Cette méthode vérifie que la chaîne contenant les instructions assembleur
     * est bien formée (par exemple, qu'il s'agit bien d'un littéral valide).
     *
     * @param compiler  Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param env       L'environnement local pour les variables.
     * @param classdef  La définition de la classe contenant la méthode.
     * @param returnt   Le type de retour attendu pour la méthode.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
	@Override
	public  void verifyMethodBody(DecacCompiler compiler,EnvironmentExp env,ClassDefinition classdef,Type returnt) throws ContextualError{

        inst.verifyExpr(compiler, env, classdef);
    };
     /**
     * Génère le code pour le corps de méthode en assembleur.
     *
     * Cette méthode ajoute directement les instructions assembleur dans le programme
     * en les extrayant de la chaîne `inst`.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     */
    @Override
    public void codeGenMethodBody(DecacCompiler compiler){
        compiler.add(new InlinePortion(inst.getValue().substring(1, inst.getValue().length() - 1)));

    }

}
