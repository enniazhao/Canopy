package csc207.g2.framework.login;

import csc207.g2.adapters.login.LoginController;
import csc207.g2.adapters.login.LoginViewModel;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginViewTest {

    @Test
    void loginRunsOffTheUiThreadAndIgnoresRepeatAttempts() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicBoolean onUiThread = new AtomicBoolean(true);
        AtomicInteger attempts = new AtomicInteger();
        LoginView view = new LoginView(new LoginViewModel(), new LoginController(null), () -> { });
        Runnable slowAttempt = () -> {
            attempts.incrementAndGet();
            onUiThread.set(SwingUtilities.isEventDispatchThread());
            started.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        // Returns while the attempt is still waiting, so the UI thread is free.
        SwingUtilities.invokeAndWait(() -> {
            view.runInBackground(slowAttempt);
            view.runInBackground(slowAttempt);
        });

        assertTrue(started.await(5, TimeUnit.SECONDS));
        assertFalse(onUiThread.get());
        assertEquals(1, attempts.get());
        release.countDown();
    }
}
