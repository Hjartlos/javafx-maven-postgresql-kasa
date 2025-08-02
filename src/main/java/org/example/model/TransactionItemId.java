package org.example.model;

import org.hibernate.Hibernate;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.util.Objects;

/**
 * Klasa reprezentująca złożony klucz główny tabeli transaction_item.
 */
@Embeddable
public class TransactionItemId implements java.io.Serializable {
    private static final long serialVersionUID = -3230628630633140054L;

    /** Identyfikator produktu. */
    @Column(name = "product_id", nullable = false)
    private Integer productId;

    /** Identyfikator transakcji. */
    @Column(name = "transaction_id", nullable = false)
    private Integer transactionId;

    /**
     * Zwraca identyfikator produktu.
     * @return Identyfikator produktu.
     */
    public Integer getProductId() {
        return productId;
    }

    /**
     * Ustawia identyfikator produktu.
     * @param productId Identyfikator produktu.
     */
    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    /**
     * Zwraca identyfikator transakcji.
     * @return Identyfikator transakcji.
     */
    public Integer getTransactionId() {
        return transactionId;
    }

    /**
     * Ustawia identyfikator transakcji.
     * @param transactionId Identyfikator transakcji.
     */
    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Sprawdza, czy obiekt jest równy bieżącemu obiektowi.
     * @param o Obiekt do porównania.
     * @return true, jeśli obiekty są równe, w przeciwnym razie false.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        TransactionItemId entity = (TransactionItemId) o;
        return Objects.equals(this.productId, entity.productId) &&
                Objects.equals(this.transactionId, entity.transactionId);
    }

    /**
     * Zwraca hash code obiektu.
     * @return Hash code obiektu.
     */
    @Override
    public int hashCode() {
        return Objects.hash(productId, transactionId);
    }

}