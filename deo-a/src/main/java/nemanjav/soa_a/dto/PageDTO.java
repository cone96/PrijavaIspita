package nemanjav.soa_a.dto;

import java.util.List;

// Oblik odgovora za sve liste: {content, page, size, totalElements, totalPages}.
// Ista struktura mora da postoji i u Delu B (Spring Page se mapira na ovaj oblik).
public record PageDTO<T>(List<T> content, int page, int size,
                         long totalElements, int totalPages) {
}
