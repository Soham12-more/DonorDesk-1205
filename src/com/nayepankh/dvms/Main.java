package com.nayepankh.dvms;

import com.nayepankh.dvms.db.DatabaseManager;
import com.nayepankh.dvms.service.FoundationService;
import com.nayepankh.dvms.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point.
 *
 * <p>Starts the Swing event-dispatch thread, applies the Nimbus look-and-feel,
 * opens (and seeds, on first run) the SQLite database, then shows the main window.
 * A shutdown hook closes the database connection cleanly on exit.</p>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        applyLookAndFeel();

        // Open the database up front so first-run seeding happens before the UI loads.
        DatabaseManager.getConnection();
        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseManager::close));

        SwingUtilities.invokeLater(() -> {
            FoundationService service = new FoundationService();
            new MainFrame(service).setVisible(true);
        });
    }

    private static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the default cross-platform look-and-feel.
        }
    }
}
