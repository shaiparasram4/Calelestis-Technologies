/*
 * Calelestis Technologies | Global Security Operations System
 * Student / project owner: Shai Rashada-Parasram
 * Northeastern University | INFO 5100 Final Project
 */
// Place this source file in the shared com.calelestis Java package.
package com.calelestis;
// Import the desktop UI components.
import javax.swing.*;
// Create an in-memory screenshot for the UI smoke test.
import java.awt.image.BufferedImage;
// Write the screenshot as a PNG file.
import javax.imageio.ImageIO;
// Create an isolated temporary test directory.
import java.nio.file.Files;
// Specify the screenshot output file.
import java.io.File;
/** Optional desktop smoke test; requires a graphical environment. */
// Exercise Swing screens in a graphical test environment.
public final class UiSmoke {
    // Application entry point.
    public static void main(String[] args) throws Exception {
        // Create an isolated temporary directory for test data.
        System.setProperty("user.home", Files.createTempDirectory("calelestis-ui-test").toString());
        // Run Swing operations on the event dispatch thread.
        SwingUtilities.invokeAndWait(() -> {
            // Attempt the following operation; exceptions are handled by the matching catch or finally block.
            try {
                // Store the calculated or selected app value for use in this operation.
                App app = new App(true);
                // Make the application window visible.
                app.setVisible(true);
                // Authenticate the supplied username and password and obtain the corresponding account.
                app.user = app.service.login("admin", Seed.DEMO_PASSWORD.toCharArray());
                // Build the workspace for the selected test account.
                app.workspace();
                // Store the calculated or selected tabs value for use in this operation.
                JTabbedPane tabs = (JTabbedPane)((JPanel)app.getContentPane()).getComponent(1);
                // Store the calculated or selected i value for use in this operation.
                for (int i = 0; i < tabs.getTabCount(); i++) {
                    // Select the specified tab in the Swing tabbed pane.
                    tabs.setSelectedIndex(i);
                    // Lay out the Swing components before the next test step.
                    app.validate();
                }
                // Select the specified tab in the Swing tabbed pane.
                tabs.setSelectedIndex(0);
                // Lay out the Swing components before the next test step.
                app.validate();
                // Begin the main block.
                if (args.length > 0) {
                    // Allocate an image matching the application window dimensions.
                    BufferedImage image = new BufferedImage(app.getWidth(), app.getHeight(), BufferedImage.TYPE_INT_RGB);
                    // Render the Swing window into the screenshot image.
                    app.paint(image.getGraphics());
                    // Write the captured screenshot to the requested PNG path.
                    ImageIO.write(image, "png", new File(args[0]));
                }
                // Authenticate the supplied username and password and obtain the corresponding account.
                app.user = app.service.login("soc_analyst", Seed.DEMO_PASSWORD.toCharArray());
                // Build the workspace for the selected test account.
                app.workspace();
                // Exercise the workspace save-and-refresh behavior.
                app.refresh(2);
                // Release the graphical window after the smoke test.
                app.dispose();
                // Print a test result to the console.
                System.out.println("PASS: Swing administrator and SOC workspaces, all admin tabs and refresh");
            }
            // Begin the main block.
            catch (Exception e) {
                // Stop this operation and report the underlying error.
                throw new RuntimeException(e);
            }
        });
        // Terminate the smoke-test JVM successfully after disposing of its window.
        System.exit(0);
    }
}
