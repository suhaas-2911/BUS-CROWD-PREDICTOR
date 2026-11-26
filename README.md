# Bus Crowd Predictor

A Java-based prototype that demonstrates how bus passenger crowd levels can be estimated and how commuters can compare departure times.

## What this project does

- Estimates passenger occupancy using route, date/time, weather and boarding-stop inputs.
- Classifies predicted crowd levels.
- Compares nearby departure times and identifies a less-crowded option (Smart Pick).
- Provides a browser-based interface backed by a Java HTTP server.

## Technology

- Java (JDK 8 or newer; JDK 11+ recommended)
- Java's built-in `HttpServer` for the local web server
- HTML, CSS and JavaScript for the browser interface
- Java collections and in-memory application data

No external Java libraries or build tools are required by the current source.

## Run on Windows

1. Install a Java JDK (not just a JRE). Recommended: https://adoptium.net/
2. Extract the complete ZIP folder.
3. Open the extracted `BusCrowd` folder.
4. Double-click `START.bat` (or `run.bat`). This opens a persistent Command Prompt window.
5. The launcher checks Java, compiles the sources and starts the server. The window stays open on errors so you can read them.
6. If the browser does not open automatically, copy the URL printed in the command window (usually `http://localhost:8080`) into a browser.
7. Keep the Command Prompt window open while using the application. Press `Ctrl+C` to stop it.

You can extract the folder to a different location; the launcher changes to its own folder before compiling and starting.

## Run on macOS / Linux

Install a JDK, extract the ZIP, open a terminal in the `BusCrowd` folder and run:

```sh
chmod +x START.sh
./START.sh
```

Open the URL printed in the terminal. Keep the terminal running while using the app.

## Project structure

- `src/com/buspredict/Main.java` — application entry point and startup.
- `model/` — domain classes such as buses, routes, stops and telemetry.
- `data/` — in-memory data store and demonstration data loader.
- `service/` — prediction and departure-comparison logic.
- `dto/` — request/result data-transfer classes.
- `web/` — HTTP server, routing, controllers, request/response handling.
- `web/templates/` — HTML templates.
- `web/static/` — CSS, JavaScript and images.
- `out/` — generated `.class` files created by the launcher; safe to regenerate.

## Data, assumptions and real-world applicability

**This submission is a prototype, not a live RTC integration.** The current project loads predefined demonstration data and uses simulated/demo telemetry where applicable. It does not connect to an official RTC database, live GPS feed or live onboard passenger-counting hardware. A displayed prediction must therefore not be presented as a verified real-time passenger count.

See [REAL_WORLD_APPLICABILITY.md](REAL_WORLD_APPLICABILITY.md) for the full explanation and proposed integration path.

## Important limitations

- The current data store is in memory. Data changes are not guaranteed to persist after the application is stopped.
- Prediction factors and sample records are demonstration assumptions; they have not been calibrated against a verified live RTC dataset.
- The current server is intended for local demonstration. It is not hardened for public internet exposure or production workloads.
- The demo admin credentials, if shown in the application, must be replaced with secure authentication before any real deployment.

## Troubleshooting

- **`java` or `javac` not found:** install a JDK and reopen the command window.
- **Compilation error:** keep the command window open and read the compiler message. Ensure the ZIP was fully extracted.
- **Port 8080 is busy:** the server attempts subsequent ports automatically; use the exact URL printed at startup.
- **Browser did not open:** manually open the URL printed by the launcher.
- **Page or images are missing:** ensure the `web` folder remains beside `src`; do not move individual folders out of the project.
- **Application stops:** read the error in the command window. Do not close it before noting the message.

## Suggested evaluation demonstration

1. Start the application using `START.bat`.
2. Show that the home page loads.
3. Submit predictions with different times/routes/weather inputs.
4. Compare departure options and show Smart Pick.
5. Explain that the current dataset is seeded/demo data and describe how real schedules and passenger-count data could be integrated.
