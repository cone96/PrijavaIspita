package nemanjav.soa_a.data;

import java.time.LocalDateTime;

// Red rezultata JOIN upita prijava + student + sala (aktivne prijave ispita).
public class PrijavljeniStudent {

    private int prijavaId;
    private int studentId;
    private String ime;
    private String prezime;
    private String brInd;
    private Integer salaId;
    private String salaOznaka;
    private LocalDateTime datumPrijave;

    public int getPrijavaId() { return prijavaId; }
    public int getStudentId() { return studentId; }
    public String getIme() { return ime; }
    public String getPrezime() { return prezime; }
    public String getBrInd() { return brInd; }
    public Integer getSalaId() { return salaId; }
    public String getSalaOznaka() { return salaOznaka; }
    public LocalDateTime getDatumPrijave() { return datumPrijave; }

    public void setPrijavaId(int prijavaId) { this.prijavaId = prijavaId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setIme(String ime) { this.ime = ime; }
    public void setPrezime(String prezime) { this.prezime = prezime; }
    public void setBrInd(String brInd) { this.brInd = brInd; }
    public void setSalaId(Integer salaId) { this.salaId = salaId; }
    public void setSalaOznaka(String salaOznaka) { this.salaOznaka = salaOznaka; }
    public void setDatumPrijave(LocalDateTime datumPrijave) { this.datumPrijave = datumPrijave; }
}