package use_case.meow_facts;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
