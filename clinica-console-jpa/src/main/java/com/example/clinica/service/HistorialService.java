package com.example.clinica.service;

import com.example.clinica.dao.HistorialDAO;
import com.example.clinica.model.HistorialMedico;
import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;

public class HistorialService {
  private final EntityManager em; private final HistorialDAO dao;
  public HistorialService(EntityManager em) { this.em = em; this.dao = new HistorialDAO(em); }

  public HistorialMedico crearOEditar(Paciente p, String alergias, String antecedentes, String obs) {
    em.getTransaction().begin();
    var h = dao.porPaciente(p);
    if (h == null) {
      h = new HistorialMedico();
      h.setPaciente(p);
      h.setAlergias(alergias); h.setAntecedentes(antecedentes); h.setObservaciones(obs);
      dao.guardar(h);
      p.setHistorial(h);
    } else {
      h.setAlergias(alergias); h.setAntecedentes(antecedentes); h.setObservaciones(obs);
    }
    em.getTransaction().commit();
    return h;
  }
}
