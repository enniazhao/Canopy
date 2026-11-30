package csc207.g2.adapters.sync;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SyncControllerTest {

    @Test
    void secondSyncIsIgnoredWhileTheFirstIsStillRunning() throws InterruptedException {
        AtomicInteger runs = new AtomicInteger();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        SyncController controller = new SyncController(() -> {
            runs.incrementAndGet();
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread first = new Thread(controller::onSyncClicked);
        first.start();
        assertTrue(started.await(5, TimeUnit.SECONDS));

        controller.onSyncClicked(); // returns at once instead of starting a second sync
        assertEquals(1, runs.get());

        release.countDown();
        first.join(5000);
        controller.onSyncClicked();
        assertEquals(2, runs.get());
    }

    @Test
    void syncCanBeRetriedAfterOneThatThrew() {
        AtomicInteger runs = new AtomicInteger();
        SyncController controller = new SyncController(() -> {
            if (runs.incrementAndGet() == 1) {
                throw new IllegalStateException("boom");
            }
        });

        assertThrows(IllegalStateException.class, controller::onSyncClicked);
        controller.onSyncClicked();

        assertEquals(2, runs.get());
    }
}
