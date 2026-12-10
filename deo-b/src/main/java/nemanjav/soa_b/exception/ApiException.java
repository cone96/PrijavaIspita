package nemanjav.soa_b.exception;

import org.springframework.http.HttpStatus;

// Osnova za poslovne greške iz servisnog sloja; status određuje HTTP odgovor.
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
