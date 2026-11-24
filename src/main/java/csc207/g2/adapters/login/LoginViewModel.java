package csc207.g2.adapters.login;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class LoginViewModel {

    public enum ErrorField {
        NONE,
        DOMAIN,
        API_KEY,
        BOTH
    }

    public static final String STATE_CHANGED = "stateChanged";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private String errorMessage;
    private ErrorField errorField = ErrorField.NONE;
    private String loggedInDomain;

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public ErrorField getErrorField() {
        return errorField;
    }

    public String getLoggedInDomain() {
        return loggedInDomain;
    }

    public void setLoginSuccess(String domain) {
        this.loggedInDomain = domain;
        this.errorMessage = null;
        this.errorField = ErrorField.NONE;
        support.firePropertyChange(STATE_CHANGED, null, domain);
    }

    public void setError(String errorMessage, ErrorField errorField) {
        this.errorMessage = errorMessage;
        this.errorField = errorField != null ? errorField : ErrorField.NONE;
        this.loggedInDomain = null;
        support.firePropertyChange(STATE_CHANGED, null, errorMessage);
    }
}