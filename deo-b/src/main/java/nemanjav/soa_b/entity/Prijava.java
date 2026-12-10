package nemanjav.soa_b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "prijava")
public class Prijava {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ispit_id", nullable = false)
    private Ispit ispit;

    // Sala u koju je student raspoređen; kolona dozvoljava NULL.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @Column(name = "datum_prijave", nullable = false)
    private LocalDateTime datumPrijave;

    // Stvarno plaćena naknada; ovaj iznos se vraća pri odjavi.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal naknada;

    // Kolona je VARCHAR(20). Bez @JdbcTypeCode Hibernate 6 na MySQL-u očekuje
    // nativni ENUM tip i validacija šeme pada.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status_prijave", nullable = false, length = 20)
    private StatusPrijave statusPrijave;

    @Column(name = "datum_odjave")
    private LocalDateTime datumOdjave;

    protected Prijava() {
    }

    public Prijava(Student student, Ispit ispit, Sala sala, BigDecimal naknada,
                   LocalDateTime datumPrijave) {
        this.student = student;
        this.ispit = ispit;
        this.sala = sala;
        this.naknada = naknada;
        this.datumPrijave = datumPrijave;
        this.statusPrijave = StatusPrijave.PRIJAVLJEN;
    }

    // Prelazak u status ODJAVLJEN; sala ostaje upisana radi istorije.
    public void odjavi(LocalDateTime vreme) {
        this.statusPrijave = StatusPrijave.ODJAVLJEN;
        this.datumOdjave = vreme;
    }

    public Integer getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Ispit getIspit() {
        return ispit;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public BigDecimal getNaknada() {
        return naknada;
    }

    public StatusPrijave getStatusPrijave() {
        return statusPrijave;
    }

    public LocalDateTime getDatumOdjave() {
        return datumOdjave;
    }
}
