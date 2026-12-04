
package nemanjav.soa_a.data;

import java.time.LocalDateTime;


public class Ispit {
    private int id;
    private String naziv;
    private LocalDateTime termin;
    private int ispitniRokId;
    private int salaId;
    private int brojPrijavljenih;
    
    public Ispit() {
        
    }

    public Ispit(String naziv, LocalDateTime termin, int ispitniRokId, int salaId, int brojPrijavljenih) {
        this.naziv = naziv;
        this.termin = termin;
        this.ispitniRokId = ispitniRokId;
        this.salaId = salaId;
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

    public int getSalaId() {
        return salaId;
    }

    public int getBrojPrijavljenih() {
        return brojPrijavljenih;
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

    public void setSalaId(int salaId) {
        this.salaId = salaId;
    }

    public void setBrojPrijavljenih(int brojPrijavljenih) {
        this.brojPrijavljenih = brojPrijavljenih;
    }

    @Override
    public String toString() {
        return "Ispit{" + "id=" + id + ", naziv=" + naziv + ", termin=" + termin + ", ispitniRokId=" + ispitniRokId + ", salaId=" + salaId + ", brojPrijavljenih=" + brojPrijavljenih + '}';
    }
    
}
