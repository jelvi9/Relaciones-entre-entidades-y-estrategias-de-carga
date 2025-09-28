package com.example.clinica.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.ArrayList; import java.util.List;

@Entity
@Table(name = "paciente",
       uniqueConstraints = {
         @UniqueConstraint(name = "uk_paciente_dpi", columnNames = {"dpi"}),
         @UniqueConstraint(name = "uk_paciente_email", columnNames = {"email"})
       })
public class Paciente {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank @Size(max = 120)
  private String nombre;

  @NotBlank @Size(max = 20)
  private String dpi;

  @Past
  private LocalDate fechaNacimiento;

  @Size(max = 20)
  private String telefono;

  @Email @NotBlank @Size(max = 160)
  private String email;

  @OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
  private HistorialMedico historial;

  @OneToMany(mappedBy = "paciente")
  private List<Cita> citas = new ArrayList<>();

  public Long getId() { return id; }
  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }
  public String getDpi() { return dpi; }
  public void setDpi(String dpi) { this.dpi = dpi; }
  public LocalDate getFechaNacimiento() { return fechaNacimiento; }
  public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
  public String getTelefono() { return telefono; }
  public void setTelefono(String telefono) { this.telefono = telefono; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public HistorialMedico getHistorial() { return historial; }
  public void setHistorial(HistorialMedico historial) { this.historial = historial; }
  public List<Cita> getCitas() { return citas; }
}
