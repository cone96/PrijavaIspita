
package nemanjav.soa_a.data;

import java.time.LocalDate;

public class IspitniRok {

    private int id;
    private String naziv;
    private LocalDate datumPocetka;
    private LocalDate datumZavrsetka;

    public IspitniRok() {
    }

    public IspitniRok(String naziv, LocalDate datumPocetka, LocalDate datumZavrsetka) {
        this.naziv = naziv;
        this.datumPocetka = datumPocetka;
        this.datumZavrsetka = datumZavrsetka;
    }

    public int getId() {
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

    public void setId(int id) {
        this.id = id;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public void setDatumPocetka(LocalDate datumPocetka) {
        this.datumPocetka = datumPocetka;
    }

    public void setDatumZavrsetka(LocalDate datumZavrsetka) {
        this.datumZavrsetka = datumZavrsetka;
    }

    @Override
    public String toString() {
        return "IspitniRok{" + "id=" + id + ", naziv=" + naziv + ", datumPocetka=" + datumPocetka + ", datumZavrsetka=" + datumZavrsetka + '}';
    }

}
