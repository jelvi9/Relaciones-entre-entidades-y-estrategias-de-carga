package com.example.clinica.service;

import com.example.clinica.dao.MedicoDAO;
import com.example.clinica.model.Medico;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validation;

public class MedicoService {
  private final EntityManager em; private final MedicoDAO dao;
  public MedicoService(EntityManager em) { this.em = em; this.dao = new MedicoDAO(em); }
  public Medico registrar(Medico m) {
    if (dao.porColegiado(m.getColegiado()) != null) throw new IllegalArgumentException("Colegiado duplicado");
    var v = Validation.buildDefaultValidatorFactory().getValidator().validate(m);
    if (!v.isEmpty()) throw new IllegalArgumentException(v.iterator().next().getMessage());
    em.getTransaction().begin(); dao.guardar(m); em.getTransaction().commit();
    return m;
  }
}
