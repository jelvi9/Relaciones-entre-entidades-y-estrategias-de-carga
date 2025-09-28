package com.example.clinica.dao;

import com.example.clinica.enums.EstadoCita;
import com.example.clinica.model.Cita;
import com.example.clinica.model.Medico;
import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;

public class CitaDAO {
  private final EntityManager em;
  public CitaDAO(EntityManager em) { this.em = em; }

  public void guardar(Cita c) { em.persist(c); }
  public Cita porId(Long id) { return em.find(Cita.class, id); }
  public void eliminar(Cita c) { em.remove(c); }

  public boolean existeChoque(Medico m, LocalDateTime fh) {
    Long cnt = em.createQuery(
      "select count(c) from Cita c where c.medico = :m and c.fechaHora = :fh", Long.class)
      .setParameter("m", m).setParameter("fh", fh).getSingleResult();
    return cnt != null && cnt > 0;
  }

  public List<Cita> porPaciente(Paciente p) {
    return em.createQuery(
      "select c from Cita c join fetch c.medico where c.paciente = :p order by c.fechaHora",
      Cita.class).setParameter("p", p).getResultList();
  }

  public List<Cita> proximasPorMedico(Medico m, LocalDateTime desde) {
    return em.createQuery(
      "select c from Cita c where c.medico = :m and c.fechaHora >= :d and c.estado = :e order by c.fechaHora",
      Cita.class).setParameter("m", m).setParameter("d", desde)
      .setParameter("e", EstadoCita.PROGRAMADA).getResultList();
  }

  public List<Cita> porRango(LocalDateTime inicio, LocalDateTime fin) {
    return em.createQuery(
      "select c from Cita c join fetch c.medico join fetch c.paciente where c.fechaHora between :i and :f order by c.fechaHora",
      Cita.class).setParameter("i", inicio).setParameter("f", fin).getResultList();
  }
}
