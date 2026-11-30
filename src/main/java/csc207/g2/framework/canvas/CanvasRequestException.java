package csc207.g2.framework.canvas;

/** A Canvas request that could not be completed. The message is safe to show to the user. */
public class CanvasRequestException extends RuntimeException {

    public CanvasRequestException(String message) {
        super(message);
    }

    public CanvasRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
