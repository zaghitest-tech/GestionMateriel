package com.gestionmateriel.dao.impl;

import com.gestionmateriel.dao.EmpruntDAO;
import com.gestionmateriel.model.Emprunt;
import com.gestionmateriel.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDAOImpl implements EmpruntDAO {

    @Override
    public boolean add(Emprunt emprunt) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            return add(conn, emprunt);
        } catch (SQLException e) {
            System.err.println("Erreur add Emprunt : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean add(Connection conn, Emprunt emprunt) throws SQLException {
        String sql = "INSERT INTO emprunts (date_emprunt, date_retour_effective, employe_id, materiel_id, responsable_id) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(emprunt.getDateEmprunt()));
            if (emprunt.getDateRetourEffective() != null) {
                ps.setDate(2, Date.valueOf(emprunt.getDateRetourEffective()));
            } else {
                ps.setNull(2, Types.DATE);
            }
            ps.setInt(3, emprunt.getEmployeId());
            ps.setInt(4, emprunt.getMaterielId());
            if (emprunt.getResponsableId() != null) {
                ps.setInt(5, emprunt.getResponsableId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        emprunt.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean enregistrerRetour(Integer idEmprunt, LocalDate dateRetourEffective) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            return enregistrerRetour(conn, idEmprunt, dateRetourEffective);
        } catch (SQLException e) {
            System.err.println("Erreur enregistrerRetour Emprunt : " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean enregistrerRetour(Connection conn, Integer idEmprunt, LocalDate dateRetourEffective) throws SQLException {
        String sql = "UPDATE emprunts SET date_retour_effective = ? "
                   + "WHERE id = ? AND date_retour_effective IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dateRetourEffective));
            ps.setInt(2, idEmprunt);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Emprunt findById(Integer id) {
        String sql = "SELECT id, date_emprunt, date_retour_effective, employe_id, materiel_id, responsable_id "
                   + "FROM emprunts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findById Emprunt : " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Emprunt> findAll() {
        List<Emprunt> list = new ArrayList<>();
        String sql = "SELECT id, date_emprunt, date_retour_effective, employe_id, materiel_id, responsable_id "
                   + "FROM emprunts ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll Emprunt : " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Emprunt> findEnCours() {
        List<Emprunt> list = new ArrayList<>();
        String sql = "SELECT id, date_emprunt, date_retour_effective, employe_id, materiel_id, responsable_id "
                   + "FROM emprunts WHERE date_retour_effective IS NULL ORDER BY date_emprunt DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findEnCours Emprunt : " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<Emprunt> findByEmploye(Integer employeId) {
        List<Emprunt> list = new ArrayList<>();
        String sql = "SELECT id, date_emprunt, date_retour_effective, employe_id, materiel_id, responsable_id "
                   + "FROM emprunts WHERE employe_id = ? ORDER BY date_emprunt DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findByEmploye Emprunt : " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean hasEmpruntEnCoursByEmploye(Integer employeId) {
        return countEmpruntsEnCoursByEmploye(employeId) > 0;
    }

    @Override
    public boolean hasEmpruntEnCoursByMateriel(Integer materielId) {
        String sql = "SELECT 1 FROM emprunts WHERE materiel_id = ? AND date_retour_effective IS NULL LIMIT 1";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materielId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Erreur hasEmpruntEnCoursByMateriel Emprunt : " + e.getMessage());
        }
        return false;
    }

    @Override
    public int countEmpruntsEnCoursByEmploye(Integer employeId) {
        String sql = "SELECT COUNT(*) FROM emprunts WHERE employe_id = ? AND date_retour_effective IS NULL";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur countEmpruntsEnCoursByEmploye Emprunt : " + e.getMessage());
        }
        return 0;
    }

    private Emprunt mapResultSet(ResultSet rs) throws SQLException {
        Date dateEmprunt = rs.getDate("date_emprunt");
        Date dateRetourEffective = rs.getDate("date_retour_effective");

        return new Emprunt(
                rs.getInt("id"),
                dateEmprunt != null ? dateEmprunt.toLocalDate() : null,
                dateRetourEffective != null ? dateRetourEffective.toLocalDate() : null,
                rs.getInt("employe_id"),
                rs.getInt("materiel_id"),
                rs.getObject("responsable_id", Integer.class)
        );
    }
}
