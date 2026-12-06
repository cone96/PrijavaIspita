package nemanjav.soa_a.dto;

import java.util.ArrayList;
import java.util.List;

public class IspitDTO {
    private int id;
    private String naziv;
    private String termin;
    private int ispitniRokId;
    private String nastavnik;
    private int brojPrijavljenih;
    private List<Integer> saleIds = new ArrayList<>();

    public IspitDTO() {
    }

    public IspitDTO(int id, String naziv, String termin, int ispitniRokId,
                    String nastavnik, int brojPrijavljenih,
                    List<Integer> saleIds) {
        this.id = id;
        this.naziv = naziv;
        this.termin = termin;
        this.ispitniRokId = ispitniRokId;
        this.nastavnik = nastavnik;
        this.brojPrijavljenih = brojPrijavljenih;
        this.saleIds = saleIds;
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

    public void setTermin(String termin) {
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
        this.saleIds = saleIds;
    }
}
