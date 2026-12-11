package nemanjav.soa_a.data;

import java.util.List;

// Jedna stranica rezultata iz servisnog sloja (bez REST detalja).
public record PageResult<T>(List<T> content, int page, int size,
                            long totalElements) {

    public int totalPages() {
        return (int) ((totalElements + size - 1) / size);
    }
}
