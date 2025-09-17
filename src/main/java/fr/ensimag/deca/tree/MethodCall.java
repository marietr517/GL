package fr.ensimag.deca.tree;
import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.*;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.NullOperand;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BEQ;
import fr.ensimag.ima.pseudocode.instructions.BSR;
import fr.ensimag.ima.pseudocode.instructions.CMP;
import fr.ensimag.ima.pseudocode.instructions.LOAD;
import fr.ensimag.ima.pseudocode.instructions.STORE;
import fr.ensimag.ima.pseudocode.instructions.SUBSP;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.deca.codegen.ErrorHandler;
/**
 * Représente un appel de méthode dans un programme Deca.
 *
 * Cette classe gère :
 * - La vérification contextuelle de l'appel de méthode.
 * - La génération de code pour l'exécution d'un appel de méthode, y compris la gestion des arguments,
 *   des références nulles et du retour de valeur.
 *
 * @see AbstractExpr
 * @see DecacCompiler
 * 
 * @author gl54
 * @date 01/01/2025
 */
 /**
     * Constructeur pour un appel de méthode.
     *
     * @param var        L'objet appelant (ou null pour `this`).
     * @param nomMethode Le nom de la méthode appelée.
     * @param listArg    La liste des arguments de la méthode.
     */
public class MethodCall extends AbstractExpr{

    private AbstractExpr var;
    private AbstractIdentifier nomMethode;
    private ListExpr listArg;

    public MethodCall(AbstractExpr var, AbstractIdentifier nomMethode, ListExpr listArg){
        this.var = var;
        this.nomMethode = nomMethode;
        this.listArg = listArg;
        }
        /**
     * Passe 3 : Vérifie la validité contextuelle de l'appel de méthode.
     *
     * Cette méthode effectue les étapes suivantes :
     * - Vérifie que l'objet appelant est bien une instance d'une classe.
     * - Vérifie l'existence de la méthode dans la classe de l'objet appelant.
     * - Vérifie la compatibilité des types des arguments avec les paramètres de la méthode.
     *
     * @param compiler Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param env      L'environnement local pour les variables.
     * @param classe   La définition de la classe courante (null dans le bloc principal).
     * @return Le type de retour de la méthode appelée.
     * @throws ContextualError Si une erreur contextuelle est détectée.
     */
        @Override
        public Type verifyExpr(DecacCompiler compiler, EnvironmentExp env, ClassDefinition classe)
        throws ContextualError {
        // Vérifie l'objet appelant (ou utilise `this` si `var` est null)
        Type type=null;
        if(var!=null){
            type = var.verifyExpr(compiler, env, classe);
        }
        else {
            if(classe!=null){
                type=classe.getType();
            }
            else {
                throw new ContextualError("on peut pas appeler  une méthode dans le main sans préciser d'objet appelant", getLocation());
            }
        }
        // Vérifie que l'objet appelant est une instance de classe
        if (!type.isClass()){
        throw new ContextualError("l'appel doit etre fait sur un objet de type classe", this.getLocation());
        }
        ClassDefinition defClasse = (ClassDefinition)compiler.environmentType.defOfType(type.getName());
        EnvironmentExp envClass = defClasse.getMembers();
        ExpDefinition def = envClass.get(nomMethode.getName());
        MethodDefinition defMethod = null;
        // Vérifie l'existence de la méthode dans la classe
        if( def == null){
        throw new ContextualError("La méthode " + nomMethode.getName() + "est introuvable dans la classe et ses classes sup !", this.getLocation());
        } else {
        if (!def.isMethod()){
        throw new ContextualError("l'appel à un field n'est pas correct syntaxiquement", this.getLocation());
        }
        else {
        defMethod = (MethodDefinition) def;
        }
        }
        Type methodType = defMethod.getType();


        TypeDefinition defi = compiler.environmentType.defOfType(type.getName());
        if (!(defi instanceof ClassDefinition)) {
        throw new ContextualError("Le type " + type.getName() + " n'est pas une classe.", this.getLocation());
        }
        // Vérifie la compatibilité des arguments avec la signature de la méthode
        Signature methodSignature = defMethod.getSignature();
        if(methodSignature.size() != listArg.size()){
        throw new ContextualError("Nombre d'arguments donné différent de celui de la méthode !", getLocation());
        }
        for (int i = 0; i < listArg.size(); i++){
        AbstractExpr arg = listArg.getList().get(i);
        Type argType = arg.verifyExpr(compiler, env, classe);
        Type paramType = methodSignature.paramNumber(i);
        if (!compiler.environmentType.subType(argType,paramType)){
        throw new ContextualError("L'argument numéro " + i + " n'est pas de meme type avec les parametres de la méthode", getLocation());
        }
        }
         // Mise à jour des métadonnées pour la méthode
        nomMethode.setDefinition(defMethod);
        nomMethode.setType(methodType);
        this.setType(methodType);
        if (var!=null){
            var.setType(type);
        }
        return methodType;
    }

    /**
     * Génère le code pour l'appel de méthode.
     *
     * Cette méthode gère :
     * - L'empilement des arguments sur la pile.
     * - Le contrôle des références nulles pour l'objet appelant.
     * - L'appel effectif de la méthode.
     * - Le traitement du retour de la méthode (si applicable).
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @param op       Le registre où sera stocké le résultat de la méthode (si applicable).
     */
    @Override
    public void codeGenExpr(DecacCompiler compiler, GPRegister op){
        // Empile l'espace pour les arguments et l'objet appelant
        compiler.addInstruction(new ADDSP(listArg.size()+ 1));
        compiler.getGestionPile().incrementerTaillePile(listArg.size()+ 1);
        // Génère le code pour l'objet appelant (ou utilise `this` par défaut)
        if(var==null){
            ThisLiteral thisn=new ThisLiteral();
            thisn.codeGenExpr(compiler, op);
        }
        else {
            var.codeGenExpr(compiler, op);
        }
        // Stocke l'objet appelant en haut de la pile
        compiler.addInstruction(new STORE(op, new RegisterOffset(0, GPRegister.SP)));
        // Génère le code pour chaque argument et les empile
        int offset=1;
        for(AbstractExpr arg : listArg.getList()) {
        arg.codeGenExpr(compiler, op);
        compiler.addInstruction(new STORE(op, new RegisterOffset(- offset, GPRegister.SP)));
        offset+=1;
        }
        // Vérifie que l'objet appelant n'est pas null
        compiler.addInstruction(new LOAD(new RegisterOffset(0, GPRegister.SP), op));
        compiler.addInstruction(new CMP(new NullOperand(), op));
        Label dereferencementnull = new Label("dereferencement_null");
        ErrorHandler.addErrorLabel(compiler,dereferencementnull,"Erreur : dereferencement de null");
        compiler.addInstruction(new BEQ(dereferencementnull));
        compiler.addInstruction(new LOAD(new RegisterOffset(0, op), op));
        // Appelle la méthode
        compiler.addInstruction(new BSR(new RegisterOffset(nomMethode.getMethodDefinition().getIndex()+1, op)));
        if(!nomMethode.getDefinition().getType().isVoid()) {
        compiler.addInstruction(new LOAD(GPRegister.R0, op)); 
        }
         // Désalloue l'espace réservé pour les arguments et l'objet appelant
        compiler.addInstruction(new SUBSP(listArg.size()+ 1));
        compiler.getGestionPile().decrementerTaillePile(listArg.size()+ 1);
        
    }

    @Override
    public void decompile(IndentPrintStream s) {
        if (!var.isImplicit()){
            var.decompile(s);
            s.print(".");
        }
        nomMethode.decompile(s);
        s.print("(");
        listArg.decompile(s);
        s.print(")");
    }


    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
    if (this.var != null) {
    this.var.prettyPrint(s, prefix, true);
    }
    this.nomMethode.prettyPrint(s, prefix, false);
    this.listArg.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
    }
} 