package db;

import Model.Coup;
import Model.Joueur;
import Model.Partie;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class GameService {
    private JoueurDAO joueurDAO = new JoueurDAO();
    private PartieDAO partieDAO = new PartieDAO();
    private CoupDAO coupDAO = new CoupDAO();

    public int getOrCreateJoueurs(String nom, int defaultScore) throws SQLException {
        Joueur j = joueurDAO.findByName(nom);
        if (j != null) {
            return j.getId();
        }
        
        List<Joueur> all = joueurDAO.findAll();
        int maxId = all.isEmpty() ? 0 : all.stream().mapToInt(Joueur::getId).max().getAsInt();
        int newId = maxId + 1;
        
        Joueur nouveau = new Joueur(newId, nom, defaultScore);
        joueurDAO.create(nouveau);
        
        return newId;
    }

    public int creerPartie(int idJ1, int idJ2, int roleJoueur) throws SQLException {
        Partie partie = new Partie(idJ1, idJ2, roleJoueur, new Date(System.currentTimeMillis()));
        return partieDAO.create(partie);
    }

    public Partie getPartie(int id) throws SQLException {
        return partieDAO.findById(id);
    }

    public void sauvegarderCoup(int idPartie, int coupJ1, int coupJ2) throws SQLException {
        Coup coup = new Coup();
        coup.setIdPartie(idPartie);
        coup.setNumColonneJ1(coupJ1);
        coup.setNumColonneJ2(coupJ2);
        coupDAO.create(coup);
    }

    public List<Coup> getCoupsPartie(int idPartie) throws SQLException {
        return coupDAO.findByPartie(idPartie);
    }

    public void mettreAJourScore(int idJoueur, int changementScore) throws SQLException {
        System.out.println("mettreAJourScore: id=" + idJoueur + ", change=" + changementScore);
        Joueur j = joueurDAO.findById(idJoueur);
        System.out.println("Joueur trouve: " + (j != null ? j.getNom() : "NULL"));
        if (j != null) {
            System.out.println("Old score: " + j.getScore());
            j.setScore(j.getScore() + changementScore);
            System.out.println("New score: " + j.getScore());
            joueurDAO.update(j);
        }
    }

    public List<Joueur> getClassement() throws SQLException {
        return joueurDAO.findAll();
    }

    public Joueur getJoueur(int id) throws SQLException {
        return joueurDAO.findById(id);
    }

    public void ajouterJoueur(String nom) throws SQLException {
        List<Joueur> all = joueurDAO.findAll();
        int newId = all.isEmpty() ? 1 : all.stream().mapToInt(Joueur::getId).max().getAsInt() + 1;
        Joueur j = new Joueur(newId, nom, 400);
        joueurDAO.create(j);
    }

    public int getNombrePartiesJouees(int idJoueur) throws SQLException {
        List<Partie> parties = partieDAO.findAll();
        return (int) parties.stream()
            .filter(p -> p.getIdJ1() == idJoueur || p.getIdJ2() == idJoueur)
            .count();
    }

    public List<Partie> getHistoriqueJoueur(int idJoueur) throws SQLException {
        List<Partie> parties = partieDAO.findAll();
        return parties.stream()
            .filter(p -> p.getIdJ1() == idJoueur || p.getIdJ2() == idJoueur)
            .toList();
    }

    public void enregistrerPartie(Partie partie) throws SQLException {
        partieDAO.update(partie);
    }
}