package Model;

import java.io.Serializable;
import java.sql.Date;

public class Partie implements Serializable {
    private int id;
    private int idJ1;
    private int idJ2;
    private int roleJoueur;
    private int nbJetonJ1;
    private int nbJetonJ2;
    private Date datePartie;
    private int nbCoups;
    private String[] coups;

    public Partie() {
        
    }

    public Partie(int idJ1, int idJ2, int roleJoueur, Date datePartie) {
        this.idJ1 = idJ1;
        this.idJ2 = idJ2;
        this.roleJoueur = roleJoueur;
        this.nbJetonJ1 = 21;
        this.nbJetonJ2 = 21;
        this.datePartie = datePartie;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id; 
    }

    public int getIdJ1() {
        return idJ1;
    }

    public void setIdJ1(int idJ1) {
        this.idJ1 = idJ1;
    }

    public int getIdJ2() {
        return idJ2;
    }

    public void setIdJ2(int idJ2) { 
        this.idJ2 = idJ2; 
    }

    public int getRoleJoueur() { 
        return roleJoueur; 
    }

    public void setRoleJoueur(int roleJoueur) { 
        this.roleJoueur = roleJoueur; 
    }

    public int getNbJetonJ1() { 
        return nbJetonJ1; 
    }

    public void setNbJetonJ1(int nbJetonJ1) { 
        this.nbJetonJ1 = nbJetonJ1; 
    }

    public int getNbJetonJ2() { 
        return nbJetonJ2; 
    }

    public void setNbJetonJ2(int nbJetonJ2) { 
        this.nbJetonJ2 = nbJetonJ2; 
    }

    public Date getDatePartie() { 
        return datePartie; 
    }

    public void setDatePartie(Date datePartie) { 
        this.datePartie = datePartie; 
    }

    public int getNbCoups() {
        return nbCoups;
    }

    public void setNbCoups(int nbCoups) {
        this.nbCoups = nbCoups; 
    }

    public String[] getCoups() { 
        return coups; 
    }

    public void setCoups(String[] coups) { 
        this.coups = coups;
    }
}