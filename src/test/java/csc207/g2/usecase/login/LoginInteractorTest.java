package csc207.g2.usecase.login;

import csc207.g2.entities.AssignmentGroup;
import csc207.g2.entities.Configuration;
import csc207.g2.entities.Course;
import csc207.g2.usecase.ConfigDataAccessInterface;
import csc207.g2.usecase.gateway.CanvasDataAccessInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginInteractorTest {

    private final FakeCanvasDataAccess canvas = new FakeCanvasDataAccess();
    private final FakeConfigDataAccess config = new FakeConfigDataAccess();
    private final FakeLoginPresenter presenter = new FakeLoginPresenter();
    private final LoginInteractor interactor = new LoginInteractor(presenter, config, canvas);

    @ParameterizedTest
    @CsvSource({
            ", token",
            "'', token",
            "'   ', token",
            "canvas.example,",
            "canvas.example, ''",
            "canvas.example, '   '"
    })
    void execute_emptyDomainOrToken_callsFailView(String domain, String token) {
        interactor.execute(new LoginInputData(domain, token));

        assertNull(canvas.validatedCandidate);
        assertNull(config.saveAttempt);
        assertNull(presenter.output);
        assertEquals("Canvas domain/token cannot be null", presenter.errorMessage);
    }

    @Test
    void execute_invalidCredentials_callsFailView() {
        interactor.execute(new LoginInputData("https://canvas.example", "invalid-token"));

        assertEquals("invalid-token", canvas.validatedCandidate.getApiKey());
        assertNull(config.saveAttempt);
        assertNull(presenter.output);
        assertEquals("Failed to log in with provided token", presenter.errorMessage);
    }

    @Test
    void execute_validCredentials_savesConfigAndCallsSuccessView() {
        canvas.valid = true;

        interactor.execute(new LoginInputData("canvas.example/", "valid-token"));

        Configuration candidate = canvas.validatedCandidate;
        assertEquals("https://canvas.example", candidate.getCanvasDomain());
        assertEquals("valid-token", candidate.getApiKey());
        assertSame(candidate, config.loadConfig());
        assertTrue(config.silent);
        assertEquals(new LoginOutputData(true), presenter.output);
        assertNull(presenter.errorMessage);
    }

    @Test
    void execute_saveFailure_callsFailView() {
        canvas.valid = true;
        config.saveSucceeds = false;
        Configuration previous = config.loadConfig();

        interactor.execute(new LoginInputData("https://canvas.example", "valid-token"));

        assertNotNull(config.saveAttempt);
        assertSame(canvas.validatedCandidate, config.saveAttempt);
        assertSame(previous, config.loadConfig());
        assertNull(presenter.output);
        assertEquals("Couldn't save Canvas credentials", presenter.errorMessage);
    }

    @ParameterizedTest
    @CsvSource({
            ",",
            ", token",
            "'', token",
            "'   ', token",
            "https://canvas.example,",
            "https://canvas.example, ''",
            "https://canvas.example, '   '"
    })
    void attemptAutoLogin_missingOrBlankSavedCredentials_failsSilentlyWithoutValidating(String domain, String token) {
        Configuration saved = new Configuration();
        saved.setCanvasDomain(domain);
        saved.setApiKey(token);
        config.savedConfig = saved;

        interactor.attemptAutoLogin();

        assertNull(canvas.validatedCandidate);
        assertNull(config.saveAttempt);
        assertNull(presenter.output);
        assertTrue(presenter.failCalled);
        assertNull(presenter.errorMessage);
    }

    @Test
    void attemptAutoLogin_invalidSavedCredentials_callsFailViewWithMessage() {
        Configuration saved = new Configuration();
        saved.setCanvasDomain("https://canvas.example");
        saved.setApiKey("expired-token");
        config.savedConfig = saved;

        interactor.attemptAutoLogin();

        assertNotNull(canvas.validatedCandidate);
        assertEquals("https://canvas.example", canvas.validatedCandidate.getCanvasDomain());
        assertEquals("expired-token", canvas.validatedCandidate.getApiKey());
        assertNull(config.saveAttempt);
        assertNull(presenter.output);
        assertTrue(presenter.failCalled);
        assertEquals("Saved Canvas credentials could not be verified. Please log in again.", presenter.errorMessage);
    }

    @Test
    void attemptAutoLogin_validNormalizedSavedCredentials_skipsSaveAndCallsSuccessView() {
        canvas.valid = true;
        Configuration saved = new Configuration();
        saved.setCanvasDomain("https://canvas.example");
        saved.setApiKey("valid-token");
        config.savedConfig = saved;

        interactor.attemptAutoLogin();

        assertEquals(saved, canvas.validatedCandidate);
        assertNull(config.saveAttempt);
        assertEquals(new LoginOutputData(true), presenter.output);
        assertNull(presenter.errorMessage);
    }

    @Test
    void attemptAutoLogin_validUnnormalizedSavedCredentials_normalizesSavesAndCallsSuccessView() {
        canvas.valid = true;
        Configuration saved = new Configuration();
        saved.setCanvasDomain("canvas.example/");
        saved.setApiKey(" valid-token ");
        config.savedConfig = saved;

        interactor.attemptAutoLogin();

        assertEquals("https://canvas.example", canvas.validatedCandidate.getCanvasDomain());
        assertEquals("valid-token", canvas.validatedCandidate.getApiKey());
        assertSame(canvas.validatedCandidate, config.saveAttempt);
        assertTrue(config.silent);
        assertEquals(new LoginOutputData(true), presenter.output);
        assertNull(presenter.errorMessage);
    }

    private static final class FakeCanvasDataAccess implements CanvasDataAccessInterface {
        private boolean valid;
        private Configuration validatedCandidate;

        @Override
        public boolean validateCredentials(Configuration candidate) {
            validatedCandidate = candidate;
            return valid;
        }

        @Override
        public List<Course> getCourses() {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<AssignmentGroup> getAssignmentGroups(int id) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class FakeConfigDataAccess implements ConfigDataAccessInterface {
        private boolean saveSucceeds = true;
        private boolean silent;
        private Configuration savedConfig = new Configuration();
        private Configuration saveAttempt;

        @Override
        public Configuration loadConfig() {
            return savedConfig;
        }

        @Override
        public boolean saveConfig(Configuration candidate, boolean silent) {
            saveAttempt = candidate;
            this.silent = silent;
            if (saveSucceeds) {
                savedConfig = candidate;
            }
            return saveSucceeds;
        }

        @Override
        public void clearConfig(boolean silent) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class FakeLoginPresenter implements LoginOutputBoundary {
        private LoginOutputData output;
        private String errorMessage;
        private boolean failCalled;

        @Override
        public void prepareSuccessView(LoginOutputData data) {
            output = data;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.failCalled = true;
            this.errorMessage = errorMessage;
        }
    }
}
