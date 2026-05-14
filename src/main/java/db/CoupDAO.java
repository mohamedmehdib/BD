package db;

import Model.Coup;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CoupDAO implements DAO<Coup> {

    public int create(Coup coup) throws SQLException {
        String sql = "INSERT INTO coup (idPartie, numColonneJ1, numColonneJ2) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, coup.getIdPartie());
            ps.setInt(2, coup.getNumColonneJ1());
            ps.setInt(3, coup.getNumColonneJ2());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public Coup findById(int id) throws SQLException {
        String sql = "SELECT * FROM coup WHERE id = ?";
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

    public List<Coup> findByPartie(int idPartie) throws SQLException {
        List<Coup> coups = new ArrayList<>();
        String sql = "SELECT * FROM coup WHERE idPartie = ? ORDER BY id";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPartie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    coups.add(mapResultSet(rs));
                }
            }
        }
        return coups;
    }

    public List<Coup> findAll() throws SQLException {
        List<Coup> coups = new ArrayList<>();
        String sql = "SELECT * FROM coup";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                coups.add(mapResultSet(rs));
            }
        }
        return coups;
    }

    public boolean update(Coup coup) throws SQLException {
        String sql = "UPDATE coup SET idPartie = ?, numColonneJ1 = ?, numColonneJ2 = ? WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coup.getIdPartie());
            ps.setInt(2, coup.getNumColonneJ1());
            ps.setInt(3, coup.getNumColonneJ2());
            ps.setInt(4, coup.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM coup WHERE id = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void deleteByPartie(int idPartie) throws SQLException {
        String sql = "DELETE FROM coup WHERE idPartie = ?";
        try (Connection conn = DBConnection.getInstance();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPartie);
            ps.executeUpdate();
        }
    }

    private Coup mapResultSet(ResultSet rs) throws SQLException {
        Coup coup = new Coup();
        coup.setId(rs.getInt("id"));
        coup.setIdPartie(rs.getInt("idPartie"));
        coup.setNumColonneJ1(rs.getInt("numColonneJ1"));
        coup.setNumColonneJ2(rs.getInt("numColonneJ2"));
        return coup;
    }
}