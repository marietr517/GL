package fr.ensimag.deca.context;

import static org.mockito.ArgumentMatchers.longThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Signature of a method (i.e. list of arguments)
 *
 * @author gl54
 * @date 01/01/2025
 */
public class Signature {
    List<Type> args = new ArrayList<Type>();

    public void add(Type t) {
        args.add(t);
    }
    
    public Type paramNumber(int n) {
        return args.get(n);
    }
    
    public int size() {
        return args.size();
    }
        /**
     * Compare cette signature avec une autre signature donnée.
     *
     * Cette méthode vérifie si deux signatures sont identiques en termes de nombre
     * et de types des paramètres. Les signatures sont considérées comme identiques
     * si :
     * - Elles ont le même nombre de paramètres.
     * - Chaque paramètre, à la même position dans les deux signatures, est du même type.
     *
     * @param signature La signature à comparer avec cette signature.
     * @return True si les signatures sont identiques, False sinon.
     */
    public boolean compare(Signature signature) {
        if (this.size() != signature.size()) {
            return false;
        } 
        for (int i = 0; i < this.size(); i++) {
            Type thisType = this.paramNumber(i);
            Type otherType = signature.paramNumber(i);

            if (!thisType.sameType(otherType)) {
                return false ;
        }
    }
    return true;
    }
}
