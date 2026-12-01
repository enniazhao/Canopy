package csc207.g2.framework.dashboard;

import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.logout.LogoutController;
import csc207.g2.adapters.settings.SettingsViewModel;
import csc207.g2.adapters.settings.TextSizeOption;
import csc207.g2.adapters.settings.UpdateTextSizeController;
import csc207.g2.usecase.settings.TextSizeLevel;
import csc207.g2.usecase.settings.UpdateTextSizeInputBoundary;
import csc207.g2.usecase.settings.UpdateTextSizeInputData;
import org.junit.jupiter.api.Test;

import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsPanelTest {

    private final SettingsViewModel viewModel = new SettingsViewModel();
    private final List<TextSizeLevel> saved = new ArrayList<>();

    @Test
    void textSizeSliderSavesOnceWhenReleased() throws Exception {
        JSlider slider = newSlider();

        onUiThread(() -> {
            slider.setValueIsAdjusting(true);
            slider.setValue(TextSizeOption.EXTRA_LARGE.ordinal());
            slider.setValue(TextSizeOption.LARGE.ordinal());
        });
        assertTrue(saved.isEmpty(), "nothing is saved while the thumb is being dragged");

        onUiThread(() -> slider.setValueIsAdjusting(false));
        assertEquals(List.of(TextSizeLevel.LARGE), saved);
    }

    @Test
    void releasingOnTheSavedSizeDoesNotSave() throws Exception {
        JSlider slider = newSlider();

        onUiThread(() -> {
            slider.setValueIsAdjusting(true);
            slider.setValue(TextSizeOption.EXTRA_LARGE.ordinal());
            slider.setValue(TextSizeOption.DEFAULT.ordinal());
            slider.setValueIsAdjusting(false);
        });

        assertTrue(saved.isEmpty());
    }

    @Test
    void savedSizeMovesTheSliderWithoutSavingAgain() throws Exception {
        JSlider slider = newSlider();

        onUiThread(() -> viewModel.update(viewModel.getState().withTextSize(TextSizeOption.SMALL, null)));

        assertEquals(TextSizeOption.SMALL.ordinal(), slider.getValue());
        assertTrue(saved.isEmpty());
    }

    private JSlider newSlider() throws Exception {
        UpdateTextSizeInputBoundary recorder = new UpdateTextSizeInputBoundary() {
            @Override
            public void execute(UpdateTextSizeInputData inputData) {
                saved.add(inputData.textSize());
            }

            @Override
            public void loadSaved() {
            }
        };
        AtomicReference<JSlider> slider = new AtomicReference<>();
        onUiThread(() -> slider.set(findSlider(new SettingsPanel(viewModel, new LoginController(null), null,
                new UpdateTextSizeController(recorder), new LogoutController(null)))));
        return slider.get();
    }

    /** Runs {@code action} on the UI thread, then lets any work it queued there finish. */
    private static void onUiThread(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static JSlider findSlider(Container root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JSlider slider) {
                return slider;
            }
            if (child instanceof Container container) {
                JSlider found = findSlider(container);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
