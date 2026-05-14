package Model;

public class Coup {
    private int id;
    private int idPartie;
    private int numColonneJ1;
    private int numColonneJ2;

    public Coup() {}

    public Coup(int numColonneJ1) {
        this.numColonneJ1 = numColonneJ1;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdPartie() { return idPartie; }
    public void setIdPartie(int idPartie) { this.idPartie = idPartie; }

    public int getCoupJ1() { return numColonneJ1; } 
    public void setCoupJ1(int numColonneJ1) { this.numColonneJ1 = numColonneJ1; }
    public int getCoupJ2() { return numColonneJ2; } 
    public void setCoupJ2(int numColonneJ2) { this.numColonneJ2 = numColonneJ2; }

    public int getNumColonneJ1() { return numColonneJ1; }
    public void setNumColonneJ1(int numColonneJ1) { this.numColonneJ1 = numColonneJ1; }
    public int getNumColonneJ2() { return numColonneJ2; }
    public void setNumColonneJ2(int numColonneJ2) { this.numColonneJ2 = numColonneJ2; }

    @Override
    public String toString() {
        return numColonneJ1 + "," + numColonneJ2; 
    }
}