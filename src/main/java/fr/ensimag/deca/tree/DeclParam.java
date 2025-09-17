package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ParamDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.context.TypeDefinition;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.Register;
import fr.ensimag.ima.pseudocode.RegisterOffset;
/**
 * Classe représentant une déclaration de paramètre dans une méthode.
 *
 * Cette classe implémente les étapes nécessaires pour vérifier contextuellement
 * un paramètre et préparer ses informations pour la génération de code.
 * 
 * @see AbstractDeclParam
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class DeclParam extends AbstractDeclParam{
    private AbstractIdentifier name;
	private AbstractIdentifier type;
    private int index;

    /**
     * Constructeur pour une déclaration de paramètre.
     *
     * @param type Le type du paramètre (exemple : int, float).
     * @param name Le nom du paramètre.
     */
    public DeclParam(AbstractIdentifier type , AbstractIdentifier name)
	{
		this.type=type;
		this.name=name;

	}
     /**
     * Vérifie la déclaration d'un paramètre.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Vérifie que le type du paramètre est valide (pas `void`).
     * - Associe une définition au paramètre, incluant sa localisation dans la pile.
     * - Prépare les informations nécessaires pour la génération de code.
     *
     * @param compiler Le compilateur Deca utilisé pour la vérification.
     * @param index    L'index du paramètre dans la liste des paramètres.
     * @return Le type du paramètre vérifié.
     * @throws ContextualError Si le type est invalide (ex. `void`).
     */
    public  Type verifyParam(DecacCompiler compiler, int index )
            throws ContextualError{
        Type type=this.type.verifyType(compiler);
        if (type.isVoid()){
            throw new   ContextualError("type de parametre ne doit pas etre void", this.getLocation());
        }
        ParamDefinition def=new ParamDefinition(type,this.getLocation());
        this.type.setType(type);
        this.name.setType(type);
        this.name.setDefinition(def);
        this.index=index;
        //on garde l'adresse du paramètre pour utilisation dans le codegen
        def.setOperand(new RegisterOffset(-2 -index, Register.LB));
        this.type.setDefinition(new TypeDefinition(type,this.getLocation()));
        return type;
	}

    /**
     * Ajoute le paramètre à l'environnement courant.
     *
     * Cette méthode vérifie que le nom du paramètre est unique
     * dans l'environnement des expressions courant.
     *
     * @param compiler   Le compilateur Deca utilisé pour la vérification.
     * @param currentEnv L'environnement courant des expressions.
     * @throws ContextualError Si le nom du paramètre est déjà défini.
     */

    public  void verifyParamBody(DecacCompiler compiler,EnvironmentExp currentEnv)
            throws ContextualError{
                try{
                currentEnv.declare(this.name.getName(),this.name.getExpDefinition());
                } 
                catch(DoubleDefException e){
                    throw new ContextualError("paramètre defini deux fois", getLocation());
                }
            }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        	this.type.prettyPrint(s,prefix, false);
			this.name.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
		name.iter(f);
    }

    
   
    public void decompile(IndentPrintStream s) {
        type.decompile(s);
        s.print(" ");
        name.decompile(s);
    }

}
