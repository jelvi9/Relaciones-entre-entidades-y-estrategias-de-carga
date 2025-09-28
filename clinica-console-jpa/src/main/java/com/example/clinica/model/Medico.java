package com.example.clinica.model;

import com.example.clinica.enums.Especialidad;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList; import java.util.List;

@Entity
@Table(name = "medico",
       uniqueConstraints = {
         @UniqueConstraint(name = "uk_medico_colegiado", columnNames = {"colegiado"}),
         @UniqueConstraint(name = "uk_medico_email", columnNames = {"email"})
       })
public class Medico {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank @Size(max = 120)
  private String nombre;

  @NotBlank @Size(max = 30)
  private String colegiado;

  @Enumerated(EnumType.STRING)
  private Especialidad especialidad;

  @Email @NotBlank @Size(max = 160)
  private String email;

  @OneToMany(mappedBy = "medico")
  private List<Cita> citas = new ArrayList<>();

  public Long getId() { return id; }
  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }
  public String getColegiado() { return colegiado; }
  public void setColegiado(String colegiado) { this.colegiado = colegiado; }
  public Especialidad getEspecialidad() { return especialidad; }
  public void setEspecialidad(Especialidad especialidad) { this.especialidad = especialidad; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public List<Cita> getCitas() { return citas; }
}
