#!/bin/bash


GREEN="\e[32m"
RED="\e[31m"
NC="\e[0m" 


BASE_DIR="$(dirname "$0")/../deca/context/invalid"

success_count=0
failure_count=0
total_tests=0


echo -e "*****************
* TEST CONTEXTUAL ERRORS AVEC ET SANS OBJETS *
*****************"


run_tests() {
    local dir="$1"
    local indent="$2"

    echo -e "${indent}Tests dans le répertoire [$dir]"

    for deca_file in "$dir"/*.deca; do
        if [[ -f "$deca_file" ]]; then
            base_name=$(basename "$deca_file" .deca)
            echo -e "${indent}  - Vérification de $base_name.deca"
            ((total_tests++))

         
            output=$(decac -v "$deca_file" 2>&1)
            exit_code=$?

            if [[ $exit_code -ne 0 ]]; then
                echo -e "${indent}    ${GREEN}Erreur détectée pour $base_name.deca:${NC}"
                echo -e "${output}"
                ((success_count++))
            else
                echo -e "${indent}    ${RED}Aucune erreur détectée pour $base_name.deca (attendu une erreur)${NC}"
                ((failure_count++))
            fi
        fi
    done

  
    for subdir in "$dir"/*; do
        if [[ -d "$subdir" ]]; then
            run_tests "$subdir" "${indent}  "
        fi
    done
}


run_tests "$BASE_DIR" ""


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
    echo -e "\n${RED}Aucun fichier .deca trouvé dans $BASE_DIR${NC}"
fi

echo "Tous les tests ont été traités."
