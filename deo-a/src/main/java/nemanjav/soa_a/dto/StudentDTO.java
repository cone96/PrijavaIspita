/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nemanjav.soa_a.dto;

import java.math.BigDecimal;

/**
 *
 * @author nemvel
 */
public class StudentDTO {

    private int id;
    private String ime;
    private String prezime;
    private String brInd;
    private BigDecimal stanjeRacuna;

    public StudentDTO() {
    }

    public StudentDTO(int id, String ime, String prezime, String brInd, BigDecimal stanjeRacuna) {
        this.id = id;
        this.ime = ime;
        this.prezime = prezime;
        this.brInd = brInd;
        this.stanjeRacuna = stanjeRacuna;
    }

    public int getId() {
        return id;
    }

    public String getIme() {
        return ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public String getBrInd() {
        return brInd;
    }

    public BigDecimal getStanjeRacuna() {
        return stanjeRacuna;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public void setBrInd(String brInd) {
        this.brInd = brInd;
    }

    public void setStanjeRacuna(BigDecimal stanjeRacuna) {
        this.stanjeRacuna = stanjeRacuna;
    }

}
