package fr.ensimag.deca;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.log4j.Level;
import org.apache.log4j.Logger;

/**
 * User-specified options influencing the compilation.
 *
 * @author gl54
 * @date 01/01/2025
 */
/**
 * Gère les options spécifiées par l'utilisateur pour la compilation avec Deca.
 * Permet de configurer divers paramètres, tels que les niveaux de débogage,
 * les options de vérification, le nombre de registres, et d'autres réglages liés à la compilation.
 *
 */
public class CompilerOptions {
    // Constantes définissant les niveaux de débogage
    public static final int QUIET = 0;
    public static final int INFO  = 1;
    public static final int DEBUG = 2;
    public static final int TRACE = 3;
    // Attributs représentant les options de compilation
    private int debug =0;           
    private boolean parallel = false;     
    private boolean printBanner = false;  
    private boolean parse = false;        
    private boolean verification = false; 
    private boolean noCheck = false;      
    private boolean warnings = false;     
    private int registers = 16;           
    private List<File> sourceFiles = new ArrayList<>();
    public int getDebug() {
        return debug;
    }
    public boolean getParallel() {
        return parallel;
    }
    public boolean getPrintBanner() {
        return printBanner;
    }
    public List<File> getSourceFiles() {
        return Collections.unmodifiableList(sourceFiles);
    }
    public int getNbReg() {
        return registers;
    }
    public boolean getVerif() {
        return verification;
    }

    public boolean getParse() {
        return parse;
    }


    /**
     * Analyse et traite les arguments de la ligne de commande pour configurer les options.
     * @param args Les arguments passés via la ligne de commande.
     * @throws CLIException Si les options sont mal formées ou incompatibles.
     */
    public void parseArgs(String[] args) throws CLIException {
        if (args.length == 0) {
            displayUsage();
            return;
        }
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-b":
                if (!sourceFiles.isEmpty() || parse || verification 
                || parallel || debug > QUIET || warnings || noCheck) {
                    throw new CLIException("Option -b doit être utilisée seule (sans autre option ni fichier).");
                }
                printBanner = true;
                break;
    
                case "-p":
                    if (verification) {
                        throw new CLIException("Options -p et -v sont incompatibles.");
                    }
                    parse = true;
                    break;
    
                case "-v":
                    if (parse) {
                        throw new CLIException("Options -p et -v sont incompatibles.");
                    }
                    verification = true;
                    break;
    
                case "-n":
                    noCheck = true;
                    break;
    
                case "-P":
                    parallel = true;
                    break;
                case "-w":
                warnings = true;
                break;
                case "-d":
                    debug++;
                    break;
    
                default:
                    if (arg.startsWith("-r")) {
                        try {
                            int registerCount = Integer.parseInt(args[i + 1]);
                            i++;
                            if (registerCount < 4 || registerCount > 16) {
                                throw new CLIException("La valeur pour -r doit être comprise entre 4 et 16.");
                            }
                            registers = registerCount;
                        } catch (NumberFormatException e) {
                            throw new CLIException("Option -r doit être suivie d'un entier.");
                        }
                    } else {
                        File sourceFile = new File(arg);
                        if (!sourceFile.exists() || !sourceFile.isFile()) {
                            throw new CLIException("Fichier source introuvable : " + arg);
                        }
                        sourceFiles.add(sourceFile);
                    }
                    break;
            }
        }
         // Configure le niveau de débogage pour le logger
        Logger logger = Logger.getRootLogger();
        switch (getDebug()) { //ajuster niveau de log 
        case QUIET: break;
        case INFO:
            logger.setLevel(Level.INFO); break;
        case DEBUG:
            logger.setLevel(Level.DEBUG); break;
        case TRACE:
            logger.setLevel(Level.TRACE); break;
        default:
            logger.setLevel(Level.ALL); break;
        }
        logger.info("Application-wide trace level set to " + logger.getLevel());
        //vérif que les assert marchent 
        boolean assertsEnabled = false;
        assert assertsEnabled = true;
        if (assertsEnabled) {
            logger.info("Java assertions enabled");
        } else {
            logger.info("Java assertions disabled");
        }

    }

    /**
     * Affiche les instructions d'utilisation pour l'utilisateur.
     */
    protected void displayUsage() {
        System.out.println("Usage : decac [-p | -v] [-n] [-r X] [-d]* [-P] [-w] <fichier deca>...");
        System.out.println("Options disponibles :");
        System.out.println("  -b          : Affiche une bannière indiquant le nom de l'équipe.");
        System.out.println("  -p          : Affiche la décompilation après la construction de l'arbre.");
        System.out.println("  -v          : Arrête après les vérifications contextuelles.");
        System.out.println("  -n          : Supprime les tests à l'exécution.");
        System.out.println("  -r X        : Limite les registres disponibles entre 4 et 16.");
        System.out.println("  -d          : Active les traces de debug (répétable).");
        System.out.println("  -P          : Compilation en parallèle.");
        System.out.println("  <fichier>   : Fichiers source à compiler.");
    }
}
