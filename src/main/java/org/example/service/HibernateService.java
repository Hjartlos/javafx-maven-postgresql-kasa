package org.example.service;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Singleton do zarządzania sesją Hibernate.
 * Konfiguruje i udostępnia obiekt sesji.
 * Zapewnia globalny punkt dostępu do sesji Hibernate.
 */
public class HibernateService {

    /** Singletonowy obiekt sesji. */
    private static final SessionFactory sessionFactory;

    static {
        try {
            // Konfiguracja Hibernate z pliku konfiguracyjnego
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");
            // Tworzenie fabryki sesji
            sessionFactory = configuration.buildSessionFactory();
        } catch (Throwable ex) {
            // Obsługa błędów inicjalizacji
            throw new ExceptionInInitializerError(ex);
        }
    }

    /**
     * Pobiera singletonowy obiekt sesji.
     * Umożliwia dostęp do sesji Hibernate.
     *
     * @return obiekt sesji.
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

}