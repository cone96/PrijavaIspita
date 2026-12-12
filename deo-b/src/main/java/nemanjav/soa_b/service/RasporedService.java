package nemanjav.soa_b.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import nemanjav.soa_b.dto.ListaPrijavljenihDTO;
import nemanjav.soa_b.dto.PrijavljeniStudentDTO;
import nemanjav.soa_b.dto.RasporedDTO;
import nemanjav.soa_b.dto.SalaRasporedDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.PrijavaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Raspored po salama i spisak prijavljenih za nastavnika.
 * Oba izveštaja su samo za čitanje i rade sa dva upita:
 * ispit (uz sale, za raspored) i jedna DTO projekcija prijavljenih.
 */
@Service
@Transactional(readOnly = true)
public class RasporedService {

    private final IspitRepository ispitRepository;
    private final PrijavaRepository prijavaRepository;

    public RasporedService(IspitRepository ispitRepository,
                           PrijavaRepository prijavaRepository) {
        this.ispitRepository = ispitRepository;
        this.prijavaRepository = prijavaRepository;
    }

    public RasporedDTO getRaspored(int ispitId) {
        // Ispit i njegove sale (po id-ju) u jednom SELECT-u.
        Ispit ispit = ispitRepository.findWithSaleById(ispitId)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        List<PrijavljeniStudentDTO> prijavljeni = prijavaRepository.aktivniNaIspitu(ispitId);

        // Raspodela po salama u memoriji; redosled studenata (po prezimenu) ostaje.
        Map<Integer, List<PrijavljeniStudentDTO>> poSali = prijavljeni.stream()
                .filter(p -> p.salaId() != null)
                .collect(Collectors.groupingBy(PrijavljeniStudentDTO::salaId));

        List<SalaRasporedDTO> sale = ispit.getSale().stream()
                .map(sala -> {
                    List<PrijavljeniStudentDTO> studenti =
                            poSali.getOrDefault(sala.getId(), List.of());
                    return new SalaRasporedDTO(sala.getId(), sala.getOznaka(),
                            sala.getKapacitet(), studenti.size(), studenti);
                })
                .toList();

        return new RasporedDTO(ispit.getId(), ispit.getNaziv(), ispit.getTermin(),
                ispit.getNastavnik(), ispit.ukupanKapacitet(), prijavljeni.size(), sale);
    }

    public ListaPrijavljenihDTO getPrijavljeni(int ispitId) {
        // Sale ovde ne trebaju, pa običan findById.
        Ispit ispit = ispitRepository.findById(ispitId)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        List<PrijavljeniStudentDTO> studenti = prijavaRepository.aktivniNaIspitu(ispitId);

        return new ListaPrijavljenihDTO(ispit.getId(), ispit.getNaziv(), ispit.getTermin(),
                ispit.getNastavnik(), studenti.size(), studenti);
    }
}
