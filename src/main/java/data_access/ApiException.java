package data_access;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
