package csc207.g2.usecase.login;

public interface LoginOutputBoundary {
    void prepareSuccessView(LoginOutputData data);

    void prepareFailView(String errorMessage);
}
