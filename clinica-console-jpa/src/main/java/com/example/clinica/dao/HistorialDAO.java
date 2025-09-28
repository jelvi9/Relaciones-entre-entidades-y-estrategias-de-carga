package com.example.clinica.dao;

import com.example.clinica.model.HistorialMedico;
import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;

public class HistorialDAO {
  private final EntityManager em;
  public HistorialDAO(EntityManager em) { this.em = em; }

  public HistorialMedico porPaciente(Paciente p) {
    return em.find(HistorialMedico.class, p.getId());
  }
  public void guardar(HistorialMedico h) { em.persist(h); }
}
