#!/bin/bash
# Error Viewer Bob2 - Main Launcher Script
# Provides choice between Bash CLI and Java GUI versions
# Usage: ./error_viewer_launcher.sh
# Version 1.0.0

set -e

# Get script directory for relative paths
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APP_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

# Color output functions (ANSI codes)
print_red() { printf "\033[31m%s\033[0m\n" "$*"; }
print_green() { printf "\033[32m%s\033[0m\n" "$*"; }
print_blue() { printf "\033[34m%s\033[0m\n" "$*"; }
print_yellow() { printf "\033[33m%s\033[0m\n" "$*"; }
print_cyan() { printf "\033[96m%s\033[0m\n" "$*"; }
print_bold() { printf "\033[1m%s\033[0m\n" "$*"; }

# Display banner with ASCII art style
show_banner() {
    clear
    print_blue "╔════════════════════════════════════════╗"
    print_blue "║           Error Viewer Bob2            ║"
    print_blue "║         v1.0.0 - Enhanced Edition      ║"
    print_blue "╚════════════════════════════════════════╝"
    echo ""
}

# Show version selection menu (called once at startup, then loops on the chosen interface)
show_version_menu() {
    show_banner
    print_bold "Choose your preferred interface:"
    echo ""
    print_cyan "  [1] Bash CLI Version (Interactive Terminal)"
    print_cyan "  [2] Java GUI Version (Modern Windowed UI)"
    echo ""

    # Only ask for choice once at startup - the chosen interface will loop internally
    printf "${YELLOW}Select an option [1-2]: ${NC}"
    read -r choice

    case "$choice" in
        1)
            echo ""
            print_green "Selected: Bash CLI Version (will loop until you type 'exit')"
            run_bash_version
            ;;
        2)
            echo ""
            print_green "Selected: Java GUI Version (will loop until application is closed)"
            run_java_version
            ;;
        *) print_yellow "Invalid selection. Press Enter to try again..."; read -r; show_version_menu ;;
    esac
}

# Run Bash version with continuous loop for fluid usage
run_bash_version() {
    print_bold "\nStarting Bash CLI Version..."

    # Check if error_viewer.sh exists in parent directory
    BASH_SCRIPT="$APP_DIR/bin/error_viewer.sh"

    if [[ ! -f "$BASH_SCRIPT" ]]; then
        print_red "Error: Bash script not found at $BASH_SCRIPT"
        exit 1
    fi

    # Make sure it's executable
    chmod +x "$BASH_SCRIPT"

    # Loop for continuous fluid usage
    while true; do
        print_blue "╔════════════════════════════════════════╗"
        print_blue "║           Error Viewer Bob2            ║"
        print_blue "║         Bash CLI - v1.0.0              ║"
        print_blue "╚════════════════════════════════════════╝"

        # Run the main bash script (the user controls when to exit)
        "$BASH_SCRIPT"
    done
}

# Run Java version - launches GUI and returns immediately
run_java_version() {
    print_bold "\nStarting Java GUI Version..."

    # Check if JAR file exists
    JAR_FILE="$APP_DIR/target/error-viewer-bob2-1.0.0.jar"
    FALLBACK_JAR="$APP_DIR/target/*.jar"

    if [[ -f "$JAR_FILE" ]]; then
        JAVA_APP="$JAR_FILE"
    elif ls "$FALLBACK_JAR" 1>/dev/null 2>&1; then
        JAVA_APP=$(ls "$FALLBACK_JAR" | head -1)
    else
        print_red "Error: Java JAR file not found."
        print_yellow "Please build the project first with: mvn clean package"
        exit 1
    fi

    # Check if Java is installed
    if ! command -v java &> /dev/null; then
        print_red "Error: Java is not installed or not in PATH."
        print_yellow "Please install Java JDK and try again."
        exit 1
    fi

    # Get Java class name from the compiled classes
    CLASS_FILE="$APP_DIR/target/classes/com/errorviewerbob2/gui/ErrorViewerFrame.class"

    if [[ -f "$CLASS_FILE" ]]; then
        print_bold "Launching GUI Application..."

        # Run with java command using the class file (foreground, blocks)
        java -cp "$APP_DIR/target/classes:$APP_DIR/lib/*" \
             com.errorviewerbob2.gui.ErrorViewerFrame

    elif [[ -f "$JAVA_APP" ]]; then
        print_bold "Launching GUI Application from JAR..."
        java -jar "$JAVA_APP"
    fi

    print_green "\nApplication closed. Ready for next session!"
}

# Show help information (returns to version menu)
show_help() {
    clear
    print_blue "╔════════════════════════════════════════╗"
    print_blue "║           Error Viewer Bob2            ║"
    print_blue "║         Help - v1.0.0                  ║"
    print_blue "╚════════════════════════════════════════╝"
    echo ""

    print_bold "USAGE:"
    print_cyan "  ./error_viewer_launcher.sh"
    echo ""

    print_bold "INTERFACE OPTIONS:"
    print_yellow "  [1] Bash CLI Version"
    print_cyan "      - Interactive terminal-based interface"
    print_cyan "      - Continuous loop for fluid usage"
    print_cyan "      - Press Enter to continue, 'exit' to quit"
    echo ""

    print_yellow "  [2] Java GUI Version"
    print_cyan "      - Modern windowed graphical interface"
    print_cyan "      - Requires Java JDK installed"
    print_cyan "      - Best for visual management"
    echo ""

    print_bold "REQUIREMENTS:"
    print_yellow "  Bash CLI: bash, standard Unix utilities"
    print_yellow "  Java GUI: Java JDK (JRE not sufficient)"
    echo ""

    print_bold "BUILDING THE PROJECT:"
    print_cyan "  mvn clean package"
    echo ""

    print_bold "TROUBLESHOOTING:"
    print_yellow "  - If Java GUI fails, ensure Java is installed: java -version"
    print_yellow "  - If Bash CLI fails, check bin/error_viewer.sh exists and is executable"
    print_yellow "  - For GUI issues, try running with: mvn exec:java"
    echo ""

    read -p "${YELLOW}Press Enter to return... ${NC}"
    show_version_menu
}

# Main entry point - only ask for Java/Bash choice once at startup
main() {
    # Check if running as root (optional warning)
    if [[ $EUID -eq 0 ]]; then
        print_yellow "Warning: Running as root. Consider running as regular user."
    fi

    # Trap Ctrl+C for clean exit
    trap 'print_red "\nInterrupted by user."; exit 1' INT TERM

    # Ask for version selection once (the chosen interface will loop internally)
    show_version_menu
}

# Run main function
main "$@"
