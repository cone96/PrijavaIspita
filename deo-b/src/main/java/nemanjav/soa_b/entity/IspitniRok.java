package nemanjav.soa_b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

// Rokovi se unose SQL-om, nema REST endpointa za njih.
@Entity
@Table(name = "ispitni_rok")
public class IspitniRok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 20)
    private String naziv;

    @Column(name = "datum_pocetka", nullable = false)
    private LocalDate datumPocetka;

    @Column(name = "datum_zavrsetka", nullable = false)
    private LocalDate datumZavrsetka;

    @Column(name = "datum_pocetka_prijave", nullable = false)
    private LocalDate datumPocetkaPrijave;

    @Column(name = "datum_zavrsetka_prijave", nullable = false)
    private LocalDate datumZavrsetkaPrijave;

    protected IspitniRok() {
    }

    public IspitniRok(String naziv, LocalDate datumPocetka, LocalDate datumZavrsetka,
                      LocalDate datumPocetkaPrijave, LocalDate datumZavrsetkaPrijave) {
        this.naziv = naziv;
        this.datumPocetka = datumPocetka;
        this.datumZavrsetka = datumZavrsetka;
        this.datumPocetkaPrijave = datumPocetkaPrijave;
        this.datumZavrsetkaPrijave = datumZavrsetkaPrijave;
    }

    // Da li je dati dan unutar perioda prijavljivanja (obe granice uključivo).
    public boolean prijavaOtvorena(LocalDate dan) {
        return !dan.isBefore(datumPocetkaPrijave) && !dan.isAfter(datumZavrsetkaPrijave);
    }

    public Integer getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public LocalDate getDatumPocetka() {
        return datumPocetka;
    }

    public LocalDate getDatumZavrsetka() {
        return datumZavrsetka;
    }

    public LocalDate getDatumPocetkaPrijave() {
        return datumPocetkaPrijave;
    }

    public LocalDate getDatumZavrsetkaPrijave() {
        return datumZavrsetkaPrijave;
    }
}
