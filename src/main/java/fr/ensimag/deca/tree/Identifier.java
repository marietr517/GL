package fr.ensimag.deca.tree;

import fr.ensimag.deca.context.Type;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.Definition;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.FieldDefinition;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.context.ParamDefinition;
import fr.ensimag.deca.context.ExpDefinition;
import fr.ensimag.deca.context.VariableDefinition;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.ima.pseudocode.DAddr;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.RegisterOffset;
import fr.ensimag.ima.pseudocode.instructions.LOAD;

import java.io.PrintStream;
import org.apache.commons.lang.Validate;


/**
 * Deca Identifier
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Identifier extends AbstractIdentifier {
    
    @Override
    protected void checkDecoration() {
        if (getDefinition() == null) {
            throw new DecacInternalError("Identifier " + this.getName() + " has no attached Definition");
        }
    }

    @Override
    public Definition getDefinition() {
        return definition;
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * ClassDefinition.throw new UnsupportedOperationException("not yet implemented");
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a class definition.
     */
    @Override
    public ClassDefinition getClassDefinition() {
        try {
            return (ClassDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a class identifier, you can't call getClassDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * MethodDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a method definition.
     */
    @Override
    public MethodDefinition getMethodDefinition() {
        try {
            return (MethodDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a method identifier, you can't call getMethodDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * FieldDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public FieldDefinition getFieldDefinition() {
        try {
            return (FieldDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a field identifier, you can't call getFieldDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a
     * VariableDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public VariableDefinition getVariableDefinition() {
        try {
            return (VariableDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a variable identifier, you can't call getVariableDefinition on it");
        }
    }

    /**
     * Like {@link #getDefinition()}, but works only if the definition is a ExpDefinition.
     * 
     * This method essentially performs a cast, but throws an explicit exception
     * when the cast fails.
     * 
     * @throws DecacInternalError
     *             if the definition is not a field definition.
     */
    @Override
    public ExpDefinition getExpDefinition() {
        try {
            return (ExpDefinition) definition;
        } catch (ClassCastException e) {
            throw new DecacInternalError(
                    "Identifier "
                            + getName()
                            + " is not a Exp identifier, you can't call getExpDefinition on it");
        }
    }

    @Override
    public void setDefinition(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Symbol getName() {
        return name;
    }

    private Symbol name;

    public Identifier(Symbol name) {
        Validate.notNull(name);
        this.name = name;
    }
        /**
     * Vérifie une expression pour un identifiant (passe 3 : vérification contextuelle).
     *
     * Cette méthode effectue les opérations suivantes :
     * - Vérifie que l'identifiant est déclaré dans l'environnement local.
     * - Récupère la définition de l'identifiant depuis l'environnement.
     * - Met à jour la définition et le type de l'identifiant courant.
     *
     * @param compiler     Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param localEnv     L'environnement local dans lequel l'identifiant doit être vérifié.
     * @param currentClass La définition de la classe courante, si applicable (null dans le main).
     * @return Le type de l'identifiant après vérification.
     * @throws ContextualError Si l'identifiant n'est pas déclaré dans l'environnement local.
     */
    @Override
    public Type verifyExpr(DecacCompiler compiler, EnvironmentExp localEnv,
            ClassDefinition currentClass) throws ContextualError {
                ExpDefinition expdef = localEnv.get(this.getName());     //retourne le definition
                if (expdef == null) {
                    throw new ContextualError("Undeclared identifier : " + this.getName(), this.getLocation());
                }
                this.setDefinition(expdef);
                this.setType(this.definition.getType());      
                return this.definition.getType();
                }


    /**
     * Implements non-terminal "type" of [SyntaxeContextuelle] in the 3 passes
     * @param compiler contains "env_types" attribute
     */
    @Override
    public Type verifyType(DecacCompiler compiler) throws ContextualError {
        Symbol typeSymbol = this.getName(); 
        if (compiler.environmentType.defOfType(typeSymbol)!=null) {
            this.setDefinition(compiler.environmentType.defOfType(typeSymbol));
            return compiler.environmentType.defOfType(typeSymbol).getType();
        } else {
            throw new ContextualError("Le type n'est pas défini dans l'environnement type.",this.getLocation());
        }
    }
    
    public void codeGenAssign(DecacCompiler compiler,GPRegister op) {};
    private Definition definition;


    @Override
    protected void iterChildren(TreeFunction f) {
        // leaf node => nothing to do
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        // leaf node => nothing to do
    }

    @Override
    public void decompile(IndentPrintStream s) {
        s.print(name.toString());
    }

    @Override
    String prettyPrintNode() {
        return "Identifier (" + getName() + ")";
    }

    @Override
    protected void prettyPrintType(PrintStream s, String prefix) {
        Definition d = getDefinition();
        if (d != null) {
            s.print(prefix);
            s.print("definition: ");
            s.print(d);
            s.println();
        }
    }
        /**
     * Génère le code pour évaluer une expression et stocker le résultat dans un registre.
     *
     * Cette méthode utilise l'adresse calculée par `getAdress` pour charger la valeur de l'expression
     * dans le registre spécifié.
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @param op       Le registre dans lequel le résultat de l'expression sera stocké.
     */
    @Override
    public  void codeGenExpr(DecacCompiler compiler, GPRegister op){
    DAddr adresse=this.getAdress(compiler);
    compiler.addInstruction(new LOAD(adresse,op));
    }

        /**
     * Récupère l'adresse mémoire associée à l'identifiant, en fonction de sa définition.
     *
     * Cette méthode gère trois cas :
     * - Si l'identifiant est un champ (`Field`), l'adresse est calculée dynamiquement
     *   en fonction du pointeur de l'objet courant (disponible dans le registre `LB`).
     * - Si l'identifiant est un paramètre de méthode (`Param`), l'adresse est récupérée
     *   directement depuis l'opérande associé.(définition dans decl param)
     * - Si l'identifiant est une variable locale ou globale, l'adresse est récupérée
     *   depuis l'opérande associé à sa définition.(définition dans decl var)
     *
     * @param compiler Le compilateur Deca utilisé pour la génération de code.
     * @return L'adresse mémoire (`DAddr`) associée à l'identifiant.
     */
    public DAddr getAdress(DecacCompiler compiler){

        if (this.getExpDefinition().isField()){
            // ici c 'est un champ
            GPRegister op = compiler.getGestionReg().getRegistreLibre();
            compiler.addInstruction(new LOAD(new RegisterOffset(-2, GPRegister.LB), op));
            FieldDefinition fielddef = (FieldDefinition)this.getExpDefinition();
            fielddef.setOperand(new RegisterOffset(fielddef.getIndex(), op));
            compiler.getGestionReg().libererRegistre(op.getNumber());
            return fielddef.getOperand();
        }
        else if (this.getExpDefinition().isParam()){
            // ici c 'est un paramètre de méthode
            ParamDefinition paramDef = (ParamDefinition)this.getExpDefinition();
				return paramDef.getOperand();
        }
        else {
            // ici c 'est une variable qui a une adresse 
            return this.getExpDefinition().getOperand();
        }
    }


}
