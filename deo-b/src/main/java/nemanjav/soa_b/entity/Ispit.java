package nemanjav.soa_b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "ispit")
public class Ispit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String naziv;

    @Column(nullable = false)
    private LocalDateTime termin;

    // LAZY: rok se učitava samo kad zatreba (npr. provera perioda prijave).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ispitni_rok_id", nullable = false)
    private IspitniRok ispitniRok;

    @Column(nullable = false, length = 60)
    private String nastavnik;

    // Denormalizovan brojač, menja se pri prijavi/odjavi (kao u Delu A).
    @Column(name = "broj_prijavljenih", nullable = false)
    private int brojPrijavljenih;

    @Version
    @Column(nullable = false)
    private Long version;

    // Veza M:N preko tabele ispit_sala. Redosled po id-ju je bitan jer prijava
    // dodeljuje prvu salu sa slobodnim mestom.
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "ispit_sala",
            joinColumns = @JoinColumn(name = "ispit_id"),
            inverseJoinColumns = @JoinColumn(name = "sala_id"))
    @OrderBy("id ASC")
    private Set<Sala> sale = new LinkedHashSet<>();

    protected Ispit() {
    }

    public Ispit(String naziv, LocalDateTime termin, IspitniRok ispitniRok, String nastavnik) {
        this.naziv = naziv;
        this.termin = termin;
        this.ispitniRok = ispitniRok;
        this.nastavnik = nastavnik;
    }

    // Kapacitet ispita = zbir kapaciteta njegovih sala.
    public int ukupanKapacitet() {
        return sale.stream().mapToInt(Sala::getKapacitet).sum();
    }

    public Integer getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public LocalDateTime getTermin() {
        return termin;
    }

    public void setTermin(LocalDateTime termin) {
        this.termin = termin;
    }

    public IspitniRok getIspitniRok() {
        return ispitniRok;
    }

    public void setIspitniRok(IspitniRok ispitniRok) {
        this.ispitniRok = ispitniRok;
    }

    public String getNastavnik() {
        return nastavnik;
    }

    public void setNastavnik(String nastavnik) {
        this.nastavnik = nastavnik;
    }

    public int getBrojPrijavljenih() {
        return brojPrijavljenih;
    }

    public void setBrojPrijavljenih(int brojPrijavljenih) {
        this.brojPrijavljenih = brojPrijavljenih;
    }

    public void povecajBrojPrijavljenih() {
        this.brojPrijavljenih++;
    }

    public void smanjiBrojPrijavljenih() {
        this.brojPrijavljenih--;
    }

    public Long getVersion() {
        return version;
    }

    public Set<Sala> getSale() {
        return sale;
    }

    // Zamenjuje ceo skup sala (koristi se pri kreiranju i izmeni ispita).
    public void setSale(Set<Sala> sale) {
        this.sale.clear();
        this.sale.addAll(sale);
    }
}
