package org.example.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Encja reprezentująca transakcję w systemie.
 * Mapowana na tabelę 'transactions' w bazie danych.
 */
@Entity
@Table(name = "transactions")
public class Transaction {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "transactions_id_gen")
    @SequenceGenerator(name = "transactions_id_gen", sequenceName = "transactions_transaction_id_seq", allocationSize = 1)
    @Column(name = "transaction_id", nullable = false)
    private Integer id;

    /** Metoda płatności. */
    @Column(name = "payment_method", nullable = false, length = 50)
    private String paymentMethod;

    /** Całkowita kwota transakcji. */
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    /** Lista produktów w transakcji. */
    @Column(name = "payment", nullable = false, precision = 10, scale = 2)
    private BigDecimal payment;

    /** Reszta. */
    @Column(name = "change", precision = 10, scale = 2)
    private BigDecimal change;

    /** Data transakcji. */
    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    /**
     * Zwraca identyfikator transakcji.
     * @return Identyfikator transakcji.
     */
    public Integer getId() {
        return id;
    }

    /**
     * Ustawia identyfikator transakcji.
     * @param id Identyfikator transakcji.
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Zwraca metodę płatności.
     * @return Metoda płatności.
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Ustawia metodę płatności.
     * @param paymentMethod Metoda płatności.
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Zwraca całkowitą kwotę transakcji.
     * @return Całkowita kwota transakcji.
     */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Ustawia całkowitą kwotę transakcji.
     * @param total Całkowita kwota transakcji.
     */
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    /**
     * Zwraca kwotę zapłaconą.
     * @return Kwota zapłacona.
     */
    public BigDecimal getPayment() {
        return payment;
    }

    /**
     * Ustawia kwotę zapłaconą.
     * @param payment Kwota zapłacona.
     */
    public void setPayment(BigDecimal payment) {
        this.payment = payment;
    }

    /**
     * Zwraca resztę.
     * @return Reszta.
     */
    public BigDecimal getChange() {
        return change;
    }

    /**
     * Ustawia resztę.
     * @param change Reszta.
     */
    public void setChange(BigDecimal change) {
        this.change = change;
    }

    /**
     * Zwraca datę transakcji.
     * @return Data transakcji.
     */
    public Instant getTransactionDate() {
        return transactionDate;
    }

    /**
     * Ustawia datę transakcji.
     * @param transactionDate Data transakcji.
     */
    public void setTransactionDate(Instant transactionDate) {
        this.transactionDate = transactionDate;
    }

}