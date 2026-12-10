package nemanjav.soa_b.exception;

import org.springframework.http.HttpStatus;

// 404: traženi resurs (student, ispit, prijava...) ne postoji.
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
