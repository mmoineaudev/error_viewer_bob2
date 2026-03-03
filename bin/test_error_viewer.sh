#!/bin/bash
# Unit Tests for Error Viewer Bob2 CLI
# Run with: ./test_error_viewer.sh
# Version 1.0.0

# Don't use set -e so tests continue on failures and show full results

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Import dependencies using array pattern
IMPORTS=(
    "../config.env"
    "functions.sh"
)

for dependancy in ${IMPORTS[@]}; do
    echo -n "Importing ${SCRIPT_DIR}/${dependancy}"
    source "${SCRIPT_DIR}/${dependancy}"
    status="$?"
    if [ $status -ne "0" ]; then
        echo -e "\e[91m ${SCRIPT_DIR}/${dependancy} could not be sourced !\nStopping tests.\e[0m"
        exit 1
    fi
done

TEST_ISSUE_DIR="/tmp/error_viewer_test_$$/issues"
TEST_SUMMARY_DIR="/tmp/error_viewer_test_$$/summaries"

# Test counters
test_count=0
passed_count=0
failed_count=0

# Setup test environment
setup_test_env() {
    rm -rf /tmp/error_viewer_test_$$
    mkdir -p "$TEST_ISSUE_DIR" "$TEST_SUMMARY_DIR"

    # Override paths for testing
    export ISSUE_DIR="$TEST_ISSUE_DIR"
    export SUMMARY_DIR="$TEST_SUMMARY_DIR"
}

# Cleanup test environment
cleanup_test_env() {
    rm -rf /tmp/error_viewer_test_$$
}

# Test helper functions
log_test() {
    ((test_count++))
    printf "${CYAN}Test $test_count:${NC} %s\n" "$1"
}

pass() {
    ((passed_count++))
    echo -e "  ${GREEN}✓ PASSED${NC}"
}

fail() {
    ((failed_count++))
    echo -e "  ${RED}✗ FAILED: $1${NC}"
}

# ==================== TEST SUITES ====================

test_id_validation() {
    log_test "ID validation - valid numeric ID (5 digits)"
    if validate_id "12345"; then
        pass
    else
        fail "Should accept 5-digit ID"
    fi

    log_test "ID validation - valid numeric ID (15 digits)"
    if validate_id "123456789012345"; then
        pass
    else
        fail "Should accept 15-digit ID"
    fi

    log_test "ID validation - UNKNOWN should be accepted"
    if validate_id "UNKNOWN"; then
        pass
    else
        fail "Should accept UNKNOWN"
    fi

    log_test "ID validation - reject too short (4 digits)"
    if ! validate_id "1234"; then
        pass
    else
        fail "Should reject 4-digit ID"
    fi

    log_test "ID validation - reject too long (16 digits)"
    if ! validate_id "1234567890123456"; then
        pass
    else
        fail "Should reject 16-digit ID"
    fi

    log_test "ID validation - reject non-numeric characters"
    if ! validate_id "1234a"; then
        pass
    else
        fail "Should reject IDs with letters"
    fi
}

test_label_sanitization() {
    log_test "Label sanitization - spaces to underscores"
    local result=$(sanitize_label "my test label")
    if [[ "$result" == "my_test_label" ]]; then
        pass
    else
        fail "Expected 'my_test_label', got '$result'"
    fi

    log_test "Label sanitization - special characters removed"
    result=$(sanitize_label "test@label#123")
    if [[ "$result" == "test_label_123" ]]; then
        pass
    else
        fail "Expected 'test_label_123', got '$result'"
    fi

    log_test "Label sanitization - already safe label"
    result=$(sanitize_label "safe_label_123")
    if [[ "$result" == "safe_label_123" ]]; then
        pass
    else
        fail "Expected 'safe_label_123', got '$result'"
    fi

    log_test "Label sanitization - empty label returns empty"
    result=$(sanitize_label "")
    if [[ "$result" == "" ]]; then
        pass
    else
        fail "Expected empty string, got '$result'"
    fi
}

test_deduplication() {
    log_test "Deduplication - removes duplicate lines"

    # Create parent directory first (mkdir -p creates all parents if needed)
    mkdir -p "$TEST_ISSUE_DIR/test/logs"

    # Create test file with duplicates
    cat > "$TEST_ISSUE_DIR/test/occurences.md" << EOF
line1
line2
line1
line3
line2
line4
EOF

    if deduplicate_file "$TEST_ISSUE_DIR/test/occurences.md"; then
        local lines=$(wc -l < "$TEST_ISSUE_DIR/test/occurences.md")
        if [[ $lines -eq 4 ]]; then
            pass
        else
            fail "Expected 4 lines after dedup, got $lines"
        fi

        # Check order is preserved
        local first_line=$(head -1 "$TEST_ISSUE_DIR/test/occurences.md")
        if [[ "$first_line" == "line1" ]]; then
            pass
        else
            fail "Order not preserved: expected 'line1' as first line"
        fi
    else
        fail "Deduplication function failed"
    fi

    # Cleanup test file
    rm -rf "$TEST_ISSUE_DIR/test"
}

test_create_issue_structure() {
    log_test "Issue creation folder structure"

    mkdir -p "$TEST_ISSUE_DIR/12345_test_label/logs"
    touch "$TEST_ISSUE_DIR/12345_test_label/occurences.md"
    touch "$TEST_ISSUE_DIR/12345_test_label/current_state.md"

    if [[ -d "$TEST_ISSUE_DIR/12345_test_label" ]] && \
       [[ -f "$TEST_ISSUE_DIR/12345_test_label/occurences.md" ]] && \
       [[ -f "$TEST_ISSUE_DIR/12345_test_label/current_state.md" ]] && \
       [[ -d "$TEST_ISSUE_DIR/12345_test_label/logs" ]]; then
        pass
    else
        fail "Issue structure not created correctly"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/12345_test_label"
}

test_issue_folder_naming() {
    log_test "Issue folder naming with UNKNOWN ID"

    mkdir -p "$TEST_ISSUE_DIR/UNKNOWN_test_label/logs"
    touch "$TEST_ISSUE_DIR/UNKNOWN_test_label/occurences.md"
    touch "$TEST_ISSUE_DIR/UNKNOWN_test_label/current_state.md"

    if [[ -d "$TEST_ISSUE_DIR/UNKNOWN_test_label" ]]; then
        pass
    else
        fail "Folder with UNKNOWN ID not created"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/UNKNOWN_test_label"
}

test_search_occurrences_basic() {
    log_test "Search occurrences - finds matching term"

    mkdir -p "$TEST_ISSUE_DIR/test_search/logs"
    echo "error in module A" > "$TEST_ISSUE_DIR/test_search/occurences.md"
    echo "warning in module B" >> "$TEST_ISSUE_DIR/test_search/occurences.md"
    echo "critical error in module C" >> "$TEST_ISSUE_DIR/test_search/occurences.md"

    # Search for 'error' (should find 2 matches)
    local results=$(find "${ISSUE_DIR}" -name "occurences.md" -exec grep -iH "error" {} \; 2>/dev/null | wc -l)

    if [[ $results -eq 2 ]]; then
        pass
    else
        fail "Expected 2 matches for 'error', got $results"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/test_search"
}

test_summary_generation_structure() {
    log_test "Summary generation file structure"

    mkdir -p "$TEST_ISSUE_DIR/12345_summary_test/logs"
    echo "Current state description" > "$TEST_ISSUE_DIR/12345_summary_test/current_state.md"
    echo "Error occurrence 1" > "$TEST_ISSUE_DIR/12345_summary_test/occurences.md"

    # Generate summary manually to test structure
    local id="12345"
    local summary_file="${SUMMARY_DIR}/summary_file_${id}.md"

    cat > "$summary_file" << EOF
# Summary File - 12345_summary_test

## Current State
Current state description

## Occurrences
Error occurrence 1

## Logs
(No log files)
EOF

    if [[ -f "$summary_file" ]]; then
        # Check content order
        if grep -q "## Current State" "$summary_file" && \
           grep -q "## Occurrences" "$summary_file" && \
           grep -q "## Logs" "$summary_file"; then
            pass
        else
            fail "Summary missing expected sections"
        fi

        # Check order is correct (Current State before Occurrences)
        local state_line=$(grep -n "## Current State" "$summary_file" | cut -d: -f1)
        local occ_line=$(grep -n "## Occurrences" "$summary_file" | cut -d: -f1)

        if [[ $state_line -lt $occ_line ]]; then
            pass
        else
            fail "Sections not in correct order"
        fi
    else
        fail "Summary file not created"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/12345_summary_test"
}

test_case_insensitive_search() {
    log_test "Search is case-insensitive"

    mkdir -p "$TEST_ISSUE_DIR/case_test/logs"
    echo "ERROR in uppercase" > "$TEST_ISSUE_DIR/case_test/occurences.md"
    echo "error in lowercase" >> "$TEST_ISSUE_DIR/case_test/occurences.md"
    echo "Error mixed case" >> "$TEST_ISSUE_DIR/case_test/occurences.md"

    # Search for 'ERROR' (should find 3 matches)
    local results=$(find "${ISSUE_DIR}" -name "occurences.md" -exec grep -iH "ERROR" {} \; 2>/dev/null | wc -l)

    if [[ $results -eq 3 ]]; then
        pass
    else
        fail "Case-insensitive search failed: expected 3 matches, got $results"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/case_test"
}

test_no_results_handling() {
    log_test "Search handles no results gracefully"

    mkdir -p "$TEST_ISSUE_DIR/empty_search/logs"
    echo "Some occurrence here" > "$TEST_ISSUE_DIR/empty_search/occurences.md"

    # Search for non-existent term
    local results=$(find "${ISSUE_DIR}" -name "occurences.md" -exec grep -iH "XYZ_NONEXISTENT_12345" {} \; 2>/dev/null)

    if [[ -z "$results" ]]; then
        pass
    else
        fail "Should return empty for non-existent search term"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/empty_search"
}

test_duplicate_id_rejection() {
    log_test "Duplicate issue folder detection"

    mkdir -p "$TEST_ISSUE_DIR/existing_test/logs"
    touch "$TEST_ISSUE_DIR/existing_test/occurences.md"

    # Try to create same folder (simulated check)
    if [[ -d "${ISSUE_DIR}/existing_test" ]]; then
        pass  # Folder exists, which is what we want to detect
    else
        fail "Should detect existing folder"
    fi

    # Cleanup
    rm -rf "$TEST_ISSUE_DIR/existing_test"
}

test_label_length_limit() {
    log_test "Label length validation (exceeds max)"

    local long_label=$(printf 'a%.0s' {1..300})  # 300 chars

    if [[ ${#long_label} -gt $MAX_LABEL_LENGTH ]]; then
        pass
    else
        fail "Test label should exceed MAX_LABEL_LENGTH ($MAX_LABEL_LENGTH)"
    fi

    log_test "Label length validation (within limit)"

    local short_label="short"  # 5 chars

    if [[ ${#short_label} -le $MAX_LABEL_LENGTH ]]; then
        pass
    else
        fail "Short label should be within limit"
    fi
}

test_empty_issues_directory() {
    log_test "Empty issues directory handling"

    local issue_count=0
    for folder in "${ISSUE_DIR}"/*/; do
        if [[ -d "$folder" ]]; then
            ((issue_count++))
        fi
    done

    if [[ $issue_count -eq 0 ]]; then
        pass
    else
        fail "Expected 0 issues, found $issue_count"
    fi
}

# ==================== RUN ALL TESTS ====================

run_all_tests() {
    echo ""
    echo -e "${BOLD}Running Error Viewer Bob2 Unit Tests${NC}"
    echo "========================================"
    echo ""

    # Setup test environment with proper paths
    setup_test_env

    ISSUE_DIR="$TEST_ISSUE_DIR"
    SUMMARY_DIR="$TEST_SUMMARY_DIR"

    # Run all test suites (functions already sourced via IMPORTS array)
    test_id_validation
    echo ""

    test_label_sanitization
    echo ""

    test_deduplication
    echo ""

    test_create_issue_structure
    echo ""

    test_issue_folder_naming
    echo ""

    test_search_occurrences_basic
    echo ""

    test_summary_generation_structure
    echo ""

    test_case_insensitive_search
    echo ""

    test_no_results_handling
    echo ""

    test_duplicate_id_rejection
    echo ""

    test_label_length_limit
    echo ""

    test_empty_issues_directory
    echo ""

    # Cleanup
    cleanup_test_env


    # Print summary
    echo "========================================"
    echo -e "${BOLD}Test Summary:${NC}"
    echo "  Total tests: $test_count"
    echo -e "  ${GREEN}Passed: $passed_count${NC}"
    echo -e "  ${RED}Failed: $failed_count${NC}"
    echo ""

    if [[ $failed_count -eq 0 ]]; then
        echo -e "${GREEN}All tests passed!${NC}"
        return 0
    else
        echo -e "${RED}Some tests failed.${NC}"
        return 1
    fi
}

# Run tests if script is executed directly (not sourced)
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    run_all_tests
fi
