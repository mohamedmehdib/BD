package db;

import Model.Partie;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PartieDAO implements DAO<Partie> {

    public int create(Partie partie) throws SQLException {
        String sql = "INSERT INTO partie (idJ1, idJ2, roleJoueur, nbJetonJ1, nbJetonJ2, datePartie) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, partie.getIdJ1());
            ps.setInt(2, partie.getIdJ2());
            ps.setInt(3, partie.getRoleJoueur());
            ps.setInt(4, partie.getNbJetonJ1());
            ps.setInt(5, partie.getNbJetonJ2());
            ps.setDate(6, partie.getDatePartie());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Partie findById(int id) throws SQLException {
        String sql = "SELECT * FROM partie WHERE id = ?";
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

    public List<Partie> findByJoueurs(int idJ1, int idJ2) throws SQLException {
        List<Partie> parties = new ArrayList<>();
        String sql = "SELECT * FROM partie WHERE idJ1 = ? AND idJ2 = ? ORDER BY datePartie DESC";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idJ1);
            ps.setInt(2, idJ2);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    parties.add(mapResultSet(rs));
                }
            }
        }
        return parties;
    }

    public List<Partie> findAll() throws SQLException {
        List<Partie> parties = new ArrayList<>();
        String sql = "SELECT * FROM partie ORDER BY datePartie DESC";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                parties.add(mapResultSet(rs));
            }
        }
        return parties;
    }

    public boolean update(Partie partie) throws SQLException {
        String sql = "UPDATE partie SET idJ1 = ?, idJ2 = ?, roleJoueur = ?, nbJetonJ1 = ?, nbJetonJ2 = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, partie.getIdJ1());
            ps.setInt(2, partie.getIdJ2());
            ps.setInt(3, partie.getRoleJoueur());
            ps.setInt(4, partie.getNbJetonJ1());
            ps.setInt(5, partie.getNbJetonJ2());
            ps.setInt(6, partie.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public void updateJetons(int idPartie, int jetonsJ1, int jetonsJ2) throws SQLException {
        String sql = "UPDATE partie SET nbJetonJ1 = ?, nbJetonJ2 = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jetonsJ1);
            ps.setInt(2, jetonsJ2);
            ps.setInt(3, idPartie);
            ps.executeUpdate();
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM partie WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Partie mapResultSet(ResultSet rs) throws SQLException {
        Partie partie = new Partie();
        partie.setId(rs.getInt("id"));
        partie.setIdJ1(rs.getInt("idJ1"));
        partie.setIdJ2(rs.getInt("idJ2"));
        partie.setRoleJoueur(rs.getInt("roleJoueur"));
        partie.setNbJetonJ1(rs.getInt("nbJetonJ1"));
        partie.setNbJetonJ2(rs.getInt("nbJetonJ2"));
        partie.setDatePartie(rs.getDate("datePartie"));
        return partie;
    }
}