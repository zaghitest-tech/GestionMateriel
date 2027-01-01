package com.gestionmateriel.dao.impl;

import com.gestionmateriel.dao.ResponsableDAO;
import com.gestionmateriel.model.Responsable;
import com.gestionmateriel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResponsableDAOImpl implements ResponsableDAO {

    @Override
    public boolean save(Responsable responsable) {
        String sql = "INSERT INTO responsables (nom, prenom, email, mot_de_passe) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, responsable.getNom());
            pstmt.setString(2, responsable.getPrenom());
            pstmt.setString(3, responsable.getEmail());
            pstmt.setString(4, responsable.getMotDePasse() != null ? responsable.getMotDePasse() : "1234");

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        responsable.setId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur save Responsable : " + e.getMessage());
        }
        return false;
    }

    @Override
    public Responsable findById(Integer id) {
        String sql = "SELECT id, nom, prenom, email, mot_de_passe FROM responsables WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Responsable(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("email"),
                            rs.getString("mot_de_passe")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur findById Responsable : " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Responsable> findAll() {
        List<Responsable> responsables = new ArrayList<>();
        String sql = "SELECT id, nom, prenom, email, mot_de_passe FROM responsables";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                responsables.add(new Responsable(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("mot_de_passe")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Erreur findAll Responsable : " + e.getMessage());
        }
        return responsables;
    }
}