package fr.ensimag.deca.tree;

import java.io.PrintStream;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.ClassDefinition;
import fr.ensimag.deca.codegen.ErrorHandler;
import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentExp;
import fr.ensimag.deca.context.EnvironmentType;
import fr.ensimag.deca.context.MethodDefinition;
import fr.ensimag.deca.tools.IndentPrintStream;
import fr.ensimag.deca.context.Signature;
import fr.ensimag.deca.context.Type;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.*;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;


/**
 * Représente une déclaration de méthode dans une classe.
 *
 * Cette classe gère la vérification contextuelle des méthodes (type, signature, redéfinition),
 * ainsi que la génération de code pour leur corps.
 * 
 * @see AbstractDeclMethod
 * @see Tree
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class DeclMethod extends AbstractDeclMethod {
	
	private AbstractIdentifier type;
	private AbstractIdentifier name;
	private ListDeclParam paramDeclList;
	private AbstractMethodBody methodBody;


    /**
     * Constructeur pour une déclaration de méthode.
     *
     * @param type          Le type de retour de la méthode.
     * @param name          Le nom de la méthode.
     * @param paramDeclList La liste des paramètres de la méthode.
     * @param methodBody    Le corps de la méthode.
     */
	public DeclMethod(AbstractIdentifier type , AbstractIdentifier name , ListDeclParam paramDeclList , AbstractMethodBody methodBody)
	{
		this.type=type;
		this.name=name;
		this.paramDeclList=paramDeclList;
		this.methodBody=methodBody;
	}
    /**
     * Passe 2 : Vérifie la déclaration de la méthode dans une classe.
     *
     * Cette méthode vérifie :
     * - La validité du type de retour de la méthode.
     * - La signature de la méthode (liste des paramètres).
     * - Les redéfinitions des méthodes héritées.
     * 
     * @param compiler   Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param index      L'index de la méthode dans la table des méthodes.
     * @param defclasse  La définition de la classe contenant la méthode.
     * @return `true` si la méthode redéfinit une méthode héritée, sinon `false`.
     * @throws ContextualError Si une erreur contextuelle est détectée (exemple : redéfinition invalide, type de retour incompatible).
     */
	public  boolean verifyMethod(DecacCompiler compiler ,int index,ClassDefinition defclasse)
            throws ContextualError {
            boolean test=false;
			//vérif de l existence de la methode 
			EnvironmentExp envClassCurrent=defclasse.getMembers();
			//on verifie alors la validité du type 
            Type typemeth=this.type.verifyType(compiler);
            // on fait le remplissage de def des paramètres
            //on récupère la signature
            Signature signature=this.paramDeclList.verifyListParam(compiler);
            MethodDefinition methodDef=new MethodDefinition(typemeth,this.getLocation(),signature,index);
            
            if(defclasse.getMembers().get(this.name.getName())!=null){
                if(defclasse.getMembers().getKey(this.name.getName())!=null){
                    //la méthode existe dans la classe courante 
                    throw new ContextualError("la méthode est déja définie", getLocation());
                }
                else {
                //cas d'une redefinition
                if(defclasse.getMembers().get(this.name.getName()).isMethod()){
                EnvironmentExp envSuperClass=envClassCurrent.GetenvSuperClass(this.name.getName());
                test=true;
                //vérifier la signature 
                Signature signSuper=((MethodDefinition)envSuperClass.get(this.name.getName())).getSignature();
                if(!signature.compare(signSuper)){
                    throw new ContextualError("redéfinition invalide on a pas la meme signature ", getLocation());
                }
                //verifier subtype de la signature 
                boolean bool=EnvironmentType.subType(typemeth,((MethodDefinition)(envSuperClass.get(this.name.getName()))).getType());
                if(!bool){
                    throw new ContextualError("redéfinition invalide on a pas un sous type de retour ", getLocation());
                }
                try{
                    defclasse.getMembers().declare(this.name.getName(),methodDef);
                    } catch (DoubleDefException e){
                        throw new ContextualError(null, getLocation());
                    }
                this.type.setType(typemeth);
                this.name.setDefinition(methodDef);
                this.name.setType(typemeth);
                methodDef.setIndex(((MethodDefinition)defclasse.getSuperClass().getMembers().get(this.name.getName())).getIndex());
                }else {
                    //cas de def en field dans classe parente
                    throw new ContextualError("définit comme un field dans une superclass ", getLocation());
                
                }
            }  
                }
            else{
                //la méthode est définie pour la première fois 
                try{
                defclasse.getMembers().declare(this.name.getName(),methodDef);
                } catch (DoubleDefException e){
                    throw new ContextualError(null, getLocation());
                }
                this.type.setType(typemeth);
                this.name.setDefinition(methodDef);
                this.name.setType(typemeth);

            }
            return test;
    }


    /**
     * Passe 3 : Vérifie le corps de la méthode.
     *
     * Cette méthode vérifie :
     * - Les paramètres de la méthode et leur intégration dans l'environnement.
     * - Le corps de la méthode, en s'assurant qu'il respecte les règles contextuelles.
     *
     * @param compiler   Le compilateur Deca utilisé pour effectuer les vérifications.
     * @param currentEnv L'environnement local pour la méthode.
     * @param defclasse  La définition de la classe contenant la méthode.
     * @throws ContextualError Si une erreur contextuelle est détectée dans le corps de la méthode.
     */
    public  void verifyMethodBody(DecacCompiler compiler ,EnvironmentExp currentEnv,ClassDefinition defclasse)
            throws ContextualError {
            //deja ici il ya une verif sur les param ou pas ???
            this.paramDeclList.verifyListParamBody(compiler,currentEnv);
            this.methodBody.verifyMethodBody(compiler, currentEnv, defclasse,this.type.getType());
            }

    
    /**
     * Génère le code pour le corps de la méthode.
     *
     * Cette méthode gère :
     * - L'initialisation de la pile pour les variables locales.
     * - La sauvegarde/restauration des registres nécessaires.
     * - Le traitement du corps de la méthode.
     * - La gestion des erreurs pour les méthodes avec un type de retour non `void`.
     *
     * @param compiler  Le compilateur Deca utilisé pour la génération de code.
     * @param defclasse La définition de la classe contenant la méthode.
     */

    protected  void codeGenMethodBody(DecacCompiler compiler,ClassDefinition defclasse){
        String nameClass=defclasse.getType().getName().toString();
        //initialisation pour l'environnement méthode
        compiler.getGestionPile().setInsideMethod(true);
        compiler.getGestionPile().setMethodeCourante(name.getName());
        compiler.getGestionPile().InitMethodeAzero();
        compiler.addComment("code de la méthode " + name.getName().toString());
        compiler.addLabel(new Label("code."+nameClass+"."+name.getName().toString()));
        compiler.getGestionReg().setLB(0);
        //switch to a new ImapProg dans lequel on va stocker toutes les instructions associées à la méthode courante
        IMAProgram pmethod=new IMAProgram();
        IMAProgram oldImapProg=compiler.getIMAProgram();
        compiler.setIMAProgram(pmethod);
        //on commence le traitement de la méthode
         // Sauvegarde des registres nécessaires
        //On aura R2 réservé pour l'objet et R3 pour les calculs interm 
        compiler.addInstruction(new PUSH(GPRegister.getR(2)));
        compiler.addInstruction(new PUSH(GPRegister.getR(3)));
        compiler.getGestionPile().incrementerTailleMethode(2);
        methodBody.codeGenMethodBody(compiler);

        //fin méthode 
        // Gestion des erreurs pour un type de retour non `void`
        if(!type.getType().isVoid()){
        compiler.addInstruction(new WSTR("Erreur : sortie de la méthode "+nameClass+"."+name.getName().toString()+ " sans return"));
        compiler.addInstruction(new WNL());
        compiler.addInstruction(new ERROR());
        }
        Label labelfin = new Label("fin."+nameClass+"."+name.getName().toString());
        compiler.addLabel(labelfin);
        // Restauration des registres
        //on va restorer les regs r2 et r3
        compiler.addInstruction(new POP(GPRegister.getR(3)));
        compiler.addInstruction(new POP(GPRegister.getR(2)));
        compiler.getGestionPile().decrementerTailleMethode(2);
        compiler.addInstruction(new RTS());
        //ADDSP nécessaire en cas de réservation de paramètres
        if(compiler.getGestionReg().getLB()!=0){
            compiler.addInstructionstart(new ADDSP(compiler.getGestionReg().getLB()));
            compiler.getGestionReg().setLB(0);
        }
        Label pilepleine = new Label("pile_pleine");
		ErrorHandler.addErrorLabel(compiler,pilepleine,"la pile est pleine");
        compiler.addInstructionstart(new BOV(pilepleine));
        compiler.addInstructionstart(new TSTO(compiler.getGestionPile().getTailleMaxPileMethode()) );
        compiler.getGestionPile().InitMethodeAzero();
        //restaurer l ancien ImapProg 
        oldImapProg.append(pmethod);
        compiler.setIMAProgram(oldImapProg);
        compiler.getGestionPile().setInsideMethod(false);
        compiler.getGestionPile().setMethodeCourante(null);
    }

    @Override
    protected void prettyPrintChildren(PrintStream s, String prefix) {
        this.type.prettyPrint(s,prefix, false);
		this.name.prettyPrint(s, prefix, false);
		this.paramDeclList.prettyPrint(s, prefix, false);
		this.methodBody.prettyPrint(s, prefix, true);
    }

    @Override
    protected void iterChildren(TreeFunction f) {
        type.iter(f);
		name.iter(f);
		paramDeclList.iter(f);
		methodBody.iter(f);
    }

    @Override
    public void decompile(IndentPrintStream s) {
    }
   			
}
