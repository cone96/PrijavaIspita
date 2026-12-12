package nemanjav.soa_b.repository;

import java.util.List;
import nemanjav.soa_b.entity.Sala;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalaRepository extends JpaRepository<Sala, Integer> {

    // Kapacitet ispita = zbir kapaciteta njegovih sala.
    @Query("""
            select coalesce(sum(s.kapacitet), 0) from Ispit i join i.sale s
            where i.id = :ispitId
            """)
    long ukupanKapacitet(@Param("ispitId") int ispitId);

    // Sale ispita u kojima ima slobodnog mesta, po id-ju. Servis uzima prvu.
    // Zauzetost se broji iz aktivnih prijava raspoređenih u tu salu.
    @Query("""
            select s from Ispit i join i.sale s
            where i.id = :ispitId
              and s.kapacitet > (
                  select count(p) from Prijava p
                  where p.ispit.id = :ispitId
                    and p.sala = s
                    and p.statusPrijave = nemanjav.soa_b.entity.StatusPrijave.PRIJAVLJEN)
            order by s.id
            """)
    List<Sala> slobodneSale(@Param("ispitId") int ispitId);
}
