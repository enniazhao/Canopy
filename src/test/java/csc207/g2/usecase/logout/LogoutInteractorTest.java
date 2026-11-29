package csc207.g2.usecase.logout;

import csc207.g2.entities.Configuration;
import csc207.g2.usecase.ConfigDataAccessInterface;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogoutInteractorTest {

    private final List<String> events = new ArrayList<>();

    @Test
    void clearsCredentialsThenReportsSuccess() {
        logout(true);

        assertEquals(List.of("clear", "success"), events);
    }

    @Test
    void reportsFailureWhenCredentialsCannotBeCleared() {
        logout(false);

        assertEquals(List.of("clear", "fail"), events);
    }

    private void logout(boolean cleared) {
        ConfigDataAccessInterface config = new ConfigDataAccessInterface() {
            @Override
            public Configuration loadConfig() {
                return new Configuration();
            }

            @Override
            public boolean saveConfig(Configuration candidate) {
                return true;
            }

            @Override
            public boolean clearConfig() {
                events.add("clear");
                return cleared;
            }
        };
        new LogoutInteractor(new LogoutOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                events.add("success");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                events.add("fail");
            }
        }, config).execute();
    }
}
