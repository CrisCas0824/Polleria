package pe.brasaschicken.conexion;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/** Patron del curso (S11): fabrica unica de EntityManagerFactory. */
public class ConnectionDriver {
    private static final EntityManagerFactory emf;

    public static EntityManagerFactory getEmf() { return emf; }

    static {
        try {
            emf = Persistence.createEntityManagerFactory("BrasasChickenPU");
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static void closeEmf() {
        if (emf != null) emf.close();
    }
}
