package csc207.g2.usecase.login;

import csc207.g2.usecase.settings.OverdueLimit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginOutputDataTest {

    @Test
    void threeArgumentConstructorPreservesInputsAndUsesDefaultOverdueLimit() {
        LoginOutputData output = new LoginOutputData(true, "https://canvas.example", "secret-token");

        assertTrue(output.success());
        assertEquals("https://canvas.example", output.canvasDomain());
        assertEquals("secret-token", output.canvasToken());
        assertEquals(OverdueLimit.DEFAULT, output.overdueLimit());
    }
}
