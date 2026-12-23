package com.gestionmateriel.dao.impl;

import com.gestionmateriel.dao.MaterielDAO;
import com.gestionmateriel.model.Materiel;
import com.gestionmateriel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaterielDAOImpl implements MaterielDAO {

    @Override
    public boolean add(Materiel materiel) {
        String sql = "INSERT INTO materiels (reference, designation, type, etat, disponible, responsable_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, materiel.getReference());
            ps.setString(2, materiel.getDesignation());
            ps.setString(3, materiel.getType());
            ps.setString(4, materiel.getEtat());
            ps.setBoolean(5, materiel.isDisponible());
            if (materiel.getResponsableId() != null) {
                ps.setInt(6, materiel.getResponsableId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        materiel.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur add Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean update(Materiel materiel) {
        String sql = "UPDATE materiels SET reference = ?, designation = ?, type = ?, etat = ?, disponible = ?, responsable_id = ? "
                   + "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, materiel.getReference());
            ps.setString(2, materiel.getDesignation());
            ps.setString(3, materiel.getType());
            ps.setString(4, materiel.getEtat());
            ps.setBoolean(5, materiel.isDisponible());
            if (materiel.getResponsableId() != null) {
                ps.setInt(6, materiel.getResponsableId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setInt(7, materiel.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur update Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM materiels WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur delete Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public Materiel findById(Integer id) {
        String sql = "SELECT id, reference, designation, type, etat, disponible, responsable_id "
                   + "FROM materiels WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findById Materiel : " + e.getMessage());
        }
        return null;
    }

    @Override
    public Materiel findByReference(String reference) {
        String sql = "SELECT id, reference, designation, type, etat, disponible, responsable_id "
                   + "FROM materiels WHERE reference = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findByReference Materiel : " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean existsByReference(String reference) {
        String sql = "SELECT 1 FROM materiels WHERE reference = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erreur existsByReference Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Materiel> findAll() {
        List<Materiel> list = new ArrayList<>();
        String sql = "SELECT id, reference, designation, type, etat, disponible, responsable_id "
                   + "FROM materiels ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll Materiel : " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Materiel> search(String keyword) {
        List<Materiel> list = new ArrayList<>();
        String sql = "SELECT id, reference, designation, type, etat, disponible, responsable_id "
                   + "FROM materiels WHERE reference LIKE ? OR designation LIKE ? OR type LIKE ? OR etat LIKE ?";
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
            System.err.println("Erreur search Materiel : " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean updateEtat(Integer id, String etat) {
        String sql = "UPDATE materiels SET etat = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, etat);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateEtat Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateDisponibilite(Integer id, boolean disponible) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            return updateDisponibilite(conn, id, disponible);
        } catch (SQLException e) {
            System.err.println("Erreur updateDisponibilite Materiel : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateDisponibilite(Connection conn, Integer id, boolean disponible) throws SQLException {
        String sql = "UPDATE materiels SET disponible = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, disponible);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Materiel mapResultSet(ResultSet rs) throws SQLException {
        return new Materiel(
                rs.getInt("id"),
                rs.getString("reference"),
                rs.getString("designation"),
                rs.getString("type"),
                rs.getString("etat"),
                rs.getBoolean("disponible"),
                rs.getObject("responsable_id", Integer.class)
        );
    }
}
