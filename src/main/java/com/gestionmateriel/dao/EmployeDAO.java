package com.gestionmateriel.dao;

import com.gestionmateriel.model.Employe;
import java.util.List;

public interface EmployeDAO {
    boolean add(Employe employe);
    boolean update(Employe employe);
    boolean delete(Integer id);
    Employe findById(Integer id);
    List<Employe> findAll();
    List<Employe> search(String keyword);
}
