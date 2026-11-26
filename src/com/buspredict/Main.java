package com.buspredict;

import com.buspredict.data.DataStore;
import com.buspredict.data.SeedData;
import com.buspredict.web.WebServer;

import java.io.File;

/**
 * Bus Crowd Predictor - program entry point.
 * Run it, then open http://localhost:8080 in a browser.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("=== Bus Crowd Predictor ===");
        System.out.println("Java version: " + System.getProperty("java.version"));
        System.out.println("Working directory: " + new File(".").getCanonicalPath());

        // 1) the in-memory database, filled with demo data
        DataStore db = new DataStore();
        SeedData.load(db);

        // 2) the web server
        File webDir = findWebFolder();
        WebServer server = new WebServer(webDir, db);
        int port = server.start(8080);

        String url = "http://localhost:" + port;
        System.out.println("Server started!  Open this address in your browser:  " + url);
        System.out.println("Admin login:     " + url + "/admin/login   (admin / admin123)");
        System.out.println("Press Ctrl+C to stop.");

        openBrowser(url);
    }

    /**
     * Locate the web resources whether the app is launched from the project
     * folder, from another working directory, or through the supplied launcher.
     */
    private static File findWebFolder() throws Exception {
        java.util.List<File> candidates = new java.util.ArrayList<File>();

        // Current working directory and its common project-folder layout.
        File cwd = new File(System.getProperty("user.dir"));
        candidates.add(new File(cwd, "web"));
        candidates.add(new File(cwd, "BusCrowd/web"));
        candidates.add(new File(cwd, "../web"));

        // Resolve the compiled class location: <project>/out/com/buspredict/Main.class.
        File classes = new File(Main.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        File project = classes.isDirectory() ? classes : classes.getParentFile();
        // Walk upward to find the project directory containing both src and web.
        for (int i = 0; i < 6 && project != null; i++, project = project.getParentFile()) {
            candidates.add(new File(project, "web"));
        }

        for (File candidate : candidates) {
            File templates = new File(candidate, "templates");
            File staticFiles = new File(candidate, "static");
            if (templates.isDirectory() && staticFiles.isDirectory()) {
                return candidate.getCanonicalFile();
            }
        }

        throw new IllegalStateException(
                "Cannot locate the web resources. Keep the 'web' folder beside 'src' and run START.bat.");
    }

    private static void openBrowser(String url) {
        try {
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
            }
        } catch (Throwable ignored) {
            // not important, the user can type the address manually
        }
    }
}
