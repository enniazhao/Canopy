package csc207.g2.framework.components;

import javax.swing.SwingUtilities;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Runs slow work, such as network calls, away from the Swing event dispatch thread. */
public final class BackgroundTask {

    private BackgroundTask() {
    }

    /**
     * Runs a task asynchronously and dispatches completion or error callbacks on the EDT.
     *
     * @param work    runs on a background thread
     * @param onDone  runs on the event dispatch thread when the work ends, successfully or not
     * @param onError runs on the event dispatch thread if the work threw
     */
    public static void run(Runnable work, Runnable onDone, Consumer<Throwable> onError) {
        CompletableFuture.runAsync(work).whenComplete((ignored, failure) -> SwingUtilities.invokeLater(() -> {
            onDone.run();
            if (failure != null) {
                onError.accept(failure.getCause() != null ? failure.getCause() : failure);
            }
        }));
    }
}
