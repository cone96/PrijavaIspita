
package nemanjav.soa_a.data;


public class Sala {
    private int id;
    private String oznaka;
    private int kapacitet;
    
    public Sala() {
        
    }

    public Sala(String oznaka, int kapacitet) {
        this.oznaka = oznaka;
        this.kapacitet = kapacitet;
    }

    public int getId() {
        return id;
    }

    public String getOznaka() {
        return oznaka;
    }

    public int getKapacitet() {
        return kapacitet;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setOznaka(String oznaka) {
        this.oznaka = oznaka;
    }

    public void setKapacitet(int kapacitet) {
        this.kapacitet = kapacitet;
    }

    @Override
    public String toString() {
        return "Sala{" + "id=" + id + ", oznaka=" + oznaka + ", kapacitet=" + kapacitet + '}';
    }
    
}
