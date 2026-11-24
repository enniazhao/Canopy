package csc207.g2.adapters.login;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * State displayed by the Login view.
 */
@Getter
@Setter
@NoArgsConstructor
public class LoginState {

    private String canvasDomain = "";
    private String canvasToken = "";
    private String errorMessage = null;
    private boolean loggedIn = false;

    public LoginState(LoginState copy) {
        this.canvasDomain = copy.canvasDomain;
        this.canvasToken = copy.canvasToken;
        this.errorMessage = copy.errorMessage;
        this.loggedIn = copy.loggedIn;
    }
}
