package com.example.clinica.model;

import com.example.clinica.enums.EstadoCita;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "cita",
       indexes = {
         @Index(name = "idx_cita_medico", columnList = "medico_id"),
         @Index(name = "idx_cita_paciente", columnList = "paciente_id"),
         @Index(name = "idx_cita_fechahora", columnList = "fecha_hora")
       },
       uniqueConstraints = {
         @UniqueConstraint(name = "uk_medico_fechahora", columnNames = {"medico_id", "fecha_hora"})
       })
public class Cita {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "fecha_hora", nullable = false)
  private LocalDateTime fechaHora;

  @Enumerated(EnumType.STRING)
  private EstadoCita estado = EstadoCita.PROGRAMADA;

  @Column(length = 300)
  private String motivo;

  @ManyToOne(optional = false)
  @JoinColumn(name = "paciente_id", nullable = false,
    foreignKey = @ForeignKey(name = "fk_cita_paciente"))
  private Paciente paciente;

  @ManyToOne(optional = false)
  @JoinColumn(name = "medico_id", nullable = false,
    foreignKey = @ForeignKey(name = "fk_cita_medico"))
  private Medico medico;

  public Long getId() { return id; }
  public LocalDateTime getFechaHora() { return fechaHora; }
  public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
  public EstadoCita getEstado() { return estado; }
  public void setEstado(EstadoCita estado) { this.estado = estado; }
  public String getMotivo() { return motivo; }
  public void setMotivo(String motivo) { this.motivo = motivo; }
  public Paciente getPaciente() { return paciente; }
  public void setPaciente(Paciente paciente) { this.paciente = paciente; }
  public Medico getMedico() { return medico; }
  public void setMedico(Medico medico) { this.medico = medico; }
}
