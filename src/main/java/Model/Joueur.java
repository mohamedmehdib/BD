package Model;

import java.io.Serializable;

public class Joueur implements Serializable {
    private int id;
    private String nom;
    private int score;

    public Joueur() {}

    public Joueur(int id, String nom) {
        this(id, nom, 400);
    }

    public Joueur(int id, String nom, int score) {
        this.id = id;
        this.nom = nom;
        this.score = score;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}