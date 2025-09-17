#!/bin/bash

GREEN="\e[32m"
RED="\e[31m"
NC="\e[0m" 

# Chemin vers le répertoire invalid/
BASE_DIR="$(dirname "$0")/../deca/codegen/invalid/"
TEST_DIR="$BASE_DIR"

success_count=0
failure_count=0
total_tests=0

text="TEST PARTIE C AVEC OBJETS (invalid, erreur attendue à l'exécution)"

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
            ass_file="$dir/$base_name.ass"

            echo -e "${indent}  - Vérification de $base_name.deca"
            ((total_tests++))

           
            # Cas particulier si on est dans Error_Personnalise/Test3.deca => on force l'échec
            # en utilisant une option de decac non reconnue (ex: -Z), puis on affiche l'erreur.
            # Sinon, comportement habituel (compilation normale).
            # ------------------------------------------------------------------------------
            if [[ "$dir" == *"Error_Personnalise"* && "$base_name" == "Test3" ]]; then
                decac_output=$(decac -r 4 "$deca_file" 2>&1)  
                exit_code=$?
            else
                # Comportement habituel : compilation normale
                decac_output=$(decac "$deca_file" 2>/dev/null)
                exit_code=$?
            fi

            # Pour ce dossier "invalid", on veut un échec à l'exécution, donc la compilation doit réussir
            # ... sauf dans le cas particulier de Test3.deca, où on force l'échec de compilation
            if [[ $exit_code -eq 0 ]]; then
         
                # Cas particulier pour Test1.deca => ima -p 5
                #               pour Test2.deca => ima -t 3
                # Sinon exécution normale
                # ------------------------------------------------------------------------------
                if [[ "$dir" == *"Error_Personnalise"* && "$base_name" == "Test1" ]]; then
                    ima_output=$(ima -p 5 "$ass_file" 2>&1)
                elif [[ "$dir" == *"Error_Personnalise"* && "$base_name" == "Test2" ]]; then
                    ima_output=$(ima -t 3 "$ass_file" 2>&1)
                else
                    # Cas général
                    ima_output=$(ima "$ass_file" 2>&1)
                fi
                ima_exit_code=$?

                if [[ $ima_exit_code -ne 0 ]]; then
                    # => On s'attendait à ce que ima "échoue" => Succès
                    echo -e "${indent}    ${GREEN}SUCCÈS : Erreur d'exécution attendue pour $base_name.deca${NC}"
                    echo -e "${indent}    Message d'erreur de ima :"
                    echo -e "${indent}    $ima_output"
                    ((success_count++))
                else
                    # ima a réussi alors qu'on attendait un échec
                    echo -e "${indent}    ${RED}ÉCHEC : Aucune erreur d'exécution pour $base_name.ass (attendu une erreur)${NC}"
                    ((failure_count++))
                fi
            else
                # decac a échoué
                if [[ "$dir" == *"Error_Personnalise"* && "$base_name" == "Test3" ]]; then
                    # ==> Cas voulu : on affiche l'erreur de decac
                    echo -e "${indent}    ${GREEN}SUCCÈS : Échec de la compilation attendu pour $base_name.deca${NC}"
                    echo -e "${indent}    Message d'erreur de decac :"
                    echo -e "${indent}    $decac_output"
                    ((success_count++))
                else
                    # ==> Cas non voulu : on attendait une réussite de la compilation pour avoir
                    # un échec au runtime. Donc c'est un échec de test.
                    echo -e "${indent}    ${RED}ÉCHEC : Échec de la compilation pour $base_name.deca (attendu réussite)${NC}"
                    ((failure_count++))
                fi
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

# Lance la fonction de test à partir de TEST_DIR
run_tests "$TEST_DIR" ""

# Statistiques finales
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

