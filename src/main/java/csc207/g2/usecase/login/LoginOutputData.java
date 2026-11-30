package csc207.g2.usecase.login;

import csc207.g2.usecase.settings.OverdueLimit;

public record LoginOutputData(boolean success, String canvasDomain, String canvasToken, OverdueLimit overdueLimit) {

    public LoginOutputData(boolean success, String canvasDomain, String canvasToken) {
        this(success, canvasDomain, canvasToken, OverdueLimit.DEFAULT);
    }
}
