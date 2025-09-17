package fr.ensimag.deca.tools;

import java.util.HashMap;
import java.util.Map;

/**
 * Manage unique symbols.
 * 
 * A Symbol contains the same information as a String, but the SymbolTable
 * ensures the uniqueness of a Symbol for a given String value. Therefore,
 * Symbol comparison can be done by comparing references, and the hashCode()
 * method of Symbols can be used to define efficient HashMap (no string
 * comparison or hashing required).
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class SymbolTable {
    private Map<String, Symbol> map = new HashMap<String, Symbol>();

    /**
     * Create or reuse a symbol.
     * 
     * If a symbol already exists with the same name in this table, then return
     * this Symbol. Otherwise, create a new Symbol and add it to the table.
     */
    public Symbol create(String name) {
        
        Symbol symbol = this.map.get(name); 
        if (symbol == null) { 
            symbol = new Symbol(name); 
            this.map.put(name, symbol); 
        }
        return symbol; // Retourne le symbole (existant ou nouvellement créé)
    }

    public static class Symbol {
        // Constructor is private, so that Symbol instances can only be created
        // through SymbolTable.create factory (which thus ensures uniqueness
        // of symbols).
        private Symbol(String name) {
            super();
            this.name = name;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }

            /**
     * Vérifie si cet objet `Symbol` est égal à un autre objet.
     *
     * La méthode est surchargée pour permettre une comparaison logique basée sur
     * le champ `name`, et non sur la référence mémoire. Cette implémentation est
     * nécessaire pour que les objets `Symbol` puissent être utilisés correctement
     * comme clés dans une `HashMap` ou autres collections basées sur le hachage.
     *
     * @param obj L'objet à comparer avec cet objet `Symbol`.
     * @return True si les deux objets sont égaux, False sinon.
     */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true; 
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false; 
            }
            Symbol other = (Symbol) obj;
            return name.equals(other.name); 
        }
        @Override
        public int hashCode() {
            return name.hashCode();
        }

        private String name;
    }
}
