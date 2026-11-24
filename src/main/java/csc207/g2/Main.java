package csc207.g2;

import csc207.g2.app.AppBuilder;
import csc207.g2.framework.design.Theme;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new AppBuilder()
                    .addSyncUseCase()
                    .addLoginView()
                    .addDesignSystemView()
                    .addDashboardView()
                    .build()
                    .setVisible(true);
        });
    }
}