# Error Viewer Bob2 - Bash CLI Interface

A command-line interface version of Error Viewer Bob2, providing the same functionality as the Java Swing GUI but accessible via terminal. Both interfaces write to the same file structure.

## Overview

This CLI application allows you to manage issue folders containing documentation and logs through a text-based menu system. It is fully compatible with the Java GUI application - both create identical folder structures and files.

## Features

- **Create Issues**: Create new issues with ID validation (1-15 digits or UNKNOWN)
- **Search Occurrences**: Search across all issue occurrences files
- **Browse Issues**: View list of all issues with details
- **Update Issues**: Edit current_state.md and occurences.md in nano editor
- **Generate Summaries**: Create markdown reports with optional log content
- **Deduplicate Occurrences**: Remove duplicate lines from occurrence files

## Prerequisites

- Bash 4.0+
- GNU coreutils (awk, sed, find)
- Nano text editor (for editing files)

## Usage

### Running the Application

```bash
cd /path/to/error_viewer_bob2
./bin/error_viewer.sh
```

Or from project root:

```bash
./bin/error_viewer.sh
```

### Menu Options

1. **Create Issue** - Create a new issue folder with ID and label
2. **Search Occurrences** - Search for text across all occurrence files
3. **Search Issues (ID/Label)** - Browse and filter issues by ID or label
4. **Update Issue** - Edit current_state.md and occurences.md
5. **Generate Summary** - Create markdown summary reports
6. **Help** - Display usage information
0. **Exit** - Close the application

## File Structure

Both CLI and GUI create identical structures:

```
issues/
├── 12345_error_in_module/
│   ├── occurences.md        # List of error occurrences (one per line)
│   ├── current_state.md     # Current state documentation
│   └── logs/                # Log files directory
│       ├── app.log
│       └── debug.log
├── 67890_timeout_error/
│   └── ...
└── UNKNOWN_unknown_issue/
    └── ...

summaries/
├── summary_file_12345.md
└── summary_file_67890.md
```

## Configuration

The CLI reads configuration from `../config.env`:

- `VERSION`: Application version (default: 1.0.0)
- `APP_NAME`: Display name (default: Error Viewer Bob2)
- `ISSUE_DIR`: Issues directory path (default: ./issues)
- `SUMMARY_DIR`: Summaries directory path (default: ./summaries)
- `MAX_LABEL_LENGTH`: Maximum label length in characters (default: 250)
- `ID_PATTERN`: Regex pattern for valid IDs

## Label Sanitization

Labels are sanitized to ensure safe filenames:
- Spaces converted to underscores
- Special characters replaced with underscores
- Multiple consecutive spaces collapsed to single underscore

**Example:**
```
Input: "Error in @UserService#123"
Output: "Error_in_UserService_123"
```

## Deduplication

The CLI uses `awk` for deduplication, which:
- Preserves the order of first occurrences
- Removes subsequent duplicate lines
- Reports number of duplicates removed

**Example:**
```
Input (5 lines):
  Error A
  Error B  
  Error A
  Warning C
  Error B

Output (3 lines):
  Error A
  Error B
  Warning C

Duplicates removed: 2
```

## Search Functionality

### Search Occurrences
Searches all `occurences.md` files case-insensitively. Results show file path and matching line content.

### Browse Issues
Lists all issues with their ID, label, and file sizes. Allows filtering by issue number or viewing all details.

## Updating an Issue

When selecting "Update Issue":
1. Choose the issue from the list
2. Edit `current_state.md` in nano (Ctrl+X to save/exit)
3. Edit `occurences.md` in nano if desired
4. Optionally deduplicate occurrences file

## Generating Summaries

Choose between two modes:
- **Names Only**: Lists log filenames only (faster, smaller output)
- **Full Content**: Includes complete log file contents

Summary files are saved to `summaries/` directory with format: `summary_file_{ID}.md`

## Known Limitations

1. **Editor Dependency**: Requires nano text editor for editing files
2. **No Visual Preview**: Cannot preview log file content within CLI
3. **Single User**: No file locking - concurrent edits may cause conflicts
4. **No Drag-and-Drop**: File upload must be done via manual file operations

## Comparison with Java GUI

| Feature | CLI | Java GUI |
|---------|-----|----------|
| Create Issue | ✓ Menu-driven | ✓ Form dialogs |
| Search Occurrences | ✓ Text output | ✓ Dialog results |
| Browse Issues | ✓ Numbered list | ✓ Table view |
| Edit Content | ✓ Nano editor | ✓ In-GUI editors |
| Log Management | Manual copy | Upload button + drag-drop |
| Generate Summary | ✓ Menu option | ✓ GUI dialog |
| Visual Preview | ✗ No | ✓ Yes |

Both interfaces produce identical output files.

## Troubleshooting

### "Configuration file not found"
Ensure you're running from the `bin/` directory or that `config.env` exists in the parent directory.

### "nano: command not found"
Install nano: `sudo apt-get install nano`

### Issues not appearing after creation
Verify ISSUE_DIR path is correct and you have write permissions.

## Development

To modify behavior, edit functions in `functions.sh`:
- `validate_id()` - ID format validation
- `sanitize_label()` - Label sanitization rules
- `deduplicate_file()` - Deduplication algorithm

## License

This CLI interface is provided as-is for educational and practical use.
```

Now let me run the tests to verify everything works: