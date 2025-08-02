package org.example.service;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;

/**
 * Ogólna klasa serwisowa do obsługi operacji na bazie danych.
 *
 * @param <T> typ encji zarządzanej przez serwis.
 */
public class GenericService<T> {

    /** Klasa encji. */
    private final Class<T> entityType;

    /**
     * Tworzy nową instancję serwisu dla określonego typu encji.
     *
     * @param entityType klasa encji.
     */
    public GenericService(Class<T> entityType) {
        this.entityType = entityType;
    }

    /**
     * Pobiera wszystkie obiekty z bazy danych.
     *
     * @return lista obiektów.
     */
    public List<T> getAll() {
        try (Session session = HibernateService.getSessionFactory().openSession()) {
            Query<T> query = session.createQuery("FROM " + entityType.getSimpleName(), entityType);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas pobierania danych z bazy dla: " + entityType.getSimpleName() + " " + e);
        }
    }

    /**
     * Zapisuje obiekt w bazie danych.
     * Jeśli obiekt już istnieje, to zostanie zaktualizowany, w przeciwnym razie zostanie utworzony nowy obiekt.
     * @param entity obiekt do zapisania.
     */
    public void save(T entity) {
        Transaction transaction = null;
        try (Session session = HibernateService.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.saveOrUpdate(entity);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    /**
     * Pobiera obiekt po nazwie pola i wartości.
     * Metoda w tym jednym przypadku jest zaimplementowana wyłącznie dla kontrolera TransactionItemView.
     *
     * @param fieldName nazwa pola.
     * @param value wartość pola.
     *
     * @return lista obiektów.
     */
    public List<T> getByField(String fieldName, Object value) throws RuntimeException {
        try (Session session = HibernateService.getSessionFactory().openSession()) {
            String hql = String.format("FROM %s t JOIN FETCH t.product WHERE %s = :value",
                    entityType.getSimpleName(), fieldName);
            System.out.println("HQL: " + hql);
            System.out.println("Parameter value: " + value);
            return session.createQuery(hql, entityType)
                    .setParameter("value", value)
                    .list();
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas pobierania obiektów dla pola " + fieldName + " i wartości: " + value, e);
        }
    }

    /**
     * Usuwa obiekt z bazy danych.
     *
     * @param entity obiekt do usunięcia.
     */
    public void delete(T entity) throws RuntimeException {
        Transaction transaction = null;
        try (Session session = HibernateService.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.delete(entity);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Błąd podczas usuwania danych dla: " + entityType.getSimpleName() + " " + e);
        }
    }
}
