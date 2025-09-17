package fr.ensimag.deca.codegen;

import fr.ensimag.deca.DecacCompiler;
import fr.ensimag.ima.pseudocode.instructions.ERROR;
import fr.ensimag.ima.pseudocode.instructions.WNL;
import fr.ensimag.ima.pseudocode.instructions.WSTR;
import fr.ensimag.ima.pseudocode.Label;
import java.util.HashMap;
import java.util.Map;

    /**
     * Classe ErrorHandler - Gestionnaire des erreurs pour la génération de code en Deca.
     * 
     * Cette classe permet de gérer les erreurs dans un programme Deca en associant des messages
     * d'erreur à des étiquettes (`Label`). Les messages d'erreur sont générés dans le code final
     * à l'aide d'instructions pour afficher les messages avant de générer une exception `ERROR`.
     * 
     * @author gl54
     * @date 01/01/2025
     */

public class ErrorHandler {
     /**
     * Une HashMap statique qui stocke les étiquettes d'erreur et leurs messages associés.
     * La clé est une instance de `Label` et la valeur est le message d'erreur sous forme de chaîne.
     */
    static HashMap<Label, String> errorLabels = new HashMap<>();

    /**
     * Ajoute une erreur au gestionnaire d'erreurs.
     *
     * @param compiler     Le compilateur Deca utilisé pour générer le programme.
     * @param label        L'étiquette (`Label`) représentant l'emplacement de l'erreur.
     * @param errorMessage Le message d'erreur à afficher lorsque cette étiquette est atteinte.
     */

     
    public static void addErrorLabel(DecacCompiler compiler, Label label, String errorMessage) {
        errorLabels.put(label, errorMessage);
    }
    /**
     * Génère toutes les étiquettes d'erreur à la fin du programme.
     * 
     * Cette méthode parcourt toutes les erreurs enregistrées dans la HashMap et génère
     * pour chaque étiquette les instructions suivantes :
     * - Affiche le message d'erreur (`WSTR`).
     * - Passe à une nouvelle ligne (`WNL`).
     * - Arrête le programme avec une instruction `ERROR`.
     *
     * @param compiler Le compilateur Deca utilisé pour générer les instructions.
     */
    public static void generateErrorLabels(DecacCompiler compiler) {
        
        for (Map.Entry<Label, String> error : errorLabels.entrySet()) {
            Label label = error.getKey();
            String message = error.getValue();

            compiler.addLabel(label);
            compiler.addInstruction(new WSTR(message));
            compiler.addInstruction(new WNL());
            compiler.addInstruction(new ERROR());
        }
    }
}
