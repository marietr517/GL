package fr.ensimag.deca.context;

import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.Location;
import fr.ensimag.ima.pseudocode.DAddr;
import java.util.LinkedHashMap;
import java.util.LinkedList;


import org.apache.commons.lang.Validate;

/**
 * Definition of a class.
 *
 * @author gl54
 * @date 01/01/2025
 */
public class ClassDefinition extends TypeDefinition {


    public void setNumberOfFields(int numberOfFields) {
        this.numberOfFields = numberOfFields;
    }

    public int getNumberOfFields() {
        return numberOfFields;
    }

    public void incNumberOfFields() {
        this.numberOfFields++;
    }

    public int getNumberOfMethods() {
        return numberOfMethods;
    }

    public void setNumberOfMethods(int n) {
        Validate.isTrue(n >= 0);
        numberOfMethods = n;
    }
    
    public int incNumberOfMethods() {
        numberOfMethods++;
        return numberOfMethods;
    }

    private int numberOfFields = 0;
    private int numberOfMethods = 0;
    
    @Override
    public boolean isClass() {
        return true;
    }
    
    @Override
    public ClassType getType() {
        // Cast succeeds by construction because the type has been correctly set
        // in the constructor.
        return (ClassType) super.getType();
    };

    public ClassDefinition getSuperClass() {
        return superClass;
    }

    private final EnvironmentExp members;
    private final ClassDefinition superClass; 

    public EnvironmentExp getMembers() {
        return members;
    }

    public ClassDefinition(ClassType type, Location location, ClassDefinition superClass) {
        super(type, location);
        EnvironmentExp parent;
        if (superClass != null) {
            parent = superClass.getMembers();
        } else {
            parent = null;
        }
        members = new EnvironmentExp(parent);
        this.superClass = superClass;
    }
        /**
     * Classe représentant la gestion des tables des méthodes d'une classe,
     * ainsi que l'opérande associé pour le code généré.
     *
     * Cette classe permet de construire une table des méthodes pour une classe,
     * en tenant compte des méthodes héritées des superclasses et des redéfinitions.
     * Elle fournit également des accès à la table des méthodes et à l'opérande associé.
     */
    private final LinkedHashMap<Symbol, Symbol> methodTable = new LinkedHashMap<>();

    /**
     * Indique si la table des méthodes a déjà été construite.
     */
    private boolean methodTableBuilt = false;
        /**
     * Construit la table des méthodes pour cette classe.
     *
     * Si une superclasse existe, les méthodes de la superclasse sont incluses
     * dans la table des méthodes de cette classe. Les méthodes redéfinies
     * dans cette classe remplacent celles de la superclasse.
     *
     * La table des méthodes est construite uniquement une fois.
     */
    public void buildMethodTable() {
        if (methodTableBuilt) {
            return; 
        }


        if (superClass != null) {
            superClass.buildMethodTable();
            methodTable.putAll(superClass.getMethodTable()); 
        }

        
        for (Symbol method : this.getMethods()) {
            if (methodTable.containsKey(method)) {
                methodTable.put(method, this.getType().getName()); 
            } else {
                methodTable.put(method, this.getType().getName());
            }
        }

        methodTableBuilt = true; 
    }

    /**
     * Retourne la table des méthodes associée à cette classe.
     *
     * @return Une LinkedHashMap où la clé est le symbole représentant le nom de la méthode,
     *         et la valeur est le symbole représentant le type de la méthode.
     */

    public LinkedHashMap<Symbol, Symbol> getMethodTable() {
        return methodTable;
    }
        /**
     * Retourne la liste des méthodes définies dans cette classe.
     *
     * Cette méthode parcourt les membres de la classe pour identifier ceux
     * qui sont des définitions de méthodes (`MethodDefinition`).
     *
     * @return Une liste des symboles représentant les noms des méthodes définies dans cette classe.
     */
    public   LinkedList<Symbol> getMethods() {
        LinkedList<Symbol> methods = new   LinkedList<>();
        for (Symbol definition : this.getMembers().getenvExp().keySet()) {
            if (this.getMembers().getenvExp().get(definition) instanceof MethodDefinition) {
                methods.add(definition);
            }
        }
        return methods;
    }

        /**
     * Définit l'opérande associé à cette classe pour le code généré.
     *
     * L'opérande est une adresse (`DAddr`) utilisée pour référencer cette classe
     * dans le code assembleur généré.
     *
     * @param operand L'opérande à associer à cette classe.
     */ 
    public void setOperand(DAddr operand) {
        this.operand = operand;
    }
        /**
     * Retourne l'opérande associé à cette classe pour le code généré.
     *
     * @return L'opérande (`DAddr`) associé à cette classe.
     */
    public DAddr getOperand() {
        return operand;
    }
    private DAddr operand;
}
