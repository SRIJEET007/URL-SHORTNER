package url_shortner.kazu.urlshortener.exception;

public class DuplicateShortCodeException extends RuntimeException {

    public DuplicateShortCodeException(String message) {
        super(message);
    }
}
