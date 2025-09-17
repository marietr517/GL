package fr.ensimag.deca;

import fr.ensimag.deca.context.ContextualError;
import fr.ensimag.deca.context.EnvironmentType;
import fr.ensimag.deca.syntax.DecaLexer;
import fr.ensimag.deca.syntax.DecaParser;
import fr.ensimag.deca.tools.DecacInternalError;
import fr.ensimag.deca.tools.SymbolTable;
import fr.ensimag.deca.tools.SymbolTable.Symbol;
import fr.ensimag.deca.tree.AbstractProgram;
import fr.ensimag.deca.tree.Location;
import fr.ensimag.deca.tree.LocationException;
import fr.ensimag.ima.pseudocode.AbstractLine;
import fr.ensimag.ima.pseudocode.IMAProgram;
import fr.ensimag.ima.pseudocode.Instruction;
import fr.ensimag.ima.pseudocode.Label;
import fr.ensimag.ima.pseudocode.instructions.ADDSP;
import fr.ensimag.ima.pseudocode.instructions.BOV;
import fr.ensimag.ima.pseudocode.instructions.TSTO;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.apache.log4j.Logger;
import fr.ensimag.deca.codegen.*;
/**
 * Decac compiler instance.
 *
 * This class is to be instantiated once per source file to be compiled. It
 * contains the meta-data used for compiling (source file name, compilation
 * options) and the necessary utilities for compilation (symbol tables, abstract
 * representation of target file, ...).
 *
 * It contains several objects specialized for different tasks. Delegate methods
 * are used to simplify the code of the caller (e.g. call
 * compiler.addInstruction() instead of compiler.getProgram().addInstruction()).
 *
 * @author gl54
 * @date 01/01/2025
 */
public class DecacCompiler {
    private static final Logger LOG = Logger.getLogger(DecacCompiler.class);

    private Gestionreg gestionReg;  //gestion des registres
    private GestionPile gestionPile; //gestion de la pile
    /**
     * Portable newline character.
     */
    private static final String nl = System.getProperty("line.separator", "\n");
     /** The global environment for types (and the symbolTable) */
     public final EnvironmentType environmentType = new EnvironmentType(this); //environnement type de notre compilateur
    private final CompilerOptions compilerOptions;// Options de compilation.
    private final File source; //fichier source 
    /**
     * The main program. Every instruction generated will eventually end up here.
     */
    private  IMAProgram program = new IMAProgram();
    /*tableau de symboles */
    public SymbolTable symbolTable = new SymbolTable();

    /**
     * Constructeur de la classe DecacCompiler.
     * Initialise les registres, la pile et les options de compilation.
     *
     * @param compilerOptions Les options spécifiées par l'utilisateur.
     * @param source Le fichier source à compiler.
     */

    public DecacCompiler(CompilerOptions compilerOptions, File source) {
        super();
        this.compilerOptions = compilerOptions;
        this.source = source;
        int nbreg=0; //nb de registres utilisés pour notre compilateur
        if(this.compilerOptions==null){
            nbreg=16;
        }
        else {
            nbreg=this.compilerOptions.getNbReg();
        }
        this.gestionReg = new Gestionreg(nbreg);
        this.gestionPile= new GestionPile();
    }


    /*pour avoir accés aux registres */
    public Gestionreg getGestionReg() {
        return gestionReg;
    }
    /*pour avoir accès à la pile */
    public GestionPile getGestionPile() {
        return gestionPile;
    }
    
    /**
     * Source file associated with this compiler instance.
     */
    public File getSource() {
        return source;
    }

    /**
     * Compilation options (e.g. when to stop compilation, number of registers
     * to use, ...).
     */
    public CompilerOptions getCompilerOptions() {
        return compilerOptions;
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#add(fr.ensimag.ima.pseudocode.AbstractLine)
     */
    public void add(AbstractLine line) {
        program.add(line);
    }
    public void append(IMAProgram p) {
        program.append(p);
    }
    /**
     * @see fr.ensimag.ima.pseudocode.IMAProgram#addComment(java.lang.String)
     */
    public void addComment(String comment) {
        program.addComment(comment);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addLabel(fr.ensimag.ima.pseudocode.Label)
     */
    public void addLabel(Label label) {
        program.addLabel(label);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction)
     */
    public void addInstruction(Instruction instruction) {
        program.addInstruction(instruction);
    }
    /* pour le moment on va l'utiliser pour ajouter l'instruction tsto au début */
    public void addInstructionstart(Instruction instruction) {
        program.addInstructionstart(instruction);
    }

    /**
     * @see
     * fr.ensimag.ima.pseudocode.IMAProgram#addInstruction(fr.ensimag.ima.pseudocode.Instruction,
     * java.lang.String)
     */
    public void addInstruction(Instruction instruction, String comment) {
        program.addInstruction(instruction, comment);
    }
    
    /**
     * @see 
     * fr.ensimag.ima.pseudocode.IMAProgram#display()
     */
    public String displayIMAProgram() {
        return program.display();
    }
    /**
     * Retourne l'environnement global des types utilisé par le compilateur.
     * @return EnvironmentType représentant l'environnement global des types.
     */

    public EnvironmentType getEnvType( ){
        return environmentType;
    } 
    /**
     * Crée un symbole unique dans la table des symboles à partir du nom donné.
     * @param name Le nom à convertir en symbole.
     * @return Symbol correspondant au nom.
     */

    public Symbol createSymbol(String name) {
        if (symbolTable == null) {
            symbolTable = new SymbolTable();
        }
        return this.symbolTable.create(name);
    }
        /**
     * Définit le programme assembleur (IMAProgram) utilisé pour la génération de code.
     * @param p Le programme assembleur à utiliser. (utilisé pour la gestion des méthodes )
     */
    public void setIMAProgram(IMAProgram p) {
        this.program=p;
    }
        /**
     * Retourne le programme assembleur (IMAProgram) actuellement utilisé.
     * @return Le programme assembleur en cours. (utilisé pour la gestion des méthodes )
     */
    
    public IMAProgram getIMAProgram() {
        return this.program;
    }

    /**
     * Run the compiler (parse source file, generate code)
     *
     * @return true on error
     */
    public boolean compile() {
        String sourceFile = source.getAbsolutePath();
        String destFile = null;
        //calcul du nom du fichier .ass à partir du fichier source 
        if (sourceFile.endsWith(".deca")) {
            destFile = sourceFile.substring(0, sourceFile.length() - 5) + ".ass";
        } else {
            throw new IllegalArgumentException("Le fichier source doit avoir l'extension .deca");
        }
        PrintStream err = System.err;
        PrintStream out = System.out;
        LOG.debug("Compiling file " + sourceFile + " to assembly file " + destFile);
        try {
            return doCompile(sourceFile, destFile, out, err);
        } catch (LocationException e) {
            e.display(err);
            return true;
        } catch (DecacFatalError e) {
            err.println(e.getMessage());
            return true;
        } catch (StackOverflowError e) {
            LOG.debug("stack overflow", e);
            err.println("Stack overflow while compiling file " + sourceFile + ".");
            return true;
        } catch (Exception e) {
            LOG.fatal("Exception raised while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        } catch (AssertionError e) {
            LOG.fatal("Assertion failed while compiling file " + sourceFile
                    + ":", e);
            err.println("Internal compiler error while compiling file " + sourceFile + ", sorry.");
            return true;
        }
    }

    /**
     * Internal function that does the job of compiling (i.e. calling lexer,
     * verification and code generation).
     *
     * @param sourceName name of the source (deca) file
     * @param destName name of the destination (assembly) file
     * @param out stream to use for standard output (output of decac -p)
     * @param err stream to use to display compilation errors
     *
     * @return true on error
     */
    private boolean doCompile(String sourceName, String destName,
            PrintStream out, PrintStream err)
            throws DecacFatalError, LocationException {
        AbstractProgram prog = doLexingAndParsing(sourceName, err);
        if(getCompilerOptions().getParse()) {
        	System.out.println(prog.decompile());
        	System.exit(0);
        }
        if (prog == null) {
            LOG.info("Parsing failed");
            return true;
        }
        assert(prog.checkAllLocations());
        //vérification contextuelle
        try{
        prog.verifyProgram(this);
        } catch(ContextualError e){
            String fileName = source.getName(); 
            Location location = e.getLocation(); 
            int line = location.getLine(); 
            int column = location.getPositionInLine(); 
            System.err.println(fileName + ":" + line + ":" + column + ": " + e.getMessage());
            throw new ContextualError("error while compiling exit failure", location);
        }
        //vérification de l'arbre décoré
        assert(prog.checkAllDecorations()); 
        //on vérifie sans générer le code assembleur
        if(getCompilerOptions().getVerif()) {
        	System.exit(0);
        }
        addComment("start main program");
        //on génère le codegen
        prog.codeGenProgram(this);
        //gestion de la pile , instructions associées
        this.addInstructionstart(new ADDSP(this.getGestionPile().getTailleMaxPile()));
        Label pilepleine = new Label("pile_pleine");
		ErrorHandler.addErrorLabel(this,pilepleine,"la pile est pleine");
        this.addInstructionstart(new BOV(pilepleine));
        this.addInstructionstart(new TSTO(this.getGestionPile().getTailleMaxPile()));
        //fin de gestion pile
        ErrorHandler.generateErrorLabels(this);
        addComment("end main program");
        LOG.debug("Generated assembly code:" + nl + program.display());
        LOG.info("Output file assembly file is: " + destName);

        FileOutputStream fstream = null;
        try {
            fstream = new FileOutputStream(destName);
        } catch (FileNotFoundException e) {
            throw new DecacFatalError("Failed to open output file: " + e.getLocalizedMessage());
        }

        LOG.info("Writing assembler file ...");

        program.display(new PrintStream(fstream));
        LOG.info("Compilation of " + sourceName + " successful.");
        return false;
    }

    /**
     * Build and call the lexer and parser to build the primitive abstract
     * syntax tree.
     *
     * @param sourceName Name of the file to parse
     * @param err Stream to send error messages to
     * @return the abstract syntax tree
     * @throws DecacFatalError When an error prevented opening the source file
     * @throws DecacInternalError When an inconsistency was detected in the
     * compiler.
     * @throws LocationException When a compilation error (incorrect program)
     * occurs.
     */
    protected AbstractProgram doLexingAndParsing(String sourceName, PrintStream err)
            throws DecacFatalError, DecacInternalError {
        DecaLexer lex;
        try {
            lex = new DecaLexer(CharStreams.fromFileName(sourceName));
        } catch (IOException ex) {
            throw new DecacFatalError("Failed to open input file: " + ex.getLocalizedMessage());
        }
        lex.setDecacCompiler(this);
        CommonTokenStream tokens = new CommonTokenStream(lex);
        DecaParser parser = new DecaParser(tokens);
        parser.setDecacCompiler(this);
        return parser.parseProgramAndManageErrors(err);
    }

}
