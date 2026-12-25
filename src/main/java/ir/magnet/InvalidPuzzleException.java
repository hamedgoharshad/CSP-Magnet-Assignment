package ir.magnet;

/** The input does not describe a well-formed puzzle. */
public class InvalidPuzzleException extends RuntimeException {
    public InvalidPuzzleException(String message) {
        super(message);
    }
}
