package csc207.g2.usecase.logout;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogoutInteractorTest {

    private final List<String> events = new ArrayList<>();

    @Test
    void clearsCachedCoursesAndCredentialsThenReportsSuccess() {
        logout(true, true);

        assertEquals(List.of("clearCache", "clear", "success"), events);
    }

    @Test
    void reportsFailureWhenCredentialsCannotBeCleared() {
        logout(true, false);

        assertEquals(List.of("clearCache", "clear", "fail"), events);
    }

    @Test
    void staysLoggedInWhenCachedCoursesCannotBeCleared() {
        logout(false, true);

        assertEquals(List.of("clearCache", "fail"), events);
    }

    private void logout(boolean cacheCleared, boolean cleared) {
        new LogoutInteractor(new LogoutOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                events.add("success");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                events.add("fail");
            }
        }, () -> {
            events.add("clear");
            return cleared;
        }, () -> {
            events.add("clearCache");
            return cacheCleared;
        }).execute();
    }
}
