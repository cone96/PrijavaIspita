
package nemanjav.soa_a.dto;

import java.math.BigDecimal;

public class PrijavaDTO {

    private int id;
    private int studentId;
    private int ispitId;
    private String datumPrijave;
    private BigDecimal naknada;
    private String statusPrijave;
    private String datumOdjave;
    private Integer salaId;

    public PrijavaDTO() {
    }

    public PrijavaDTO(int id, int studentId, int ispitId,
                      String datumPrijave, BigDecimal naknada,
                      String statusPrijave, String datumOdjave,
                      Integer salaId) {
        this.id = id;
        this.studentId = studentId;
        this.ispitId = ispitId;
        this.datumPrijave = datumPrijave;
        this.naknada = naknada;
        this.statusPrijave = statusPrijave;
        this.datumOdjave = datumOdjave;
        this.salaId = salaId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getIspitId() {
        return ispitId;
    }

    public void setIspitId(int ispitId) {
        this.ispitId = ispitId;
    }

    public String getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(String datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public BigDecimal getNaknada() {
        return naknada;
    }

    public void setNaknada(BigDecimal naknada) {
        this.naknada = naknada;
    }

    public String getStatusPrijave() {
        return statusPrijave;
    }

    public void setStatusPrijave(String statusPrijave) {
        this.statusPrijave = statusPrijave;
    }

    public String getDatumOdjave() {
        return datumOdjave;
    }

    public void setDatumOdjave(String datumOdjave) {
        this.datumOdjave = datumOdjave;
    }

    public Integer getSalaId() {
        return salaId;
    }

    public void setSalaId(Integer salaId) {
        this.salaId = salaId;
    }
}
