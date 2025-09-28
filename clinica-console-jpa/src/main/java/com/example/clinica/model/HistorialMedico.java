package com.example.clinica.model;

import jakarta.persistence.*;

@Entity
@Table(name = "historial_medico",
       uniqueConstraints = {
         @UniqueConstraint(name = "uk_historial_paciente_pk", columnNames = {"id"})
       })
public class HistorialMedico {
  @Id
  private Long id;

  @OneToOne
  @MapsId
  @JoinColumn(name = "id", foreignKey = @ForeignKey(name = "fk_historial_paciente"))
  private Paciente paciente;

  @Column(length = 500)
  private String alergias;

  @Column(length = 1000)
  private String antecedentes;

  @Column(length = 1000)
  private String observaciones;

  public Long getId() { return id; }
  public Paciente getPaciente() { return paciente; }
  public void setPaciente(Paciente paciente) { this.paciente = paciente; }
  public String getAlergias() { return alergias; }
  public void setAlergias(String alergias) { this.alergias = alergias; }
  public String getAntecedentes() { return antecedentes; }
  public void setAntecedentes(String antecedentes) { this.antecedentes = antecedentes; }
  public String getObservaciones() { return observaciones; }
  public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
