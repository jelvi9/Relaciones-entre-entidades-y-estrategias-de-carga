package com.example.clinica.service;

import com.example.clinica.dao.CitaDAO;
import com.example.clinica.enums.EstadoCita;
import com.example.clinica.model.Cita;
import com.example.clinica.model.Medico;
import com.example.clinica.model.Paciente;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;

public class CitaService {
  private final EntityManager em; private final CitaDAO dao;
  public CitaService(EntityManager em) { this.em = em; this.dao = new CitaDAO(em); }

  public Cita agendar(Paciente p, Medico m, LocalDateTime fh, String motivo) {
    if (fh.isBefore(LocalDateTime.now())) throw new IllegalArgumentException("Fecha/hora en el pasado");
    if (dao.existeChoque(m, fh)) throw new IllegalArgumentException("Choque de agenda del médico");
    var c = new Cita(); c.setPaciente(p); c.setMedico(m); c.setFechaHora(fh); c.setMotivo(motivo);
    em.getTransaction().begin(); dao.guardar(c); em.getTransaction().commit();
    return c;
  }
  public void cambiarEstado(Long id, EstadoCita estado) {
    var c = dao.porId(id); if (c == null) throw new IllegalArgumentException("Cita no existe");
    em.getTransaction().begin(); c.setEstado(estado); em.getTransaction().commit();
  }
  public void eliminar(Long id) {
    var c = dao.porId(id); if (c == null) return;
    em.getTransaction().begin(); dao.eliminar(c); em.getTransaction().commit();
  }
}
