# Error Viewer Bob2 - Launchers Documentation

## Overview

Error Viewer Bob2 provides two distinct interfaces for managing error issues:

1. **Bash CLI Version** - Interactive terminal-based interface with continuous loop support
2. **Java GUI Version** - Modern windowed graphical interface with enhanced styling and colors

This document explains how to use both versions through the launcher system.

---

## Quick Start

### Using the Launcher (Recommended)

```bash
# Navigate to project directory
cd /path/to/error_viewer_bob2

# Run the main launcher
./error_viewer.sh
```

The launcher will present a menu:
- **[1] Bash CLI Version** - For terminal-based interaction
- **[2] Java GUI Version** - For graphical interface (requires Java)

---

## Interface 1: Bash CLI Version

### Description
An interactive, terminal-based interface that runs in continuous loop mode for fluid usage. Perfect for quick operations and scripting integration.

### Features
- ✅ Continuous loop - Press Enter to continue between operations
- ✅ Type 'exit' or press Ctrl+C to quit at any time
- ✅ Full issue management (create, search, update)
- ✅ Occurrence searching across all issues
- ✅ Summary generation
- ✅ Color-coded output for better readability

### Requirements
```bash
# Required tools
- bash 4.0+
- Standard Unix utilities: find, grep, awk, sed, nano/vim
```

### Usage Examples

#### Basic Launch
```bash
./error_viewer.sh
```

#### Direct Bash Script Execution
```bash
cd /path/to/error_viewer_bob2/bin
./error_viewer.sh
```

#### With Custom Editor (if nano not available)
Edit `bin/functions.sh` and change:
```bash
EDITOR="vim"  # or "emacs", "code --wait"
```

### Continuous Loop Behavior

The Bash CLI version operates in a continuous loop:

1. **Start** - Application launches with main menu
2. **Complete Operation** - After each operation, press Enter to continue
3. **Exit Options**:
   - Press `Enter` at the prompt to return to menu
   - Type `exit` or `quit` and press Enter to quit

### Menu Structure

```
╔════════════════════════════════════════╗
║           Error Viewer Bob2            ║
║         Bash CLI - v1.0.0              ║
╚════════════════════════════════════════╝

Main Menu:
  1) Create Issue
  2) Search Occurrences
  3) Search Issues (ID/Label)
  4) Update Issue
  5) Generate Summary
  6) Help
  0) Exit
```

---

## Interface 2: Java GUI Version

### Description
A modern, windowed graphical interface with enhanced styling, colors, and a polished user experience. Built with Java Swing for cross-platform compatibility.

### Features
- ✅ Modern gradient-based UI design
- ✅ Color-coded sections and highlights
- ✅ Side-by-side issue list and detail view
- ✅ Drag-and-drop log file support
- ✅ Custom table cell rendering with selection highlighting
- ✅ HTML-formatted dialogs and messages
- ✅ Rounded corners and smooth transitions

### Requirements

#### System Requirements
```bash
# Java Development Kit (JDK) - JRE is NOT sufficient
java version "1.8" or higher

# Verify installation
java -version
```

#### Build the Project First
If you haven't built the project yet:
```bash
cd /path/to/error_viewer_bob2
mvn clean package
```

### Usage Examples

#### Via Launcher (Recommended)
```bash
./error_viewer.sh
# Select option [2] Java GUI Version
```

#### Direct JAR Execution
```bash
cd /path/to/error_viewer_bob2/target
java -jar error-viewer-bob2-1.0.0.jar
```

#### Direct Class Execution (Development)
```bash
cd /path/to/error_viewer_bob2
mvn exec:java -Dexec.mainClass="com.errorviewerbob2.gui.ErrorViewerFrame"
```

### GUI Layout

The Java GUI version features a three-panel layout:

```
┌─────────────────────────────────────────────────────┐
│  [Create New Issue] [Search Occurrences]            │
│  [Generate Summary] [Refresh List]                  │
│  Log Mode: [Names ▼] (or drag & drop files below)   │
│  Tip: Select an issue first before uploading logs...│
├───────────────────────┬─────────────────────────────┤
│                       │                             │
│  ISSUE LIST           │  ISSUE DETAILS              │
│  ┌─────────────────┐ │  Issue: [Selected Folder]    │
│  │ #  ID   Label   │ │  ┌─────────────────────────┐│
│  │ 123 ABC Error   │ │  │ Current State           ││
│  │ DEF Bug         │ │  │                         ││
│  └─────────────────┘ │  ├─────────────────────────┤│
│                       │  │ Occurrences             ││
│                       │  │                         ││
│                       │  ├─────────────────────────┤│
│                       │  │ Log Files               ││
│                       │  │ [file1.log] [file2.log] ││
│                       │  │ └── Content Viewer      ││
│                       │  │                         ││
│                       │  │ [Save State] [Dedup]    ││
│                       │  └─────────────────────────┘│
│                       │                             │
└───────────────────────┴─────────────────────────────┘
```

### GUI Features Explained

#### Issue List Panel (Left)
- **Filter by ID** - Type to filter issues in real-time
- **Selection Highlighting** - Blue gradient background when selected
- **Bold Headers** - Clear column labels for easy scanning

#### Detail Panel (Right)
- **Current State Editor** - Edit the current state of an issue
- **Occurrences Editor** - Manage and deduplicate occurrences
- **Log Files Section**:
  - List view with file icons 📄📁
  - Content viewer for selected log files
  - Drag-and-drop support from anywhere

#### Action Buttons
- **Primary Button (Blue Gradient)**: Create New Issue
- **Secondary Button (White)**: Search, Generate Summary, Refresh, etc.

---

## Comparison Table

| Feature | Bash CLI | Java GUI |
|---------|----------|----------|
| Interface Type | Terminal-based | Windowed Graphical |
| Continuous Loop | ✅ Yes | ❌ Single session |
| Visual Styling | Basic ANSI colors | Modern gradients & colors |
| Drag-and-Drop | ❌ No | ✅ Yes |
| File Icons | Text-only | Emoji icons 📄📁 |
| Table Rendering | Simple text | Gradient selection highlight |
| Dialog Formatting | Plain text | HTML-formatted |
| Requirements | bash + utilities | Java JDK 8+ |
| Best For | Scripting, quick ops | Visual management |

---

## Troubleshooting

### Bash CLI Issues

#### "nano not found" Error
```bash
# Install nano (Debian/Ubuntu)
sudo apt install nano

# Or use vim instead
sudo apt install vim
```

#### Permission Denied
```bash
chmod +x bin/error_viewer.sh
chmod +x error_viewer.sh
```

### Java GUI Issues

#### "Java not found" Error
```bash
# Check if Java is installed
java -version

# Install OpenJDK (Debian/Ubuntu)
sudo apt install openjdk-17-jdk

# Or download from https://adoptium.net/
```

#### "JAR file not found" Error
```bash
# Build the project first
cd /path/to/error_viewer_bob2
mvn clean package

# Verify JAR was created
ls -la target/*.jar
```

#### GUI Not Appearing
- Ensure you're running on a display (not headless server)
- Try setting DISPLAY variable: `export DISPLAY=:0`
- Check for Java errors in terminal output

---

## File Structure

```
error_viewer_bob2/
├── bin/
│   ├── error_viewer.sh              # Bash CLI script
│   ├── error_viewer_launcher.sh     # Main launcher (NEW)
│   └── functions.sh                 # Shared bash functions
├── target/
│   ├── classes/                     # Compiled Java classes
│   └── error-viewer-bob2-1.0.0.jar  # Built JAR file
├── issues/                          # Issue folders (created by app)
├── summaries/                       # Generated summaries
├── journal/                         # Application logs
├── config.env                       # Configuration file
└── error_viewer.sh                  # Root launcher (NEW)
```

---

## Keyboard Shortcuts

### Bash CLI Version
- `Enter` - Continue to next operation
- `exit` / `quit` - Exit application
- `Ctrl+C` - Force exit

### Java GUI Version
- Standard Swing shortcuts apply:
  - `Alt+F4` - Close window
  - `Ctrl+S` - Save (if implemented)
  - Mouse interactions for drag-and-drop

---

## Configuration

Edit `config.env` to customize behavior:

```bash
# Editor preference (for Bash CLI)
EDITOR="nano"  # or "vim", "emacs"

# Maximum label length
MAX_LABEL_LENGTH=100

# Summary log mode
SUMMARY_LOG_MODE="names"  # or "content"
```

---

## Tips & Best Practices

### For Bash CLI Users
1. **Use continuous loop** - Press Enter to quickly chain operations
2. **Type 'exit' cleanly** - Avoids force-quit issues
3. **Filter efficiently** - Use the filter field for quick searches
4. **Deduplicate regularly** - Keep occurrences.md clean

### For Java GUI Users
1. **Drag-and-drop files** - Faster than file dialogs
2. **Use selection highlighting** - Click to see selected issue clearly
3. **HTML-formatted messages** - Read detailed search results better
4. **Close gracefully** - Use window close button, not task manager

---

## Getting Help

### Check Version Information
```bash
# Bash CLI
./error_viewer.sh
# Select option [6] Help

# Java GUI
java -jar target/error-viewer-bob2-1.0.0.jar
# Look at About dialog in GUI
```

### Report Issues
When reporting bugs, include:
- Which version you're using (Bash or Java)
- Operating system and version
- Error messages shown
- Steps to reproduce the issue

---

## License & Credits

Error Viewer Bob2 v1.0.0 - Enhanced Edition

Built with:
- Bash scripting for CLI interface
- Java Swing for GUI interface
- Maven for project management

No external dependencies required!