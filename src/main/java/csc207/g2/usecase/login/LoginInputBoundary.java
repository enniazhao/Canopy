package csc207.g2.usecase.login;

public interface LoginInputBoundary {
    void execute(LoginInputData inputData);

    void attemptAutoLogin();
}
