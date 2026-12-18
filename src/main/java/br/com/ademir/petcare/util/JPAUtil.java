
package br.com.ademir.petcare.util;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    // O nome precisa ser igual ao persistence-unit do persistence.xml
    private static EntityManagerFactory emf;

    /** Entrega um EntityManager para conversar com o banco. */
    public static EntityManager getEntityManager() {
        if (emf == null || !emf.isOpen()) {

            Map<String, String> config = new HashMap<>();
            config.put("jakarta.persistence.jdbc.password",
                    System.getenv("DB_PASSWORD"));

            emf = Persistence.createEntityManagerFactory("PetCarePU", config);
        }

        return emf.createEntityManager();
    }

    /** Fecha a conexão com o banco. */
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
