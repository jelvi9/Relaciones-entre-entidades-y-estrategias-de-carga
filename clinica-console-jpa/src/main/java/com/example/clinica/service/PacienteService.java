package com.example.clinica.service;

import com.example.clinica.dao.PacienteDAO;
import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

public class PacienteService {
  private final EntityManager em; private final PacienteDAO dao; private final Validator validator;
  public PacienteService(EntityManager em) {
    this.em = em; this.dao = new PacienteDAO(em);
    this.validator = Validation.buildDefaultValidatorFactory().getValidator();
  }
  public Paciente registrar(Paciente p) {
    if (dao.porDpi(p.getDpi()) != null) throw new IllegalArgumentException("DPI duplicado");
    var violations = validator.validate(p);
    if (!violations.isEmpty()) throw new IllegalArgumentException(violations.iterator().next().getMessage());

    em.getTransaction().begin();
    dao.guardar(p);
    em.getTransaction().commit();
    return p;
  }
  public void eliminar(Long id) {
    var p = em.find(Paciente.class, id);
    if (p == null) return;
    if (!p.getCitas().isEmpty()) throw new IllegalStateException("Elimine primero las citas del paciente");
    em.getTransaction().begin();
    em.remove(p);
    em.getTransaction().commit();
  }
}
