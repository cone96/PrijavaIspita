package nemanjav.soa_b.exception;

import org.springframework.http.HttpStatus;

// 400: zahtev je sintaksno ispravan, ali sadrži nedozvoljene vrednosti.
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
