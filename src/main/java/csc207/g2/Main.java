package csc207.g2;

import com.google.gson.GsonBuilder;
import csc207.g2.entities.Configuration;
import csc207.g2.framework.DesignSystemView;
import csc207.g2.framework.LoginView;
import csc207.g2.framework.Theme;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    private static final Path CONFIG_FILE = Path.of("config.json");
    private static final String LOGIN = "login";
    private static final String DESIGN_SYSTEM = "design system";

    static void main() {
        SwingUtilities.invokeLater(() -> {
            Theme.install();

            CardLayout cards = new CardLayout();
            JPanel pages = new JPanel(cards);
            pages.add(new LoginView(Main::saveConfig, () -> cards.show(pages, DESIGN_SYSTEM)), LOGIN);
            pages.add(new DesignSystemView(() -> cards.show(pages, LOGIN)), DESIGN_SYSTEM);

            JFrame frame = new JFrame("Canopy");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(pages);
            frame.setMinimumSize(new Dimension(640, 480));
            frame.setSize(960, 680);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Writes the login details to config.json, creating the file if it doesn't exist.
     */
    private static void saveConfig(String canvasDomain, String apiKey) {
        if (canvasDomain.isEmpty() || apiKey.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Enter your Canvas URL and API key.", "Canopy",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Configuration config = new Configuration();
        config.setCanvasDomain(canvasDomain);
        config.setApiKey(apiKey);
        try {
            Files.writeString(CONFIG_FILE, new GsonBuilder().setPrettyPrinting().create().toJson(config));
            JOptionPane.showMessageDialog(null, "Saved to " + CONFIG_FILE.toAbsolutePath(), "Canopy",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Couldn't save " + CONFIG_FILE + ": " + e.getMessage(), "Canopy",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
