package com.example.clinica.util;

import jakarta.persistence.*;

public class JPAUtil {
  private static final EntityManagerFactory emf =
      Persistence.createEntityManagerFactory("clinicaPU");

  public static EntityManager em() { return emf.createEntityManager(); }
  public static void close() { emf.close(); }
}
