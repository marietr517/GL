#!/bin/bash

GREEN="\e[32m"
RED="\e[31m"
NC="\e[0m"

DIRECTORY="$(dirname "$0")/../deca/codegen/valid/Avec_Objet/test_avec_objet/TestsDev"

success_count=0
failure_count=0
total_tests=0

echo -e "**************************************"
echo -e "* Analyse contextuelle et affichage de l'arbre *"
echo -e "**************************************"

# Parcourt chaque fichier .deca du répertoire
for deca_file in "$DIRECTORY"/*.deca; do
    # S'assure qu'on a bien un fichier .deca
    if [[ -f "$deca_file" ]]; then
        ((total_tests++))
        base_name=$(basename "$deca_file")

        echo -e "\nTraitement de $base_name :"
        # 0) Analyse lexicale (test_lex)
        echo "  -> Exécution de test_lex $base_name"
        test_lex_output=$(test_lex "$deca_file" 2>&1)
        test_lex_exit=$?

        if [[ $test_lex_exit -ne 0 ]]; then
            echo -e "    ${RED}ÉCHEC : test_lex a signalé une erreur${NC}"
            echo -e "    Sortie : $test_lex_output"
            ((failure_count++))
            continue
        else
            echo -e "    ${GREEN}Succès : Analyse lexicale OK${NC}"
        fi
        # 1) Analyse syntaxique (test_synt)
        echo "  -> Exécution de test_synt $base_name"
        test_synt_output=$(test_synt "$deca_file" 2>&1)
        test_synt_exit=$?

        if [[ $test_synt_exit -ne 0 ]]; then
            echo -e "    ${RED}ÉCHEC : test_synt a signalé une erreur${NC}"
            echo -e "    Sortie : $test_synt_output"
            ((failure_count++))
            continue
        else
            echo -e "    ${GREEN}Succès : Analyse syntaxique OK${NC}"
        fi
	# 2) Analyse contextuelle (test_context)
        echo "  -> Exécution de test_context $base_name"
        test_context_output=$(test_context "$deca_file" 2>&1)
        test_context_exit=$?

        if [[ $test_context_exit -ne 0 ]]; then
            echo -e "    ${RED}ÉCHEC : test_context a signalé une erreur${NC}"
            echo -e "    Sortie : $test_context_output"
            ((failure_count++))
            continue
        else
            echo -e "    ${GREEN}Succès : Analyse contextuelle OK${NC}"
        fi
        # 3) Affichage de l'arbre (decac -p)
        echo "  -> Exécution de decac -p $base_name"
        decac_output=$(decac -p "$deca_file" 2>&1)
        decac_exit=$?

        if [[ $decac_exit -ne 0 ]]; then
            echo -e "    ${RED}ÉCHEC : decac -p a signalé une erreur${NC}"
            echo -e "    Sortie : $decac_output"
            ((failure_count++))
        else
            echo -e "    ${GREEN}Succès : Affichage de l'arbre OK${NC}"
            ((success_count++))
        fi
    fi
done

# Affiche un résumé final
echo -e "\n======================================"
echo -e "RÉSULTATS FINAUX :"
echo -e "Tests traités : $total_tests"
echo -e "Succès : $success_count"
echo -e "Échecs : $failure_count"
echo -e "======================================"

