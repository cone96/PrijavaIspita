
package nemanjav.soa_a.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Prijava {

    private int id;
    private int studentId;
    private int ispitId;
    private LocalDateTime datumPrijave;
    private BigDecimal naknada;
    private String statusPrijave;
    private LocalDateTime datumOdjave;
    // Sala u koju je student raspoređen (null dok sala nije dodeljena).
    private Integer salaId;

    public Prijava() {
        
    }

    public Prijava(int studentId, int ispitId, LocalDateTime datumPrijave, BigDecimal naknada, String statusPrijave, LocalDateTime datumOdjave) {
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.datumPrijave = datumPrijave;
        this.naknada = naknada;
        this.statusPrijave = statusPrijave;
        this.datumOdjave = datumOdjave;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getIspitId() {
        return ispitId;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public BigDecimal getNaknada() {
        return naknada;
    }

    public String getStatusPrijave() {
        return statusPrijave;
    }

    public LocalDateTime getDatumOdjave() {
        return datumOdjave;
    }

    public Integer getSalaId() {
        return salaId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setIspitId(int ispitId) {
        this.ispitId = ispitId;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public void setNaknada(BigDecimal naknada) {
        this.naknada = naknada;
    }

    public void setStatusPrijave(String statusPrijave) {
        this.statusPrijave = statusPrijave;
    }

    public void setDatumOdjave(LocalDateTime datumOdjave) {
        this.datumOdjave = datumOdjave;
    }
    
    public void setSalaId(Integer salaId) {
        this.salaId = salaId;
    }

    @Override
    public String toString() {
        return "Prijava{" + "id=" + id + ", studentId=" + studentId + ", ispitId=" + ispitId + ", datumPrijave=" + datumPrijave + ", naknada=" + naknada + ", statusPrijave=" + statusPrijave + ", datumOdjave=" + datumOdjave + '}';
    }

}
