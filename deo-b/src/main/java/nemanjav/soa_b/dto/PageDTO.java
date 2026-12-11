package nemanjav.soa_b.dto;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

// Oblik odgovora za sve liste, isti kao PageDTO u Delu A:
// {content, page, size, totalElements, totalPages}. Spring-ov Page se ne
// vraća direktno jer njegov JSON nije stabilan ugovor.
public record PageDTO<T>(List<T> content, int page, int size,
                         long totalElements, int totalPages) {

    public static <E, T> PageDTO<T> from(Page<E> stranica, Function<E, T> mapper) {
        return new PageDTO<>(
                stranica.getContent().stream().map(mapper).toList(),
                stranica.getNumber(),
                stranica.getSize(),
                stranica.getTotalElements(),
                stranica.getTotalPages());
    }
}
