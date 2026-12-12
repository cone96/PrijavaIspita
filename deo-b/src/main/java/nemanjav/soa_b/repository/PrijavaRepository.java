package nemanjav.soa_b.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import nemanjav.soa_b.dto.PrijavljeniStudentDTO;
import nemanjav.soa_b.entity.Prijava;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// JPQL upiti za poslovna pravila prijave. Isti upiti su u PrijavaDAO u Delu A,
// ali ovde rade nad entitetima i vezama (p.ispit.ispitniRok), ne nad tabelama.
public interface PrijavaRepository extends JpaRepository<Prijava, Integer> {

    // Da li student već ima AKTIVNU prijavu za ispit (posle odjave je dozvoljena nova).
    @Query("""
            select count(p) > 0 from Prijava p
            where p.student.id = :studentId
              and p.ispit.id = :ispitId
              and p.statusPrijave = nemanjav.soa_b.entity.StatusPrijave.PRIJAVLJEN
            """)
    boolean postojiAktivna(@Param("studentId") int studentId,
                           @Param("ispitId") int ispitId);

    // Broj aktivnih prijava studenta u jednom ispitnom roku (limit 6).
    // p.ispit.ispitniRok.id se prevodi u JOIN ispit + uslov nad ispitni_rok_id.
    @Query("""
            select count(p) from Prijava p
            where p.student.id = :studentId
              and p.ispit.ispitniRok.id = :rokId
              and p.statusPrijave = nemanjav.soa_b.entity.StatusPrijave.PRIJAVLJEN
            """)
    long brojAktivnihURoku(@Param("studentId") int studentId,
                           @Param("rokId") int rokId);

    // Aktivno prijavljeni na ispitu, sortirano po prezimenu (kao u Delu A).
    // DTO projekcija: "select new" pravi DTO direktno iz kolona, bez entiteta
    // u persistence context-u i bez dodatnih upita za studenta i salu.
    // LEFT JOIN jer kolona prijava.sala_id dozvoljava NULL.
    @Query("""
            select new nemanjav.soa_b.dto.PrijavljeniStudentDTO(
                p.id, s.id, s.ime, s.prezime, s.brInd, sa.id, sa.oznaka, p.datumPrijave)
            from Prijava p
              join p.student s
              left join p.sala sa
            where p.ispit.id = :ispitId
              and p.statusPrijave = nemanjav.soa_b.entity.StatusPrijave.PRIJAVLJEN
            order by s.prezime, s.ime, s.id
            """)
    List<PrijavljeniStudentDTO> aktivniNaIspitu(@Param("ispitId") int ispitId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Prijava p where p.id = :id")
    Optional<Prijava> findByIdForUpdate(@Param("id") int id);

    // Samo id-jevi studenta i ispita, bez učitavanja entiteta. Odjava prvo
    // zaključava studenta pa ispit (isti redosled kao prijava, zbog deadlock-a),
    // a tek onda učitava i zaključava samu prijavu. Da je prijava ovde učitana
    // kao entitet, kasniji SELECT ... FOR UPDATE bi vratio staru kopiju iz
    // persistence context-a umesto sveže vrednosti iz baze.
    @Query("select p.student.id as studentId, p.ispit.id as ispitId from Prijava p where p.id = :id")
    Optional<Kljucevi> findKljuceviById(@Param("id") int id);

    interface Kljucevi {
        Integer getStudentId();

        Integer getIspitId();
    }
}
