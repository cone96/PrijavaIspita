package nemanjav.soa_a.data;

import java.math.BigDecimal;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author nemvel
 */
public class Student {
    private int id;
    private String ime;
    private String prezime;
    private String brInd;
    private BigDecimal stanjeRacuna;
    private long version;
    
    public Student() {
        
    }

    public Student(String ime, String prezime, String brInd, BigDecimal stanjeRacuna) {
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

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    @Override
    public String toString() {
        return "Student{" + "id=" + id + ", ime=" + ime + ", prezime=" + prezime + ", brInd=" + brInd + ", stanjeRacuna=" + stanjeRacuna + '}';
    }
    
}
