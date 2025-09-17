package fr.ensimag.deca.context;
import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.deca.context.EnvironmentExp.DoubleDefException;

import java.util.HashMap;
import java.util.Map;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;

// A FAIRE: étendre cette classe pour traiter la partie "avec objet" de Déca
/**
 * Environment containing types. Initially contains predefined identifiers, more
 * classes can be added with declareClass().
 *
 * @author gl54
 * @date 01/01/2025
 */
public class EnvironmentType {
    public EnvironmentType(DecacCompiler compiler) {
        
        envTypes = new HashMap<Symbol, TypeDefinition>();
        
        Symbol intSymb = compiler.createSymbol("int");
        INT = new IntType(intSymb);
        envTypes.put(intSymb, new TypeDefinition(INT, Location.BUILTIN));

        Symbol floatSymb = compiler.createSymbol("float");
        FLOAT = new FloatType(floatSymb);
        envTypes.put(floatSymb, new TypeDefinition(FLOAT, Location.BUILTIN));

        Symbol voidSymb = compiler.createSymbol("void");
        VOID = new VoidType(voidSymb);
        envTypes.put(voidSymb, new TypeDefinition(VOID, Location.BUILTIN));

        Symbol booleanSymb = compiler.createSymbol("boolean");
        BOOLEAN = new BooleanType(booleanSymb);
        envTypes.put(booleanSymb, new TypeDefinition(BOOLEAN, Location.BUILTIN));

        Symbol stringSymb = compiler.createSymbol("string");
        STRING = new StringType(stringSymb);
        
        Symbol nullSymb = compiler.createSymbol("null");
        NULL = new NullType(nullSymb);
        envTypes.put(nullSymb, new TypeDefinition(NULL, Location.BUILTIN));
        // not added to envTypes, it's not visible for the user.

        // type class Object
        Symbol object = compiler.createSymbol("Object");
        OBJECT = new ClassType(object);
        envTypes.put(object, new ClassDefinition(OBJECT,Location.BUILTIN,null));
        // Ajout de la méthode "equals" dans les membres de la classe "Object"
        Symbol equalsSymbol=compiler.createSymbol("equals");
        Signature signature = new Signature();
        signature.add(envTypes.get(compiler.createSymbol("Object")).getType());
        MethodDefinition equalsDef = new MethodDefinition(envTypes.get(compiler.createSymbol("boolean")).getType(),
                                                         Location.BUILTIN,signature, 0);
        try{ ((ClassDefinition)envTypes.get(compiler.createSymbol("Object"))).getMembers().declare(equalsSymbol, equalsDef);
        } catch(DoubleDefException e){}
        // Définir le nombre de champs et de méthodes pour la classe "Object"
        ((ClassDefinition)envTypes.get(compiler.createSymbol("Object"))).setNumberOfFields(0);
        ((ClassDefinition)envTypes.get(compiler.createSymbol("Object"))).setNumberOfMethods(1);
    
    }

    private final Map<Symbol, TypeDefinition> envTypes;
        /**
     * Ajoute une définition de type de classe dans l'environnement des types.
     *
     * @param s    Le symbole représentant le nom de la classe.
     * @param def  La définition de type associée à la classe.
     * @throws Exception Si une classe avec le même symbole est déjà définie dans l'environnement.
     */
    public void AddClassType  (Symbol s,TypeDefinition def)throws Exception{
        if(envTypes.get(s)!=null){
            throw new Exception("classe deja définie");
        } 
        else {
            this.envTypes.put(s,def);
        }
        
    }
        /**
     * Récupère la définition d'un type associé à un symbole donné.
     *
     * @param s Le symbole représentant le nom du type.
     * @return La définition du type associée au symbole, ou null si le symbole n'existe pas.
     */

    public TypeDefinition defOfType(Symbol s) {
        return envTypes.get(s);
    }
        /**
     * Vérifie si un type peut être affecté à un autre type.
     *
     * @param t1 Le type source.
     * @param t2 Le type destination.
     * @return True si t1 peut être affecté à t2, c'est-à-dire :
     *         - Si t2 est un float et t1 un int (promotion implicite int -> float).
     *         - Si t1 est un sous-type de t2.
     */
    public boolean assignCompatible(Type t1, Type t2) {
        return (t2.isFloat() && t1.isInt())  || subType(t1, t2) ;
        }
         /**
     * Vérifie si un type peut être converti (cast) en un autre type.
     *
     * @param t1 Le type source.
     * @param t2 Le type cible.
     * @return True si t1 peut être converti en t2, c'est-à-dire :
     *         - Si t1 est un float et t2 un int, ou l'inverse (cast entre int et float).
     *         - Si t1 est un sous-type de t2, ou l'inverse (relation de sous-typage).
     */
        public boolean castCompatible(Type t1, Type t2) {
        return (t1.isFloat() && t2.isInt())|| (t2.isFloat() && t1.isInt()) || (subType(t1, t2)) || (subType(t2, t1));
            }
   

        /**
     * Vérifie si un type est un sous-type d'un autre type.
     *
     * @param t1 Le type candidat (potentiel sous-type).
     * @param t2 Le type parent.
     * @return True si :
     *         - t1 et t2 sont du même type.
     *         - t2 est un float et t1 un int (promotion implicite).
     *         - t2 est une classe, et :
     *             - t1 est null (null est un sous-type de toutes les classes).
     *             - t1 est une classe et est un sous-type de t2 (relation de sous-typage des classes).
     */
    public static boolean subType(Type t1, Type t2){
        if (t1.sameType(t2)){
            return true;
        }

        else if (t2.isFloat()&& t1.isInt()){
            return true;
        }

        if(t2.isClass()){
            if (t1.isNull()) return true;
            if(!t1.isClass()) return false;    //un sous type d une classe doit etre une classe
            return ((ClassType) t1).isSubClassOf ((ClassType)t2);
        }
        return false;
    }

    public final VoidType    VOID;
    public final IntType     INT;
    public final FloatType   FLOAT;
    public final StringType  STRING;
    public final BooleanType BOOLEAN;
    public final NullType    NULL;
    public final ClassType    OBJECT;
}
