package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.codegen.ErrorHandler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.ClassType;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;

/**
 * Classe représentant une sélection d'attribut dans une classe (ex. this.attribut ou objet.attribut).
 * Permet d'accéder ou de modifier des champs définis dans une classe.
 */
public class Selection extends AbstractLValue {
    private AbstractExpr Var;
    private AbstractIdentifier nom;
    /**
     * Constructeur de la classe Selection.
     * @param Var L'expression représentant l'objet (par exemple, this ou une variable).
     * @param nom L'identifiant de l'attribut sélectionné.
     */
    public Selection(AbstractExpr Var, AbstractIdentifier nom){
        this.Var=Var;
        this.nom=nom;
    }
     /**
     * Vérifie le type de l'expression de sélection.
     * @param compiler Le compilateur Deca.
     * @param env L'environnement courant des variables.
     * @param classe La classe courante, si applicable.
     * @return Le type de l'attribut sélectionné.
     * @throws ContextualError En cas d'erreur de vérification contextuelle.
     */
    @Override
	public Type verifyExpr(DecacCompiler compiler,EnvironmentExp env, ClassDefinition classe)
			throws ContextualError {
                Type type = Var.verifyExpr(compiler, env, classe);
                // verifier si lvalue s'agit d'une instance de classe
                if (!type.isClass()){
                    throw new ContextualError("La selection this doit etre de type classe", this.getLocation());
                }
                // Récupération des membres de la classe.
                ClassType typeClasse = type.asClassType("Il ne s'agit pas de classe !", this.getLocation());
                ClassDefinition defClasse = (ClassDefinition)compiler.environmentType.defOfType(type.getName());
                EnvironmentExp envClass = defClasse.getMembers();
                ExpDefinition def = envClass.get(nom.getName());
                FieldDefinition defAttribut=null;
                // Vérification de l'existence et de la validité de l'attribut.
                if(def==null){
                    throw new ContextualError("L'attribut " + nom.getName() + "est introuvable dans la classe et ses classes sup !", this.getLocation());
                }
                else {
                    if (def.isMethod()){
                        throw new ContextualError("l'appel à une méthode n'est pas correct syntaxiquement", this.getLocation());
                    }
                    else {
                        defAttribut=(FieldDefinition)def;
                    }

                }
                Type typeAttribut = defAttribut.getType();
                // Vérification de la visibilité de l'attribut.
                if (defAttribut.getVisibility() == Visibility.PROTECTED){
                    if (classe == null){
                        throw new ContextualError("On ne peut pas accéder à  l'attribut " + nom.getName() + " dans main car il s'agit d'un attribut protected !", this.getLocation());
                    } else {
                        // tester si la classe de la selection this est une sous classe de la classe courante : 
                        if(!classe.getType().isSubClassOf(typeClasse)){
                            throw new ContextualError("La selection this doit etre une sous-classe de la classe courante ", this.getLocation());
                        }
                        if(!classe.getType().isSubClassOf(defAttribut.getContainingClass().getType())){
                            throw new ContextualError("L'attribut " + nom.getName() + "est introuvable dans la classe et ses classes sup !", this.getLocation());
                        }
                    }
                }
                // Mise à jour des types et définitions pour l'attribut.
                nom.setDefinition(defAttribut);
                nom.setType(typeAttribut);
                Var.setType(type);
                this.setType(typeAttribut);
                return typeAttribut;
            }

     /**
     * Génère le code pour accéder à l'attribut sélectionné.
     * @param compiler Le compilateur Deca.
     * @param op Le registre où le résultat sera stocké.
     */
    @Override
    public void codeGenExpr(DecacCompiler compiler,GPRegister op)  {
        Var.codeGenExpr(compiler, op);
        compiler.addInstruction(new CMP(new NullOperand(), op));
        Label dereferencement = new Label("dereferencement.null");
		ErrorHandler.addErrorLabel(compiler,dereferencement,"Erreur : dereferencement de null");
        compiler.addInstruction(new BEQ(dereferencement));
        compiler.addInstruction(new LOAD(new RegisterOffset(this.nom.getFieldDefinition().getIndex(), op), op));

    }
     /**
     * Génère le code pour assigner une valeur à l'attribut sélectionné.
     * @param compiler Le compilateur Deca.
     * @param op Le registre contenant la valeur à assigner.
     */

    public void codeGenAssign(DecacCompiler compiler,GPRegister op)  {
        GPRegister R = compiler.getGestionReg().getRegistreLibre();
        Var.codeGenExpr(compiler, R);
        compiler.addInstruction(new CMP(new NullOperand(), R));
        Label dereferencement = new Label("dereferencement.null");
		ErrorHandler.addErrorLabel(compiler,dereferencement,"Erreur : dereferencement de null");
        compiler.addInstruction(new BEQ(dereferencement));
        compiler.addInstruction(new STORE(op,new RegisterOffset(this.nom.getFieldDefinition().getIndex(),R)));
        compiler.getGestionReg().libererRegistre(R.getNumber());


    }
    @Override
	public void decompile(IndentPrintStream s) {
        Var.decompile(s);
        s.print(".");
        nom.decompile(s);
	}
	@Override
	protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.Var.prettyPrint(s, prefix, false);
        this.nom.prettyPrint(s, prefix, true);
        
	}
	@Override
	protected void iterChildren(TreeFunction f) {
		Var.iter(f);
        nom.iter(f);
	}
    

}

