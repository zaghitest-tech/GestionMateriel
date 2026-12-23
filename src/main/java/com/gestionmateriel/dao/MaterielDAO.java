package com.gestionmateriel.dao;

import com.gestionmateriel.model.Materiel;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface MaterielDAO {
    boolean add(Materiel materiel);
    boolean update(Materiel materiel);
    boolean delete(Integer id);
    Materiel findById(Integer id);
    Materiel findByReference(String reference);
    boolean existsByReference(String reference); // R1
    List<Materiel> findAll();
    List<Materiel> search(String keyword);
    boolean updateEtat(Integer id, String etat);
    boolean updateDisponibilite(Integer id, boolean disponible);

    // Support Transaction (ne ferme pas la Connection dans le DAO)
    boolean updateDisponibilite(Connection conn, Integer id, boolean disponible) throws SQLException;
}
