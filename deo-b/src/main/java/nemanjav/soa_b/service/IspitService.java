package nemanjav.soa_b.service;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import nemanjav.soa_b.dto.IspitDTO;
import nemanjav.soa_b.dto.IspitRequest;
import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.IspitniRok;
import nemanjav.soa_b.entity.Sala;
import nemanjav.soa_b.exception.BadRequestException;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.IspitSpecifications;
import nemanjav.soa_b.repository.IspitniRokRepository;
import nemanjav.soa_b.repository.SalaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class IspitService {

    private final IspitRepository ispitRepository;
    private final IspitniRokRepository ispitniRokRepository;
    private final SalaRepository salaRepository;

    public IspitService(IspitRepository ispitRepository,
                        IspitniRokRepository ispitniRokRepository,
                        SalaRepository salaRepository) {
        this.ispitRepository = ispitRepository;
        this.ispitniRokRepository = ispitniRokRepository;
        this.salaRepository = salaRepository;
    }

    // Tri upita bez obzira na veličinu stranice:
    //   1) SELECT ... FROM ispit WHERE ... ORDER BY id LIMIT ? OFFSET ?
    //   2) SELECT COUNT(*) FROM ispit WHERE ...
    //   3) SELECT ... FROM ispit JOIN ispit_sala JOIN sala WHERE ispit.id IN (...)
    // Bez koraka 3 svaki ispit bi pri čitanju sala okinuo svoj SELECT (N+1).
    public PageDTO<IspitDTO> getPage(Integer ispitniRokId, Pageable pageable) {
        Page<Ispit> stranica = ispitRepository.findAll(
                IspitSpecifications.uRoku(ispitniRokId), pageable);

        if (stranica.hasContent()) {
            // Vraća iste objekte iz persistence context-a, sada sa učitanim salama.
            ispitRepository.fetchSale(stranica.map(Ispit::getId).getContent());
        }

        return PageDTO.from(stranica, IspitDTO::from);
    }

    public IspitDTO getById(int id) {
        return IspitDTO.from(findWithSaleOrThrow(id));
    }

    @Transactional
    public IspitDTO insert(IspitRequest r) {
        Ispit ispit = new Ispit(r.naziv(), r.termin(), findRok(r.ispitniRokId()), r.nastavnik());
        ispit.setSale(findSale(r.saleIds()));

        // broj_prijavljenih = 0 i version = 0 postavlja entitet/Hibernate.
        ispitRepository.save(ispit);
        return IspitDTO.from(ispit);
    }

    @Transactional
    public IspitDTO update(int id, IspitRequest r) {
        Ispit ispit = findWithSaleOrThrow(id);

        ispit.setNaziv(r.naziv());
        ispit.setTermin(r.termin());
        ispit.setIspitniRok(findRok(r.ispitniRokId()));
        ispit.setNastavnik(r.nastavnik());
        // Hibernate sam računa razliku u ispit_sala (kao obrisiSale + upisiSale u Delu A).
        ispit.setSale(findSale(r.saleIds()));

        ispitRepository.flush();
        return IspitDTO.from(ispit);
    }

    @Transactional
    public void delete(int id) {
        Ispit ispit = ispitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        // Veze u ispit_sala briše Hibernate pre ispita. Ispit sa prijavama:
        // FK greška 1451 -> 409.
        ispitRepository.delete(ispit);
        ispitRepository.flush();
    }

    // ---- pomoćne metode ----

    private Ispit findWithSaleOrThrow(int id) {
        return ispitRepository.findWithSaleById(id)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));
    }

    // Nepostojeći rok ili sala su greška u zahtevu (400), kao FK greška 1452 u Delu A.
    private IspitniRok findRok(int ispitniRokId) {
        return ispitniRokRepository.findById(ispitniRokId)
                .orElseThrow(() -> new BadRequestException("Ispitni rok ne postoji."));
    }

    private Set<Sala> findSale(List<Integer> saleIds) {
        List<Sala> sale = salaRepository.findAllById(saleIds);

        if (sale.size() != saleIds.size()) {
            Set<Integer> nadjene = sale.stream().map(Sala::getId).collect(Collectors.toSet());
            List<Integer> nedostaju = saleIds.stream().filter(s -> !nadjene.contains(s)).toList();
            throw new BadRequestException("Sala ne postoji: " + nedostaju + ".");
        }

        // Redosled po id-ju, da prijava uvek bira istu "prvu slobodnu" salu.
        return sale.stream()
                .sorted(Comparator.comparing(Sala::getId))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
