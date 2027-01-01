package com.gestionmateriel.dao.impl;

import com.gestionmateriel.dao.EmployeDAO;
import com.gestionmateriel.model.Employe;
import com.gestionmateriel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeDAOImpl implements EmployeDAO {

    @Override
    public boolean add(Employe employe) {
        String sql = "INSERT INTO employes (nom, prenom, email, service, mot_de_passe) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, employe.getNom());
            ps.setString(2, employe.getPrenom());
            ps.setString(3, employe.getEmail());
            ps.setString(4, employe.getService());
            ps.setString(5, employe.getMotDePasse() != null ? employe.getMotDePasse() : "1234");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        employe.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur add Employe : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean update(Employe employe) {
        String sql = "UPDATE employes SET nom = ?, prenom = ?, email = ?, service = ?, mot_de_passe = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, employe.getNom());
            ps.setString(2, employe.getPrenom());
            ps.setString(3, employe.getEmail());
            ps.setString(4, employe.getService());
            ps.setString(5, employe.getMotDePasse() != null ? employe.getMotDePasse() : "1234");
            ps.setInt(6, employe.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur update Employe : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM employes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur delete Employe : " + e.getMessage());
        }
        return false;
    }

    @Override
    public Employe findById(Integer id) {
        String sql = "SELECT id, nom, prenom, email, service, mot_de_passe FROM employes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findById Employe : " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Employe> findAll() {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, email, service, mot_de_passe FROM employes ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll Employe : " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Employe> search(String keyword) {
        List<Employe> list = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, email, service, mot_de_passe FROM employes "
                   + "WHERE nom LIKE ? OR prenom LIKE ? OR email LIKE ? OR service LIKE ?";
        String pattern = "%" + keyword + "%";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur search Employe : " + e.getMessage());
        }
        return list;
    }

    private Employe mapResultSet(ResultSet rs) throws SQLException {
        return new Employe(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getString("service"),
                rs.getString("mot_de_passe")
        );
    }
}
