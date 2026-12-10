package nemanjav.soa_b.exception;

import org.springframework.http.HttpStatus;

// 409: kršenje poslovnog pravila (kapacitet, sredstva, rok, limit, duplikat...).
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
