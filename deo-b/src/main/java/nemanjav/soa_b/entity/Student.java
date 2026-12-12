package nemanjav.soa_b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 30)
    private String ime;

    @Column(nullable = false, length = 30)
    private String prezime;

    @Column(name = "br_ind", nullable = false, unique = true, length = 10)
    private String brInd;

    @Column(name = "stanje_racuna", nullable = false, precision = 10, scale = 2)
    private BigDecimal stanjeRacuna = BigDecimal.ZERO;

    // Optimističko zaključavanje: Hibernate dodaje "AND version = ?" u svaki UPDATE
    // i baca OptimisticLockException ako je red u međuvremenu izmenjen.
    @Version
    @Column(nullable = false)
    private Long version;

    protected Student() {
        // Potreban JPA-u.
    }

    public Student(String ime, String prezime, String brInd, BigDecimal stanjeRacuna) {
        this.ime = ime;
        this.prezime = prezime;
        this.brInd = brInd;
        this.stanjeRacuna = stanjeRacuna;
    }

    public Integer getId() {
        return id;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public String getBrInd() {
        return brInd;
    }

    public void setBrInd(String brInd) {
        this.brInd = brInd;
    }

    public BigDecimal getStanjeRacuna() {
        return stanjeRacuna;
    }

    public void setStanjeRacuna(BigDecimal stanjeRacuna) {
        this.stanjeRacuna = stanjeRacuna;
    }

    // Plaćanje naknade pri prijavi. Da li ima dovoljno sredstava proverava servis.
    public void zaduzi(BigDecimal iznos) {
        this.stanjeRacuna = this.stanjeRacuna.subtract(iznos);
    }

    // Povraćaj naknade pri odjavi.
    public void uplati(BigDecimal iznos) {
        this.stanjeRacuna = this.stanjeRacuna.add(iznos);
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", brInd=" + brInd + ", stanjeRacuna=" + stanjeRacuna
                + ", version=" + version + '}';
    }
}
