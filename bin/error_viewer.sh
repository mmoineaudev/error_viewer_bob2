#!/bin/bash
# Error Viewer Bob2 - Main CLI application for managing error issues
# Usage: ./error_viewer.sh
# Version 1.0.0

set -e

# Get script directory for relative paths
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SOURCE_FILE="${SCRIPT_DIR}/../config.env"

# Load configuration
if [[ -f "$SOURCE_FILE" ]]; then
    source "$SOURCE_FILE"
else
    echo "Error: Configuration file not found at $SOURCE_FILE"
    exit 1
fi

# Color output functions
print_red() { printf "${RED}%s${NC}\n" "$*"; }
print_green() { printf "${GREEN}%s${NC}\n" "$*"; }
print_blue() { printf "${BLUE}%s${NC}\n" "$*"; }
print_yellow() { printf "${YELLOW}%s${NC}\n" "$*"; }
print_cyan() { printf "${CYAN}%s${NC}\n" "$*"; }
print_bold() { printf "${BOLD}%s${NC}\n" "$*"; }

# Display banner
show_banner() {
    clear
    print_blue "=========================================="
    print_blue "   $APP_NAME v$VERSION"
    print_blue "=========================================="
}

# Show main menu
show_main_menu() {
    show_banner
    print_bold "Main Menu:"
    echo ""
    echo "  1) Create Issue"
    echo "  2) Search Occurrences"
    echo "  3) Search Issues (ID/Label)"
    echo "  4) Update Issue"
    echo "  5) Generate Summary"
    echo "  6) Help"
    echo "  0) Exit"
    echo ""
    printf "${CYAN}Select an option [0-6]: ${NC}"
    read -r choice

    case "$choice" in
        1) create_issue_menu ;;
        2) search_occurrences_menu ;;
        3) search_issues_menu ;;
        4) update_issue_menu ;;
        5) generate_summary_menu ;;
        6) show_help ;;
        0) print_green "Exiting. Goodbye!"; exit 0 ;;
        *) print_yellow "Invalid option. Press Enter to continue..."; read -r; show_main_menu ;;
    esac
}

# Helper: Get issue folder from ID
get_issue_folder() {
    local id="$1"
    echo "${ISSUE_DIR}/${id}"
}

# Validate ID format (5-15 digits or UNKNOWN)
validate_id() {
    local id="$1"
    if [[ "$id" == "UNKNOWN" ]]; then
        return 0
    elif [[ "$id" =~ $ID_PATTERN ]]; then
        return 0
    else
        print_red "Error: ID must be 'UNKNOWN' or 5-15 digits. Got: $id"
        return 1
    fi
}

# Sanitize label for filename (replace spaces, remove special chars)
sanitize_label() {
    local label="$1"
    echo "$label" | tr ' ' '_' | sed 's/[^a-zA-Z0-9_]/_/g'
}

# ==================== STEP 3: ISSUE CREATION ====================

create_issue_menu() {
    show_banner
    print_bold "Create New Issue"
    echo ""

    # Get ID number
    print_yellow "Enter ID (5-15 digits) or type 'UNKNOWN':"
    printf "${CYAN}> ${NC}"
    read -r id

    if ! validate_id "$id"; then
        print_yellow "Press Enter to continue..."; read -r
        create_issue_menu
        return
    fi

    # Get label
    print_yellow "Enter label (max $MAX_LABEL_LENGTH chars):"
    printf "${CYAN}> ${NC}"
    read -r label

    if [[ -z "$label" ]]; then
        print_red "Error: Label is required"; exit 1
    fi

    if [[ ${#label} -gt $MAX_LABEL_LENGTH ]]; then
        print_yellow "Warning: Label exceeds $MAX_LABEL_LENGTH chars, truncating..."; sleep 2
        label="${label:0:$MAX_LABEL_LENGTH}"
    fi

    # Sanitize label for filename
    local safe_label=$(sanitize_label "$label")
    local issue_folder="issues/${id}_${safe_label}"

    # Check if folder already exists
    if [[ -d "${ISSUE_DIR}/${issue_folder##*/}" ]]; then
        print_red "Error: Issue folder '${issue_folder}' already exists"
        print_yellow "Press Enter to continue..."; read -r
        create_issue_menu
        return
    fi

    # Create folder structure
    mkdir -p "${ISSUE_DIR}/${id}_${safe_label}/logs"
    touch "${ISSUE_DIR}/${id}_${safe_label}/occurences.md"
    touch "${ISSUE_DIR}/${id}_${safe_label}/current_state.md"

    print_green "Issue created: ${issue_folder}"
    echo ""
    print_yellow "Do you want to edit occurences.md now? (y/n)"
    printf "${CYAN}> ${NC}"
    read -r answer

    if [[ "$answer" == "y" ]]; then
        nano "${ISSUE_DIR}/${id}_${safe_label}/occurences.md"
        deduplicate_file "${ISSUE_DIR}/${id}_${safe_label}/occurences.md"
    fi

    print_green "Press Enter to continue..."; read -r
}

# Deduplicate a file, preserving order and counting duplicates
deduplicate_file() {
    local filepath="$1"

    if [[ ! -f "$filepath" ]]; then
        print_red "Error: File not found: $filepath"
        return 1
    fi

    # Count original lines
    local original_count=$(wc -l < "$filepath")

    # Create temp file for deduplication
    local temp_file=$(mktemp)

    # Remove duplicates while preserving order
    awk '!seen[$0]++' "$filepath" > "$temp_file"

    # Count after deduplication
    local new_count=$(wc -l < "$temp_file")
    local removed=$((original_count - new_count))

    # Replace original with deduplicated version
    mv "$temp_file" "$filepath"

    print_green "Deduplication complete: $removed duplicate line(s) removed"
}

# ==================== STEP 4: SEARCH FUNCTIONALITY ====================

search_occurrences_menu() {
    show_banner
    print_bold "Search Occurrences"
    echo ""

    print_yellow "Enter search term:"
    printf "${CYAN}> ${NC}"
    read -r search_term

    if [[ -z "$search_term" ]]; then
        print_red "Error: Search term cannot be empty"; exit 1
    fi

    print_green "\nSearching for '$search_term' in all occurences.md files:"
    echo ""

    # Use egrep to search case-insensitively
    local results=$(find "${ISSUE_DIR}" -name "occurences.md" -exec grep -iH "$search_term" {} \; 2>/dev/null)

    if [[ -z "$results" ]]; then
        print_yellow "No matches found."
    else
        echo "$results" | while read -r line; do
            local file=$(echo "$line" | cut -d: -f1)
            local content=$(echo "$line" | cut -d: -f2-)
            print_cyan "File: $file"
            print_green "  $content"
        done
    fi

    echo ""
    print_yellow "Press Enter to continue..."; read -r
}

search_issues_menu() {
    show_banner
    print_bold "Search Issues by ID or Label"
    echo ""

    # List all issues
    local issue_count=0
    declare -a issue_list

    for folder in "${ISSUE_DIR}"/*/; do
        if [[ -d "$folder" ]]; then
            ((issue_count++))
            local folder_name=$(basename "$folder")
            issue_list+=("$folder_name")
        fi
    done

    if [[ $issue_count -eq 0 ]]; then
        print_yellow "No issues found in ${ISSUE_DIR}"
        print_yellow "Press Enter to continue..."; read -r
        return
    fi

    # Display numbered list
    print_bold "\nIssues (${issue_count} total):"
    for ((i=0; i<${#issue_list[@]}; i++)); do
        printf "${CYAN}%d) ${NC}%s\n" $((i+1)) "${issue_list[$i]}"

        # Show details
        local full_path="${ISSUE_DIR}/${issue_list[$i]}"
        if [[ -f "${full_path}/current_state.md" ]]; then
            local state_lines=$(wc -l < "${full_path}/current_state.md")
            print_cyan "    State: ${state_lines} lines"
        fi
    done

    echo ""

    # Prompt for selection
    print_yellow "Enter issue number to view details, or 'a' for all:"
    printf "${CYAN}> ${NC}"
    read -r selection

    if [[ "$selection" == "a" ]]; then
        show_all_issues_details
    elif [[ "$selection" =~ ^[0-9]+$ ]]; then
        local idx=$((selection - 1))
        if [[ $idx -ge 0 && $idx -lt ${#issue_list[@]} ]]; then
            show_issue_details "${issue_list[$idx]}"
        else
            print_red "Invalid selection"; exit 1
        fi
    else
        print_yellow "Press Enter to continue..."; read -r
    fi
}

show_all_issues_details() {
    for folder in "${ISSUE_DIR}"/*/; do
        if [[ -d "$folder" ]]; then
            local folder_name=$(basename "$folder")
            echo ""
            print_bold "=== ${folder_name} ==="

            # Get ID and label from folder name
            local id="${folder_name%%_*}"
            local label="${folder_name#*_}"
            print_green "ID: $id"
            print_green "Label: $label"

            echo ""
            print_bold "Files:"

            if [[ -f "${folder}/occurences.md" ]]; then
                print_cyan "  occurences.md ($(stat -c%s "${folder}/occurences.md") bytes)"
            fi

            if [[ -f "${folder}/current_state.md" ]]; then
                print_cyan "  current_state.md ($(stat -c%s "${folder}/current_state.md") bytes)"
            fi

            local log_count=$(find "${folder}logs/" -type f 2>/dev/null | wc -l)
            if [[ $log_count -gt 0 ]]; then
                print_cyan "  logs/ (${log_count} files)"
            fi

            echo ""
        fi
    done

    print_yellow "Press Enter to continue..."; read -r
}

show_issue_details() {
    local folder_name="$1"
    local full_path="${ISSUE_DIR}/${folder_name}"

    if [[ ! -d "$full_path" ]]; then
        print_red "Error: Issue not found: $folder_name"
        exit 1
    fi

    echo ""
    print_bold "=== ${folder_name} ==="

    # Get ID and label from folder name
    local id="${folder_name%%_*}"
    local label="${folder_name#*_}"
    print_green "ID: $id"
    print_green "Label: $label"

    echo ""
    print_bold "Directory Contents:"

    if [[ -f "${full_path}/occurences.md" ]]; then
        print_cyan "  occurences.md ($(stat -c%s "${full_path}/occurences.md") bytes)"
        echo ""
        print_bold "Occurrences (first 10 lines):"
        head -10 "${full_path}/occurences.md" | while read -r line; do
            print_yellow "    $line"
        done
    fi

    if [[ -f "${full_path}/current_state.md" ]]; then
        echo ""
        print_cyan "  current_state.md ($(stat -c%s "${full_path}/current_state.md") bytes)"
        echo ""
        print_bold "Current State:"
        head -10 "${full_path}/current_state.md" | while read -r line; do
            print_yellow "    $line"
        done
    fi

    local log_count=$(find "${full_path}logs/" -type f 2>/dev/null | wc -l)
    if [[ $log_count -gt 0 ]]; then
        echo ""
        print_cyan "  logs/ (${log_count} files)"
    fi

    echo ""
    print_yellow "Press Enter to continue..."; read -r
}

# ==================== STEP 5: UPDATE OPERATIONS ====================

update_issue_menu() {
    show_banner
    print_bold "Update Issue"
    echo ""

    # List all issues
    local issue_count=0
    declare -a issue_list

    for folder in "${ISSUE_DIR}"/*/; do
        if [[ -d "$folder" ]]; then
            ((issue_count++))
            local folder_name=$(basename "$folder")
            issue_list+=("$folder_name")
        fi
    done

    if [[ $issue_count -eq 0 ]]; then
        print_yellow "No issues found to update"; exit 1
    fi

    # Display numbered list
    print_bold "\nSelect an issue:"
    for ((i=0; i<${#issue_list[@]}; i++)); do
        printf "${CYAN}%d) ${NC}%s\n" $((i+1)) "${issue_list[$i]}"
    done

    echo ""
    print_yellow "Enter issue number [1-${issue_count}]:"
    printf "${CYAN}> ${NC}"
    read -r selection

    if [[ ! "$selection" =~ ^[0-9]+$ ]]; then
        print_red "Invalid input"; exit 1
    fi

    local idx=$((selection - 1))
    if [[ $idx -lt 0 || $idx -ge ${#issue_list[@]} ]]; then
        print_red "Out of range"; exit 1
    fi

    local selected_issue="${issue_list[$idx]}"
    update_issue_submenu "$selected_issue"
}

update_issue_submenu() {
    local issue_name="$1"
    local full_path="${ISSUE_DIR}/${issue_name}"

    show_banner
    print_bold "Update: ${issue_name}"
    echo ""
    echo "  1) Update ID Number"
    echo "  2) Update Label"
    echo "  3) Edit current_state.md"
    echo "  4) Add Log Files"
    echo "  0) Back to Main Menu"
    echo ""
    printf "${CYAN}Select option [0-4]: ${NC}"

    read -r choice

    case "$choice" in
        1) update_issue_id "$issue_name" ;;
        2) update_issue_label "$issue_name" ;;
        3) edit_current_state "$full_path" ;;
        4) add_logs "$full_path" ;;
        0) show_main_menu ;;
        *) print_yellow "Invalid option"; sleep 1; update_issue_submenu "$issue_name" ;;
    esac
}

update_issue_id() {
    local issue_name="$1"
    local full_path="${ISSUE_DIR}/${issue_name}"

    # Extract current ID and label
    local old_id="${issue_name%%_*}"
    local old_label="${issue_name#*_}"

    print_yellow "Current ID: $old_id"
    print_yellow "Enter new ID (5-15 digits) or 'UNKNOWN':"
    printf "${CYAN}> ${NC}"
    read -r new_id

    if ! validate_id "$new_id"; then
        print_yellow "Press Enter to continue..."; read -r
        update_issue_submenu "$issue_name"
        return
    fi

    # Create new folder name
    local safe_label=$(sanitize_label "$old_label")
    local new_folder="${ISSUE_DIR}/${new_id}_${safe_label}"

    # Check for conflict
    if [[ -d "$new_folder" ]]; then
        print_red "Error: Folder already exists: $(basename $new_folder)"
        print_yellow "Press Enter to continue..."; read -r
        update_issue_submenu "$issue_name"
        return
    fi

    # Rename folder
    mv "$full_path" "$new_folder"

    print_green "ID updated to: $new_id"
    print_yellow "Press Enter to continue..."; read -r
}

update_issue_label() {
    local issue_name="$1"
    local full_path="${ISSUE_DIR}/${issue_name}"

    # Extract current ID and label
    local old_id="${issue_name%%_*}"
    local old_label="${issue_name#*_}"

    print_yellow "Current Label: $old_label"
    print_yellow "Enter new label (max $MAX_LABEL_LENGTH chars):"
    printf "${CYAN}> ${NC}"
    read -r new_label

    if [[ -z "$new_label" ]]; then
        print_red "Error: Label cannot be empty"; exit 1
    fi

    # Sanitize label for filename
    local safe_new_label=$(sanitize_label "$new_label")

    # Check for conflict
    local new_folder="${ISSUE_DIR}/${old_id}_${safe_new_label}"
    if [[ -d "$new_folder" ]]; then
        print_red "Error: Folder already exists with that name"; exit 1
    fi

    # Rename folder
    mv "$full_path" "$new_folder"

    print_green "Label updated to: $new_label"
    print_yellow "Press Enter to continue..."; read -r
}

edit_current_state() {
    local full_path="$1"

    if [[ ! -f "${full_path}/current_state.md" ]]; then
        print_red "Error: File not found"; exit 1
    fi

    print_yellow "Editing current_state.md..."
    nano "${full_path}/current_state.md"

    print_green "Press Enter to continue..."; read -r
}

add_logs() {
    local full_path="$1"
    local logs_dir="${full_path}/logs/"

    print_yellow "Enter file path(s) to copy (space-separated, or * for all):"
    printf "${CYAN}> ${NC}"
    read -r files

    if [[ -z "$files" ]]; then
        print_red "Error: No files specified"; exit 1
    fi

    local copied=0
    for file in $files; do
        if [[ ! -f "$file" ]]; then
            print_yellow "Warning: File not found: $file"; continue
        fi

        # Check for existing file with same name
        local filename=$(basename "$file")
        if [[ -e "${logs_dir}${filename}" ]]; then
            print_yellow "File exists in logs/: $filename"
            print_yellow "Overwrite? (y/n)"
            printf "${CYAN}> ${NC}"
            read -r overwrite

            if [[ "$overwrite" != "y" ]]; then
                continue
            fi
        fi

        # Copy file to logs directory
        cp "$file" "$logs_dir"
        ((copied++))
    done

    print_green "$copied file(s) copied to logs/"
    print_yellow "Press Enter to continue..."; read -r
}

# ==================== STEP 6: SUMMARY GENERATION ====================

generate_summary_menu() {
    show_banner
    print_bold "Generate Summary"
    echo ""

    # List all issues
    local issue_count=0
    declare -a issue_list

    for folder in "${ISSUE_DIR}"/*/; do
        if [[ -d "$folder" ]]; then
            ((issue_count++))
            local folder_name=$(basename "$folder")
            issue_list+=("$folder_name")
        fi
    done

    if [[ $issue_count -eq 0 ]]; then
        print_yellow "No issues found"; exit 1
    fi

    # Display numbered list
    print_bold "\nSelect issue(s):"
    for ((i=0; i<${#issue_list[@]}; i++)); do
        printf "${CYAN}%d) ${NC}%s\n" $((i+1)) "${issue_list[$i]}"
    done

    echo ""
    print_yellow "Enter numbers separated by spaces, or 'all':"
    printf "${CYAN}> ${NC}"
    read -r selections

    if [[ "$selections" == "all" ]]; then
        generate_summary_for_all "${issue_list[@]}"
    else
        for sel in $selections; do
            if [[ "$sel" =~ ^[0-9]+$ ]]; then
                local idx=$((sel - 1))
                if [[ $idx -ge 0 && $idx -lt ${#issue_list[@]} ]]; then
                    generate_single_summary "${issue_list[$idx]}"
                fi
            fi
        done
    fi

    print_yellow "Press Enter to continue..."; read -r
}

generate_single_summary() {
    local issue_name="$1"
    local full_path="${ISSUE_DIR}/${issue_name}"

    # Extract ID for filename
    local id="${issue_name%%_*}"
    local summary_file="${SUMMARY_DIR}/summary_file_${id}.md"

    print_yellow "Generating summary: $(basename $summary_file)"

    # Create header
    cat > "$summary_file" << EOF
# Summary File - ${issue_name}

## Current State
EOF

    # Add current_state.md content
    if [[ -f "${full_path}/current_state.md" ]]; then
        cat "${full_path}/current_state.md" >> "$summary_file"
    else
        echo "(No current state)" >> "$summary_file"
    fi

    # Add separator and occurrences
    cat >> "$summary_file" << EOF

## Occurrences
EOF

    if [[ -f "${full_path}/occurences.md" ]]; then
        cat "${full_path}/occurences.md" >> "$summary_file"
    else
        echo "(No occurrences)" >> "$summary_file"
    fi

    # Add separator and logs section
    cat >> "$summary_file" << EOF

## Logs
EOF

    if [[ -d "${full_path}logs/" ]]; then
        local log_count=$(find "${full_path}logs/" -type f 2>/dev/null | wc -l)

        if [[ $log_count -eq 0 ]]; then
            echo "(No log files)" >> "$summary_file"
        else
            if [[ "$SUMMARY_LOG_MODE" == "content" ]]; then
                print_yellow "Including full content of log files..."

                for logfile in "${full_path}logs/"*; do
                    if [[ -f "$logfile" ]]; then
                        echo "" >> "$summary_file"
                        echo "### $(basename $logfile)" >> "$summary_file"
                        cat "$logfile" >> "$summary_file"
                    fi
                done
            else
                # Just list filenames
                find "${full_path}logs/" -type f 2>/dev/null | while read -r logfile; do
                    echo "- $(basename $logfile)" >> "$summary_file"
                done
            fi
        fi
    fi

    print_green "Summary saved to: $summary_file"

    # Ask if user wants to open it
    print_yellow "Open in nano? (y/n)"
    printf "${CYAN}> ${NC}"
    read -r answer

    if [[ "$answer" == "y" ]]; then
        nano "$summary_file"
    fi
}

generate_summary_for_all() {
    for issue_name in "$@"; do
        generate_single_summary "$issue_name"
        echo ""
    done
}

# ==================== STEP 8: HELP AND DOCUMENTATION ====================

show_help() {
    show_banner
    print_bold "Help - Error Viewer Bob2 v$VERSION"
    echo ""

    cat << EOF
${BOLD}Usage:${NC} ./error_viewer.sh

${BOLD}Menu Options:${NC}
  1) Create Issue
     - Enter ID (5-15 digits or 'UNKNOWN')
     - Enter label (< $MAX_LABEL_LENGTH chars)
     - Optional: Edit occurrences.md immediately

  2) Search Occurrences
     - Case-insensitive search across all occurences.md files
     - Uses egrep for pattern matching

  3) Search Issues (ID/Label)
     - View all issues with details
     - Select specific issue to view full information

  4) Update Issue
     - Update ID number (renames folder)
     - Update label (preserves ID, renames folder)
     - Edit current_state.md (opens in nano)
     - Add log files (copies to logs/ directory)

  5) Generate Summary
     - Create consolidated summary file
     - Includes: current_state.md, occurrences.md, and logs
     - Option to include full log content or filenames only

  6) Help
     - Display this help message

${BOLD}File Structure:${NC}
  ./issues/
    ${BOLD}${ID}_${label}/
      occurences.md       # Error occurrence records
      current_state.md    # Current issue status
      logs/               # Supporting log files

  ./summaries/
    summary_file_${ID}.md   # Generated summaries

${BOLD}Tips:${NC}
  - All searches are case-insensitive
  - IDs must be 'UNKNOWN' or 5-15 digits
  - Labels are automatically sanitized for filenames
  - Use nano editor for file editing (must be installed)
  - Duplicate lines in occurences.md are auto-removed

${BOLD}Configuration:${NC}
  See config.env for settings:
  - Color codes and output preferences
  - MAX_LABEL_LENGTH, SUMMARY_LOG_MODE
  - Editor preference (default: nano)

EOF

    print_yellow "Press Enter to continue..."; read -r
}

# ==================== MAIN ENTRY POINT ====================

main() {
    # Check if nano is available for editing
    if ! command -v nano &> /dev/null; then
        print_red "Warning: nano not found, using vim instead"
        EDITOR="vim"
    fi

    show_main_menu
}

# Run main function
main
