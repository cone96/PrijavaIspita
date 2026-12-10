package nemanjav.soa_a.rest.error;

// Jedinstven oblik odgovora za sve greške.
public record ApiError(
        int status,
        String error,
        String message,
        String timestamp,
        String path) {
}
