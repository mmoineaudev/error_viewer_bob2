#!/bin/bash
# Error Viewer Bob2 - Simple Launcher Script
# Provides quick access to the main launcher
# Usage: ./error_viewer.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LAUNCHER="${SCRIPT_DIR}/bin/error_viewer_launcher.sh"

if [[ ! -f "$LAUNCHER" ]]; then
    echo "Error: Launcher not found at $LAUNCHER"
    exit 1
fi

chmod +x "$LAUNCHER"
exec "$LAUNCHER" "$@"
