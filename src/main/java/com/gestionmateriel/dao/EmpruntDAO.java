package com.gestionmateriel.dao;

import com.gestionmateriel.model.Emprunt;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface EmpruntDAO {
    boolean add(Emprunt emprunt);
    boolean enregistrerRetour(Integer idEmprunt, LocalDate dateRetourEffective);
    Emprunt findById(Integer id);
    List<Emprunt> findAll();
    List<Emprunt> findEnCours();
    List<Emprunt> findByEmploye(Integer employeId);

    boolean hasEmpruntEnCoursByEmploye(Integer employeId);
    boolean hasEmpruntEnCoursByMateriel(Integer materielId);
    int countEmpruntsEnCoursByEmploye(Integer employeId);

    boolean add(Connection conn, Emprunt emprunt) throws SQLException;
    boolean enregistrerRetour(Connection conn, Integer idEmprunt, LocalDate dateRetourEffective) throws SQLException;
}
