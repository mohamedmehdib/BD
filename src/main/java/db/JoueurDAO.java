package db;

import Model.Joueur;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JoueurDAO implements DAO<Joueur> {

public int create(Joueur joueur) throws SQLException {
        String sql = "INSERT INTO joueur (id, nom, score) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, joueur.getId());
            ps.setString(2, joueur.getNom());
            ps.setInt(3, joueur.getScore());
            ps.executeUpdate();
            DBConnection.commit();
            return joueur.getId();
        }
    }

    public Joueur findById(int id) throws SQLException {
        String sql = "SELECT * FROM joueur WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public Joueur findByName(String nom) throws SQLException {
        String sql = "SELECT * FROM joueur WHERE nom = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    public List<Joueur> findAll() throws SQLException {
        List<Joueur> joueurs = new ArrayList<>();
        String sql = "SELECT * FROM joueur ORDER BY score DESC";
        try (Connection conn = DBConnection.getInstance();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                joueurs.add(mapResultSet(rs));
            }
        }
        return joueurs;
    }

    public boolean update(Joueur joueur) throws SQLException {
        String sql = "UPDATE joueur SET score = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, joueur.getScore());
            ps.setInt(2, joueur.getId());
            int result = ps.executeUpdate();
            return result > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM joueur WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Joueur mapResultSet(ResultSet rs) throws SQLException {
        return new Joueur(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getInt("score")
        );
    }
}