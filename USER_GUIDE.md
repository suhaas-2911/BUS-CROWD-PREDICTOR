# Quick User Guide

## Start the application

### Windows
1. Extract the ZIP completely.
2. Open the `BusCrowd` folder.
3. Double-click `START.bat` (or `run.bat`). A persistent Command Prompt window opens.
4. Wait until the window reports that the server has started. If startup fails, leave the window open and read the displayed error.
5. Open the URL printed in the terminal if the browser does not open automatically.

### macOS / Linux
1. Extract the ZIP.
2. Open a terminal in the `BusCrowd` folder.
3. Run `chmod +x START.sh && ./START.sh`.
4. Open the URL printed in the terminal.

## While using the application

Keep the launcher terminal open. Closing it or pressing Ctrl+C stops the local server. If port 8080 is occupied, the application tries the next available port and prints the actual URL.

## Stop the application

Return to the terminal window and press `Ctrl+C`.

## Notes

- The project requires a Java JDK because it compiles the source when launched.
- The application is a local prototype; the URL is normally accessible only from the computer running it.
- Predictions use demonstration data and are not live RTC passenger counts.
