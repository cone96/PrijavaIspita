package nemanjav.soa_b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Sale se unose SQL-om, nema REST endpointa za njih.
@Entity
@Table(name = "sala")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 10)
    private String oznaka;

    @Column(nullable = false)
    private Integer kapacitet;

    protected Sala() {
    }

    public Sala(String oznaka, Integer kapacitet) {
        this.oznaka = oznaka;
        this.kapacitet = kapacitet;
    }

    public Integer getId() {
        return id;
    }

    public String getOznaka() {
        return oznaka;
    }

    public Integer getKapacitet() {
        return kapacitet;
    }
}
