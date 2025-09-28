package com.example.clinica.dao;

import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;
import java.util.List;

public class PacienteDAO {
  private final EntityManager em;
  public PacienteDAO(EntityManager em) { this.em = em; }

  public void guardar(Paciente p) { em.persist(p); }
  public Paciente porId(Long id) { return em.find(Paciente.class, id); }
  public Paciente porDpi(String dpi) {
    return em.createQuery("select p from Paciente p where p.dpi = :dpi", Paciente.class)
             .setParameter("dpi", dpi).getResultStream().findFirst().orElse(null);
  }
  public List<Paciente> listar() {
    return em.createQuery("select p from Paciente p order by p.nombre", Paciente.class)
             .getResultList();
  }
  public void eliminar(Paciente p) { em.remove(p); }
}
