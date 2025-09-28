package com.example.clinica;

import com.example.clinica.enums.*;
import com.example.clinica.model.*;
import com.example.clinica.service.*;
import com.example.clinica.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
  static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  public static void main(String[] args) {
    EntityManager em = JPAUtil.em();
    var pacSrv = new PacienteService(em);
    var medSrv = new MedicoService(em);
    var citaSrv = new CitaService(em);
    var histSrv = new HistorialService(em);

    Scanner sc = new Scanner(System.in);
    while (true) {
      System.out.println("\n=== CLÍNICA ===");
      System.out.println("1. Registrar paciente");
      System.out.println("2. Crear/editar historial médico");
      System.out.println("3. Registrar médico");
      System.out.println("4. Agendar cita");
      System.out.println("5. Cambiar estado de cita");
      System.out.println("6. Consultas");
      System.out.println("7. Eliminar");
      System.out.println("8. Semilla de datos (opcional)");
      System.out.println("9. Salir");
      System.out.print("Opción: ");
      int op;
      try { op = Integer.parseInt(sc.nextLine().trim()); }
      catch (Exception e) { System.out.println("Inválido"); continue; }

      try {
        switch (op) {
          case 1 -> registrarPaciente(sc, pacSrv);
          case 2 -> editarHistorial(sc, em, histSrv);
          case 3 -> registrarMedico(sc, medSrv);
          case 4 -> agendarCita(sc, em, citaSrv);
          case 5 -> cambiarEstado(sc, em, citaSrv);
          case 6 -> consultas(sc, em);
          case 7 -> eliminar(sc, em, citaSrv, pacSrv);
          case 8 -> semilla(em, pacSrv, medSrv, citaSrv);
          case 9 -> { JPAUtil.close(); return; }
          default -> System.out.println("Opción inválida");
        }
      } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
      }
    }
  }

  static void registrarPaciente(Scanner sc, PacienteService srv) {
    var p = new Paciente();
    System.out.print("Nombre: "); p.setNombre(sc.nextLine());
    System.out.print("DPI: "); p.setDpi(sc.nextLine());
    System.out.print("Fecha nacimiento (yyyy-MM-dd): "); p.setFechaNacimiento(LocalDate.parse(sc.nextLine()));
    System.out.print("Teléfono: "); p.setTelefono(sc.nextLine());
    System.out.print("Email: "); p.setEmail(sc.nextLine());
    srv.registrar(p);
    System.out.println("Paciente registrado ID=" + p.getId());
  }

  static void editarHistorial(Scanner sc, EntityManager em, HistorialService srv) {
    var pacientes = em.createQuery("select p from Paciente p order by p.nombre", Paciente.class).getResultList();
    if (pacientes.isEmpty()) { System.out.println("No hay pacientes"); return; }
    pacientes.forEach(p -> System.out.println(p.getId()+" - "+p.getNombre()));
    System.out.print("ID paciente: "); Long id = Long.valueOf(sc.nextLine());
    var p = em.find(Paciente.class, id); if (p == null) { System.out.println("No existe"); return; }
    System.out.print("Alergias: "); String a = sc.nextLine();
    System.out.print("Antecedentes: "); String an = sc.nextLine();
    System.out.print("Observaciones: "); String ob = sc.nextLine();
    var h = srv.crearOEditar(p, a, an, ob);
    System.out.println("Historial listo (id="+h.getId()+")");
  }

  static void registrarMedico(Scanner sc, MedicoService srv) {
    var m = new Medico();
    System.out.print("Nombre: "); m.setNombre(sc.nextLine());
    System.out.print("Colegiado: "); m.setColegiado(sc.nextLine());
    System.out.print("Email: "); m.setEmail(sc.nextLine());
    System.out.println("Especialidad: " + Arrays.toString(Especialidad.values()));
    System.out.print("Ingrese especialidad exacta: ");
    m.setEspecialidad(Especialidad.valueOf(sc.nextLine().trim().toUpperCase()));
    srv.registrar(m);
    System.out.println("Médico registrado ID=" + m.getId());
  }

  static void agendarCita(Scanner sc, EntityManager em, CitaService srv) {
    var pacientes = em.createQuery("select p from Paciente p", Paciente.class).getResultList();
    var medicos   = em.createQuery("select m from Medico m", Medico.class).getResultList();
    if (pacientes.isEmpty() || medicos.isEmpty()) { System.out.println("Registre pacientes y médicos primero"); return; }
    pacientes.forEach(p -> System.out.println(p.getId()+" - "+p.getNombre()));
    System.out.print("ID paciente: "); var p = em.find(Paciente.class, Long.valueOf(sc.nextLine()));
    medicos.forEach(m -> System.out.println(m.getId()+" - "+m.getNombre()+" ("+m.getEspecialidad()+")"));
    System.out.print("ID médico: "); var m = em.find(Medico.class, Long.valueOf(sc.nextLine()));
    System.out.print("Fecha/hora (yyyy-MM-dd HH:mm): "); var fh = LocalDateTime.parse(sc.nextLine(), FMT);
    System.out.print("Motivo: "); String motivo = sc.nextLine();
    var c = srv.agendar(p, m, fh, motivo);
    System.out.println("Cita creada ID="+c.getId());
  }

  static void cambiarEstado(Scanner sc, EntityManager em, CitaService srv) {
    var citas = em.createQuery("select c from Cita c order by c.fechaHora", Cita.class).getResultList();
    if (citas.isEmpty()) { System.out.println("No hay citas"); return; }
    citas.forEach(c -> System.out.println(c.getId()+" - "+c.getFechaHora()+" ("+c.getEstado()+")"));
    System.out.print("ID cita: "); Long id = Long.valueOf(sc.nextLine());
    System.out.println("Estado: "+Arrays.toString(EstadoCita.values()));
    System.out.print("Nuevo estado: "); var est = EstadoCita.valueOf(sc.nextLine().trim().toUpperCase());
    srv.cambiarEstado(id, est);
    System.out.println("Estado actualizado");
  }

  static void consultas(Scanner sc, EntityManager em) {
    System.out.println("6.1 Pacientes con sus citas");
    System.out.println("6.2 Médicos con próximas citas");
    System.out.println("6.3 Buscar citas por rango de fechas");
    System.out.println("6.4 Ver historial médico de un paciente");
    System.out.print("Opción: "); int op = Integer.parseInt(sc.nextLine());
    switch (op) {
      case 1 -> {
        var pacientes = em.createQuery("select p from Paciente p", Paciente.class).getResultList();
        for (var p : pacientes) {
          System.out.println("- "+p.getNombre()+" ("+p.getEmail()+")");
          var citas = em.createQuery("select c from Cita c where c.paciente = :p order by c.fechaHora", Cita.class)
                         .setParameter("p", p).getResultList();
          for (var c : citas) System.out.println("   • "+c.getFechaHora()+" con Dr. "+c.getMedico().getNombre()+" ["+c.getEstado()+"]");
        }
      }
      case 2 -> {
        var medicos = em.createQuery("select m from Medico m", Medico.class).getResultList();
        for (var m : medicos) {
          System.out.println("- Dr. "+m.getNombre()+" ("+m.getEspecialidad()+")");
          var citas = em.createQuery("select c from Cita c where c.medico = :m and c.fechaHora >= :h and c.estado = :e order by c.fechaHora", Cita.class)
                         .setParameter("m", m).setParameter("h", LocalDateTime.now())
                         .setParameter("e", EstadoCita.PROGRAMADA).getResultList();
          for (var c : citas) System.out.println("   • "+c.getFechaHora()+" con "+c.getPaciente().getNombre());
        }
      }
      case 3 -> {
        System.out.print("Inicio (yyyy-MM-dd HH:mm): "); var i = LocalDateTime.parse(sc.nextLine(), FMT);
        System.out.print("Fin (yyyy-MM-dd HH:mm): "); var f = LocalDateTime.parse(sc.nextLine(), FMT);
        var citas = em.createQuery("select c from Cita c where c.fechaHora between :i and :f order by c.fechaHora", Cita.class)
                      .setParameter("i", i).setParameter("f", f).getResultList();
        for (var c : citas) System.out.println("- "+c.getFechaHora()+" | "+c.getPaciente().getNombre()+" con Dr. "+c.getMedico().getNombre());
      }
      case 4 -> {
        var pacientes = em.createQuery("select p from Paciente p", Paciente.class).getResultList();
        pacientes.forEach(p -> System.out.println(p.getId()+" - "+p.getNombre()));
        System.out.print("ID paciente: "); var p = em.find(Paciente.class, Long.valueOf(sc.nextLine()));
        var h = em.find(HistorialMedico.class, p.getId());
        if (h == null) System.out.println("Sin historial");
        else System.out.println("Alergias: "+h.getAlergias()+"\nAntecedentes: "+h.getAntecedentes()+"\nObs: "+h.getObservaciones());
      }
      default -> System.out.println("Opción inválida");
    }
  }

  static void eliminar(Scanner sc, EntityManager em, CitaService citaSrv, PacienteService pacSrv) {
    System.out.println("7.1 Eliminar cita");
    System.out.println("7.2 Eliminar paciente");
    System.out.print("Opción: "); int op = Integer.parseInt(sc.nextLine());
    switch (op) {
      case 1 -> {
        var citas = em.createQuery("select c from Cita c", Cita.class).getResultList();
        citas.forEach(c -> System.out.println(c.getId()+" - "+c.getFechaHora()+" ("+c.getPaciente().getNombre()+")"));
        System.out.print("ID cita: "); Long id = Long.valueOf(sc.nextLine());
        citaSrv.eliminar(id); System.out.println("Cita eliminada");
      }
      case 2 -> {
        var pacientes = em.createQuery("select p from Paciente p", Paciente.class).getResultList();
        pacientes.forEach(p -> System.out.println(p.getId()+" - "+p.getNombre()));
        System.out.print("ID paciente: "); Long id = Long.valueOf(sc.nextLine());
        pacSrv.eliminar(id); System.out.println("Paciente eliminado");
      }
    }
  }

  static void semilla(EntityManager em, PacienteService pacSrv, MedicoService medSrv, CitaService citaSrv) {
    var p1 = new Paciente(); p1.setNombre("Ana Pérez"); p1.setDpi("1234567890101"); p1.setFechaNacimiento(LocalDate.of(1995,1,10)); p1.setTelefono("5555-1111"); p1.setEmail("ana@example.com");
    pacSrv.registrar(p1);
    var p2 = new Paciente(); p2.setNombre("Luis Gómez"); p2.setDpi("1234567890102"); p2.setFechaNacimiento(LocalDate.of(1990,5,2)); p2.setTelefono("5555-2222"); p2.setEmail("luis@example.com");
    pacSrv.registrar(p2);

    var m1 = new Medico(); m1.setNombre("Dra. Ruiz"); m1.setColegiado("COL-100"); m1.setEspecialidad(Especialidad.MEDICINA_GENERAL); m1.setEmail("ruiz@example.com"); medSrv.registrar(m1);
    var m2 = new Medico(); m2.setNombre("Dr. Soto"); m2.setColegiado("COL-200"); m2.setEspecialidad(Especialidad.CARDIOLOGIA); m2.setEmail("soto@example.com"); medSrv.registrar(m2);

    citaSrv.agendar(p1, m1, LocalDateTime.now().plusDays(1).withHour(9).withMinute(0), "Control");
    citaSrv.agendar(p2, m2, LocalDateTime.now().plusDays(2).withHour(10).withMinute(30), "Chequeo");

    System.out.println("Semilla creada");
  }
}
