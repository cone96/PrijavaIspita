package nemanjav.soa_b.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Centralna obrada grešaka. Svaki odgovor je ProblemDetail (RFC 9457:
 * type, title, status, detail, instance), dopunjen poljima iz Dela A
 * (error, message, timestamp, path), tako da isti klijenti rade nad oba dela.
 *
 * Nasleđuje ResponseEntityExceptionHandler, koji već pretvara greške samog
 * Spring MVC-a (nepoznata putanja, loš JSON, neuspela validacija...) u
 * ProblemDetail; ovde im se samo dodaju poruke na srpskom i polja iz Dela A.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Poslovne greške iz servisa: 400, 404, 409.
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetail> handleApi(ApiException e, HttpServletRequest req) {
        return build(e.getStatus(), e.getMessage(), req.getRequestURI());
    }

    // @Version: red je u međuvremenu izmenila druga transakcija.
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimistic(OptimisticLockingFailureException e,
                                                          HttpServletRequest req) {
        LOG.debug("Konflikt verzije: {}", e.getMessage());
        // Ista poruka kao u Delu A; reč "istovremenih" LoadTestClient koristi
        // da konflikte prebroji odvojeno od poslovnih odbijanja.
        return build(HttpStatus.CONFLICT,
                "Konflikt istovremenih izmena (verzija), pokušajte ponovo.",
                req.getRequestURI());
    }

    // Greške baze. Spring ih prevodi u DataAccessException; MySQL kod greške
    // se čita iz originalnog SQLException-a, isto mapiranje kao u Delu A.
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ProblemDetail> handleDataAccess(DataAccessException e,
                                                          HttpServletRequest req) {
        SQLException sql = findCause(e, SQLException.class);
        int kod = (sql != null) ? sql.getErrorCode() : -1;
        String path = req.getRequestURI();

        return switch (kod) {
            case 1062 -> build(HttpStatus.CONFLICT,
                    "Vrednost već postoji (povreda jedinstvenosti).", path);
            case 1451 -> build(HttpStatus.CONFLICT,
                    "Resurs se ne može obrisati jer postoje povezani zapisi.", path);
            case 1452 -> build(HttpStatus.BAD_REQUEST,
                    "Referencirani resurs ne postoji.", path);
            case 1048, 1364 -> build(HttpStatus.BAD_REQUEST,
                    "Obavezno polje nedostaje.", path);
            case 1406 -> build(HttpStatus.BAD_REQUEST,
                    "Vrednost polja je predugačka.", path);
            case 1213, 1205 -> {
                // Beleži se da se u testu konkurentnosti vidi koliko je odbijenih
                // zahteva posledica deadlock-a, a ne poslovnog pravila.
                LOG.warn("Deadlock ili lock wait timeout: {}", sql.getMessage());
                yield build(HttpStatus.CONFLICT,
                        "Konflikt istovremenih transakcija, pokušajte ponovo.", path);
            }
            default -> {
                LOG.error("Greška baze podataka", e);
                yield build(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Došlo je do greške u radu sa bazom podataka.", path);
            }
        };
    }

    // Sve ostalo: 500 bez curenja internih detalja.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleOther(Exception e, HttpServletRequest req) {
        LOG.error("Neočekivana greška", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Došlo je do neočekivane greške na serveru.", req.getRequestURI());
    }

    // Greške Spring MVC-a (404 nepoznata putanja, 405, 415, loš JSON, @Valid...).
    // Roditeljska klasa napravi ProblemDetail, a ovde mu se menja poruka i dodaju polja.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers,
                                                             HttpStatusCode statusCode,
                                                             WebRequest request) {
        ResponseEntity<Object> response =
                super.handleExceptionInternal(ex, body, headers, statusCode, request);

        if (response != null && response.getBody() instanceof ProblemDetail pd) {
            pd.setDetail(messageFor(ex));
            enrich(pd, pathOf(request));
        }
        return response;
    }

    private static String messageFor(Exception ex) {
        if (ex instanceof MethodArgumentNotValidException m) {
            // @Valid nad telom zahteva. Isti oblik kao u Delu A, npr.
            // "Neispravan zahtev: brInd je obavezno; ime je obavezno."
            return "Neispravan zahtev: " + m.getBindingResult().getAllErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .distinct()
                    .sorted()
                    .collect(Collectors.joining("; ")) + ".";
        }
        if (ex instanceof HandlerMethodValidationException h) {
            // @Min/@Max nad parametrima (page, size); poruke već imaju tačku.
            return h.getAllErrors().stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .distinct()
                    .collect(Collectors.joining(" "));
        }
        if (ex instanceof HttpMessageNotReadableException) {
            if (ex.getMessage() != null
                    && ex.getMessage().startsWith("Required request body is missing")) {
                return "Telo zahteva je obavezno.";
            }
            return (findCause(ex, DateTimeException.class) != null)
                    ? "Neispravan format datuma ili vremena (očekuje se npr. 2027-01-20T10:00:00)."
                    : "Neispravan JSON u telu zahteva.";
        }
        if (ex instanceof NoResourceFoundException || ex instanceof NoHandlerFoundException) {
            return "Traženi resurs ne postoji.";
        }
        if (ex instanceof HttpRequestMethodNotSupportedException) {
            return "HTTP metoda nije dozvoljena za ovaj resurs.";
        }
        if (ex instanceof HttpMediaTypeNotSupportedException) {
            return "Tip sadržaja nije podržan (očekuje se JSON).";
        }
        if (ex instanceof TypeMismatchException t) {
            return "Neispravna vrednost parametra '" + t.getPropertyName() + "'.";
        }
        if (ex instanceof MissingServletRequestParameterException p) {
            return "Nedostaje parametar '" + p.getParameterName() + "'.";
        }
        return "Zahtev nije moguće izvršiti.";
    }

    // ---- pomoćne metode ----

    private static ResponseEntity<ProblemDetail> build(HttpStatus status, String poruka,
                                                         String path) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, poruka);
        enrich(pd, path);
        return ResponseEntity.status(status).body(pd);
    }

    // Dodaje polja iz Dela A: {status, error, message, timestamp, path}.
    private static void enrich(ProblemDetail pd, String path) {
        HttpStatus s = HttpStatus.resolve(pd.getStatus());
        String error = (s != null) ? s.getReasonPhrase() : "Error";

        pd.setTitle(error);
        pd.setProperty("error", error);
        pd.setProperty("message", pd.getDetail());
        pd.setProperty("timestamp", LocalDateTime.now().toString());
        if (path != null) {
            pd.setInstance(URI.create(path));
            pd.setProperty("path", path);
        }
    }

    private static String pathOf(WebRequest request) {
        return (request instanceof ServletWebRequest swr)
                ? swr.getRequest().getRequestURI()
                : null;
    }

    // Prolazi kroz lanac uzroka i vraća prvi izuzetak traženog tipa.
    private static <T extends Throwable> T findCause(Throwable t, Class<T> tip) {
        while (t != null) {
            if (tip.isInstance(t)) {
                return tip.cast(t);
            }
            t = t.getCause();
        }
        return null;
    }
}
