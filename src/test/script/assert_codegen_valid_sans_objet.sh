#!/bin/bash

GREEN="\e[32m"
RED="\e[31m"
NC="\e[0m" 

BASE_DIR="$(dirname "$0")/../deca/codegen/valid/Sans_Objet"
TEST_DIR="$BASE_DIR/test_sans_objet"
RES_DIR="$BASE_DIR/res_sans_objet"

success_count=0
failure_count=0
total_tests=0

text="TEST PARTIE C SANS OBJETS"

echo -e "*****************
* $text *
*****************"

run_tests() {
    local dir="$1"
    local indent="$2"

    echo -e "${indent}TEST [$dir]"

    for deca_file in "$dir"/*.deca; do
        if [[ -f "$deca_file" ]]; then
            base_name=$(basename "$deca_file" .deca)
            res_file="$RES_DIR/$(basename "$dir")/$base_name.res"
            ass_file="$dir/$base_name.ass"

            echo -e "${indent}  - Vérification de $base_name.deca"
            ((total_tests++))

            # Compilation avec decac
            decac "$deca_file" 2>/dev/null
            exit_code=$?

            if [[ $exit_code -eq 0 ]]; then
                # Exécution avec ima
                ima_output=$(ima "$ass_file" 2>&1)
                ima_exit_code=$?

                if [[ $ima_exit_code -eq 0 ]]; then
                    # On compare toujours la sortie d'ima au fichier .res correspondant
                    if [[ -f "$res_file" ]]; then
                        expected_output=$(cat "$res_file")
                        if [[ "$ima_output" == "$expected_output" ]]; then
                            echo -e "${indent}    ${GREEN}SUCCÈS : Compilation, exécution et comparaison OK pour $base_name.deca${NC}"
                            ((success_count++))
                        else
                            echo -e "${indent}    ${RED}ÉCHEC : Sortie d'ima différente de celle attendue pour $base_name.deca${NC}"
                            echo -e "${indent}    Attendu : $expected_output"
                            echo -e "${indent}    Reçu : $ima_output"
                            ((failure_count++))
                        fi
                    else
                        echo -e "${indent}    ${RED}ERREUR : Fichier solution $res_file introuvable${NC}"
                        ((failure_count++))
                    fi
                else
                    echo -e "${indent}    ${RED}ÉCHEC : Échec de l'exécution ima pour $base_name.ass${NC}"
                    ((failure_count++))
                fi
            else
                echo -e "${indent}    ${RED}ÉCHEC : Échec de la compilation pour $base_name.deca${NC}"
                ((failure_count++))
            fi
        fi
    done

    # Parcours récursif des sous-répertoires
    for subdir in "$dir"/*; do
        if [[ -d "$subdir" ]]; then
            run_tests "$subdir" "${indent}  "
        fi
    done
}

run_tests "$TEST_DIR" ""

if [[ $total_tests -gt 0 ]]; then
    success_rate=$((success_count * 100 / total_tests))
    failure_rate=$((failure_count * 100 / total_tests))

    echo -e "*****************
* RÉSULTATS FINAUX *
*****************"
    echo -e "${GREEN}$success_count/$total_tests tests réussis${NC} (${success_rate}%)"
    echo -e "${RED}$failure_count/$total_tests tests échoués${NC} (${failure_rate}%)"
    echo -e "*****************"
else
    echo -e "\n${RED}Aucun test trouvé dans $TEST_DIR${NC}"
fi

echo "Tous les tests ont été traités."

