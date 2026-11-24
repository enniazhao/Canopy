package csc207.g2.adapters.login;

import csc207.g2.adapters.ViewModel;

/**
 * ViewModel for the Login screen.
 */
public class LoginViewModel extends ViewModel<LoginState> {

    public static final String VIEW_NAME = "login";

    public LoginViewModel() {
        super(VIEW_NAME);
        setState(new LoginState());
    }
}
