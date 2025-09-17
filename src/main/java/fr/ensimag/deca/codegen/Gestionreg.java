package fr.ensimag.deca.codegen;
import fr.ensimag.ima.pseudocode.GPRegister;
import fr.ensimag.ima.pseudocode.Register;

/**
 * Gestionnaire des registres pour le compilateur.
 * Cette classe gère les registres globaux (GB), locaux (LB) et les registres généraux (GPRegister).
 * 
 * @author gl54
 * @date 01/01/2025
 */
public class Gestionreg {

    private int regGb = 0; // Compteur pour le registre global
    private int regLb = 0; // Compteur pour le registre local
    private int nbreg;

    // Table pour gérer l'état des registres généraux (GPRegister)
    private boolean[] tableRegistres;
    
    /**
     * Constructeur : initialise tous les registres comme disponibles.
     */
    public Gestionreg(int nb) {
        tableRegistres = new boolean[nb - 2]; // R2 à R15 sont les registres généraux //R0 et R1 à ne pas utiliser pour ce cas
        for (int i = 0; i < tableRegistres.length; i++) {
            tableRegistres[i] = true; // Tous les registres sont disponibles au départ
        }
        this.nbreg=nb;
    }
   
    /**
     * Retourne l'index du prochain registre disponible (GPRegister).
     * @return Le registre disponible
     * @throws RuntimeException si aucun registre n'est disponible
     */
    public GPRegister getRegistreLibre() {
        for (int i = 0; i < tableRegistres.length; i++) {
            if (tableRegistres[i]) {
                tableRegistres[i] = false; 
                return Register.getR(i + 2); // Retourne l'index du registre (commence à R2)
            }
        }
        throw new RuntimeException("Aucun registre disponible"); 
    }	
    public boolean registreLibreExiste() {
        for (boolean isLibre : tableRegistres) {
            if (isLibre) {
                return true; 
            }
        }
        return false; 
    }
    
    /**
     * Retourne le numéro du prochain registre libre à partir de R2.
     * @return Le numéro du registre libre (ex : 2 pour R2, 3 pour R3, ...), ou -1 si aucun registre n'est disponible.
     */
    public int getNumRegistreLibre() {
        for (int i = 2; i < tableRegistres.length; i++) {
            if (tableRegistres[i]) {
                return i; // Retourne le numéro du registre libre à partir de R2
            }
        }
        return -1; // Aucun registre disponible
    }
    
    /**
     * Libère un registre.
     * @param index L'index du registre à libérer (doit être >= 2)
     */
    public void libererRegistre(int index) {
        if (index < 2 || index >= nbreg) {
            throw new IllegalArgumentException("Index de registre invalide");
        }
        tableRegistres[index - 2] = true; 
    }

    /**
     * Incrémente le compteur de registres globaux.
     */
    public void incrementeGB() {
        regGb++;
    }

    /**
     * Retourne le compteur actuel des registres globaux.
     * @return Le compteur de registres globaux
     */
    public int getGB() {
        return regGb;
    }

    /**
     * Incrémente le compteur de registres locaux.
     */
    public void incrementeLB() {
        regLb++;
    }

    /**
     * Retourne le compteur actuel des registres locaux.
     * @return Le compteur de registres locaux
     */
    public int getLB() {
        return regLb;
    }
    /**
     * Définit une nouvelle valeur pour le registre local (LB).
     * @param newLB La nouvelle valeur à attribuer à LB
     */
    public void setLB(int newLB) {
        if (newLB < 0) {
            throw new IllegalArgumentException("La valeur de LB doit être positive.");
        }
        regLb = newLB;
    }
    
}
