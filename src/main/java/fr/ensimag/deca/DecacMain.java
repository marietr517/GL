package fr.ensimag.deca;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.Logger;

/**
 * Main class for the command-line Deca compiler.
 *
 * @author gl54
 * @date 01/01/2025
 */

/**
 * Classe principale pour le compilateur Deca en ligne de commande.
 * Point d'entrée du programme, gère les options, la compilation séquentielle et parallèle.
 *
 */
public class DecacMain {
    private static Logger LOG = Logger.getLogger(DecacMain.class);
    
    public static void main(String[] args) {
        // example log4j message.
        LOG.info("Decac compiler started");
        boolean error = false;
        final CompilerOptions options = new CompilerOptions();
        try {
            options.parseArgs(args);
        } catch (CLIException e) {
            System.err.println("Error during option parsing:\n"
                    + e.getMessage());
            options.displayUsage();
            System.exit(1);
        }
        if (options.getPrintBanner()) {
            System.out.println("Equipe GL54 - Projet Deca ");
            System.out.println("Membres de l'équipe :");
            System.out.println("Mariem Triki");
            System.out.println("Mariem Chaaben");
            System.out.println("Firas Barka");
            System.out.println("Firas Zaghdoudi");
            System.out.println("Youssef El Atia");
            System.exit(0);
        }
        if (options.getSourceFiles().isEmpty()) {
            System.err.println("Aucun fichier source fourni.");
            options.displayUsage();
            System.exit(1);
        }
        if (options.getParallel()) {
            // A FAIRE : instancier DecacCompiler pour chaque fichier à
            // compiler, et lancer l'exécution des méthodes compile() de chaque
            // instance en parallèle. Il est conseillé d'utiliser
            // java.util.concurrent de la bibliothèque standard Java.
            LOG.info("Compilation en mode parallèle");
            //création du pool
            ExecutorService executor=Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
            //liste synchronisée pour accès multiple stocke les erreurs
            List<Boolean> errors = Collections.synchronizedList(new ArrayList<>());
            //on associe à chaque fichier un executer sinon il sera placé en file d attente 
            for (File source : options.getSourceFiles()) {
                executor.submit(() -> {
                    try {
                        DecacCompiler compiler = new DecacCompiler(options, source);
                        if (compiler.compile()) { // Si la compilation retourne true, il y a une erreur
                            errors.add(true);
                        }
                    } catch (Exception e) {
                        LOG.error("Erreur pendant la compilation du fichier " + source.getName(), e);
                        errors.add(true);
                    }
                });
            }
            //arret du executer 
            executor.shutdown();
            try {
            // Attendre que toutes les tâches se terminent
                if (!executor.awaitTermination(120, TimeUnit.MINUTES)) {
                    LOG.error("Timeout: certaines tâches n'ont pas été terminées à temps");
                    executor.shutdownNow();
                    System.exit(1);
                }
            } catch (InterruptedException e) {
                LOG.error("Exécution interrompue", e);
                executor.shutdownNow();
                Thread.currentThread().interrupt();
                System.exit(1);
            }
            if (!errors.isEmpty()) {
                error = true;
                LOG.error("Une ou plusieurs erreurs sont survenues pendant la compilation.");
            }

        } else {
             // Mode séquentiel : traitement fichier par fichier
            for (File source : options.getSourceFiles()) {
                DecacCompiler compiler = new DecacCompiler(options, source);
                if (compiler.compile()) {
                    error = true;
                }
            }
        }
        System.exit(error ? 1 : 0);
    }
}
