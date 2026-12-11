package nemanjav.soa_a.rest;

import jakarta.ws.rs.BadRequestException;

/**
 * Parametri straničenja ?page=&size=. Numeracija strana počinje od 0
 * (kao u Spring Data Pageable, da ugovor ostane isti u Delu B).
 * Podrazumevano page=0, size=20; najveći size je 100.
 */
public final class PageParams {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public final int page;
    public final int size;

    private PageParams(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public static PageParams of(Integer page, Integer size) {
        int p = (page == null) ? 0 : page;
        int s = (size == null) ? DEFAULT_SIZE : size;

        if (p < 0) {
            throw new BadRequestException("Parametar page ne sme biti negativan.");
        }

        if (s < 1 || s > MAX_SIZE) {
            throw new BadRequestException(
                    "Parametar size mora biti između 1 i " + MAX_SIZE + ".");
        }

        return new PageParams(p, s);
    }

    public int offset() {
        return page * size;
    }
}
