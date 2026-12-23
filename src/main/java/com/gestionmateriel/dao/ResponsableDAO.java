package com.gestionmateriel.dao;

import com.gestionmateriel.model.Responsable;
import java.util.List;

public interface ResponsableDAO {
    boolean save(Responsable responsable);
    Responsable findById(Integer id);
    List<Responsable> findAll();
}