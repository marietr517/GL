#!/bin/bash

GREEN="\e[32m"
RED="\e[31m"
NC="\e[0m" 

BASE_DIR="$(dirname "$0")/../deca/codegen/valid/Avec_Objet"
TEST_DIR="$BASE_DIR/test_avec_objet"
RES_DIR="$BASE_DIR/res_avec_objet"

success_count=0
failure_count=0
total_tests=0

text="TEST PARTIE C AVEC OBJETS"

echo -e "*****************
* $text *
*****************"

run_tests() {
    local dir="$1"
    local indent="$2"

    # 1. Si le dossier courant est "A_ignorer", on ne traite rien dans ce dossier
    if [[ "$(basename "$dir")" == "A_ignorer" ]]; then
        echo -e "${indent}On ignore complètement le répertoire [$dir]"
        return
    fi

    echo -e "${indent}TEST [$dir]"

    for deca_file in "$dir"/*.deca; do
        # Vérifie qu'il existe au moins un .deca
        if [[ -f "$deca_file" ]]; then
            base_name=$(basename "$deca_file" .deca)
            ass_file="$dir/$base_name.ass"
            
            echo -e "${indent}  - Vérification de $base_name.deca"
            ((total_tests++))

            # --------------------------------------------------------------------------
            # Compilation avec decac
            # Cas particulier: si on est DANS Parallel-Option-P ET que le fichier
            # s'appelle New1.deca, New2.deca, New3.deca, New4.deca ou New5.deca,
            # on utilise "decac -P" au lieu de "decac".
            # --------------------------------------------------------------------------
            if [[ "$(basename "$dir")" == "Parallel-Option-P" && "$base_name" =~ ^New[1-5]$ ]]; then
                decac -P "$deca_file" 2>/dev/null
            else
                decac "$deca_file" 2>/dev/null
            fi

            exit_code=$?

            if [[ $exit_code -eq 0 ]]; then
                # Exécution
                ima_output=$(ima "$ass_file" 2>&1)
                ima_exit_code=$?

                if [[ $ima_exit_code -eq 0 ]]; then
                    # ----------------------------------------------------------------------
                    # Cas où l'on NE CHERCHE PAS le .res :
                    # si le répertoire courant s'appelle "Include"
                    # ----------------------------------------------------------------------
                    if [[ "$(basename "$dir")" == "Include" ]]; then
                        echo -e "${indent}    ${GREEN}SUCCÈS : Compilation et exécution OK (PAS de comparaison .res) pour $base_name.deca${NC}"
                        ((success_count++))
                    else
                        # ----------------------------------------------------------------------
                        # Autrement (répertoire normal) => on compare avec le .res
                        # ----------------------------------------------------------------------
                        res_file="$RES_DIR/$(basename "$dir")/$base_name.res"
                        if [[ -f "$res_file" ]]; then
                            expected_output=$(cat "$res_file")
                            if [[ "$ima_output" == "$expected_output" ]]; then
                                echo -e "${indent}    ${GREEN}SUCCÈS : Compilation, exécution et comparaison OK pour $base_name.deca${NC}"
                                ((success_count++))
                            else
                                echo -e "${indent}    ${RED}ÉCHEC : Sortie d'ima différente de celle attendue pour $base_name.deca${NC}"
                                echo -e "${indent}    Attendu : $expected_output"
                                echo -e "${indent}    Reçu    : $ima_output"
                                ((failure_count++))
                            fi
                        else
                            echo -e "${indent}    ${RED}ERREUR : Fichier solution $res_file introuvable${NC}"
                            ((failure_count++))
                        fi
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

