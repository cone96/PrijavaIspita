package nemanjav.soa_b.controller;

// Granice straničenja, iste kao u Delu A: strane od 0, podrazumevano 20, najviše 100.
// Spring-ov Pageable resolver bi negativan page ili prevelik size tiho ispravio,
// a ugovor traži 400, pa se page/size primaju kao obični parametri sa @Min/@Max.
final class PageParams {

    static final String DEFAULT_PAGE = "0";
    static final String DEFAULT_SIZE = "20";
    static final int MAX_SIZE = 100;

    static final String PAGE_MSG = "Parametar page ne sme biti negativan.";
    static final String SIZE_MSG = "Parametar size mora biti između 1 i " + MAX_SIZE + ".";

    private PageParams() {
    }
}
