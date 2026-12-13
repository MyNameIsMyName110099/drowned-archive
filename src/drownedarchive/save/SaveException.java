package drownedarchive.save;

/* Saving or loading failed. The message is written for the player to read. */
public class SaveException extends Exception {
    private static final long serialVersionUID = 1L;

    public SaveException(String message) {
        super(message);
    }

    public SaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
