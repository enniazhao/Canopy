package csc207.g2.adapters.login;

import csc207.g2.adapters.login.LoginViewModel.ErrorField;
import csc207.g2.usecase.login.LoginOutputBoundary;
import csc207.g2.usecase.login.LoginOutputData;

import java.util.Locale;

public class LoginPresenter implements LoginOutputBoundary {

    private final LoginViewModel viewModel;
    private final Runnable onSuccessNavigation;

    public LoginPresenter(LoginViewModel viewModel, Runnable onSuccessNavigation) {
        this.viewModel = viewModel;
        this.onSuccessNavigation = onSuccessNavigation;
    }

    @Override
    public void prepareSuccessView(LoginOutputData outputData) {
        viewModel.setLoginSuccess(outputData.canvasDomain());
        if (onSuccessNavigation != null) {
            onSuccessNavigation.run();
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage, classifyErrorField(errorMessage));
    }

    private static ErrorField classifyErrorField(String message) {
        if (message == null) {
            return ErrorField.NONE;
        }
        String lower = message.toLowerCase(Locale.ROOT);
        boolean mentionsDomain = lower.contains("domain") || lower.contains("canvas url") || lower.contains("host");
        boolean mentionsKey = lower.contains("api key") || lower.contains("token");

        if (mentionsDomain && mentionsKey) {
            return ErrorField.BOTH;
        }
        if (mentionsDomain) {
            return ErrorField.DOMAIN;
        }
        if (mentionsKey) {
            return ErrorField.API_KEY;
        }
        return ErrorField.BOTH;
    }
}