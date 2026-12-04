
package nemanjav.soa_a.dto;


public class IspitDTO {
    private int id;
    private String naziv;
    private String termin;
    private int ispitniRokId;
    private int salaId;
    private int brojPrijavljenih;
    
    public IspitDTO() {
        
    }

    public IspitDTO(int id, String naziv, String termin, int ispitniRokId, int salaId, int brojPrijavljenih) {
        this.id = id;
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

    public String getTermin() {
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

    public void setTermin(String termin) {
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

}
