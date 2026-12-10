package nemanjav.soa_a.data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ispit {

    private int id;
    private String naziv;
    private LocalDateTime termin;
    private int ispitniRokId;
    private String nastavnik;
    private int brojPrijavljenih;
    private long version;

    // Sale dodeljene ispitu (tabela ispit_sala).
    private List<Integer> saleIds = new ArrayList<>();

    public Ispit() {
    }

    public Ispit(String naziv, LocalDateTime termin, int ispitniRokId,
                 String nastavnik, int brojPrijavljenih) {
        this.naziv = naziv;
        this.termin = termin;
        this.ispitniRokId = ispitniRokId;
        this.nastavnik = nastavnik;
        this.brojPrijavljenih = brojPrijavljenih;
    }

    public int getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public LocalDateTime getTermin() {
        return termin;
    }

    public int getIspitniRokId() {
        return ispitniRokId;
    }

    public String getNastavnik() {
        return nastavnik;
    }

    public int getBrojPrijavljenih() {
        return brojPrijavljenih;
    }

    public List<Integer> getSaleIds() {
        return saleIds;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public void setTermin(LocalDateTime termin) {
        this.termin = termin;
    }

    public void setIspitniRokId(int ispitniRokId) {
        this.ispitniRokId = ispitniRokId;
    }

    public void setNastavnik(String nastavnik) {
        this.nastavnik = nastavnik;
    }

    public void setBrojPrijavljenih(int brojPrijavljenih) {
        this.brojPrijavljenih = brojPrijavljenih;
    }

    public void setSaleIds(List<Integer> saleIds) {
        this.saleIds = (saleIds != null) ? saleIds : new ArrayList<>();
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "Ispit{" + "id=" + id + ", naziv=" + naziv + ", termin=" + termin
                + ", ispitniRokId=" + ispitniRokId + ", nastavnik=" + nastavnik
                + ", brojPrijavljenih=" + brojPrijavljenih
                + ", saleIds=" + saleIds + '}';
    }
}
