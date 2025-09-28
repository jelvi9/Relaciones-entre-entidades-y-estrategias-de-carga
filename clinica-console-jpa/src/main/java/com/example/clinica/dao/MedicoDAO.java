package com.example.clinica.dao;

import com.example.clinica.model.Medico;
import jakarta.persistence.EntityManager;
import java.util.List;

public class MedicoDAO {
  private final EntityManager em;
  public MedicoDAO(EntityManager em) { this.em = em; }

  public void guardar(Medico m) { em.persist(m); }
  public Medico porId(Long id) { return em.find(Medico.class, id); }
  public Medico porColegiado(String col) {
    return em.createQuery("select m from Medico m where m.colegiado = :c", Medico.class)
             .setParameter("c", col).getResultStream().findFirst().orElse(null);
  }
  public List<Medico> listar() {
    return em.createQuery("select m from Medico m order by m.nombre", Medico.class)
             .getResultList();
  }
}
