package org.example.model;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Encja reprezentująca listę produktów w systemie.
 * Mapowana na tabelę 'transaction_items' w bazie danych.
 */
@Entity
@Table(name = "transaction_items")
public class TransactionItem {

    /** Klucz główny reprezentujący kombinację identyfikatorów produktu i transakcji. */
    @EmbeddedId
    private TransactionItemId id;

    /** Produkt powiązany z pozycją w transakcji. */
    @MapsId("productId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Transakcja powiązana z pozycją w transakcji. */
    @MapsId("transactionId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    /** Ilość produktów w transakcji. */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /** Cena jednostkowa produktu. */
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    /** Całkowita kwota za produkt. */
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    /**
     * Zwraca klucz główny reprezentujący kombinację identyfikatorów produktu i transakcji.
     * @return Klucz główny reprezentujący kombinację identyfikatorów produktu i transakcji.
     */
    public TransactionItemId getId() {
        return id;
    }

    /**
     * Ustawia klucz główny reprezentujący kombinację identyfikatorów produktu i transakcji.
     * @param id Klucz główny reprezentujący kombinację identyfikatorów produktu i transakcji.
     */
    public void setId(TransactionItemId id) {
        this.id = id;
    }

    /**
     * Pobiera produkt powiązany z tą pozycją transakcji.
     * @return obiekt klasy Product.
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Ustawia produkt powiązany z tą pozycją transakcji.
     * @param product obiekt klasy Product.
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Pobiera transakcję powiązaną z tą pozycją transakcji.
     * @return obiekt klasy Transaction.
     */
    public Transaction getTransaction() {
        return transaction;
    }

    /**
     * Ustawia transakcję powiązaną z tą pozycją transakcji.
     * @param transaction obiekt klasy Transaction.
     */
    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    /**
     * Zwraca ilość produktów w transakcji.
     * @return Ilość produktów w transakcji.
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Ustawia ilość produktów w transakcji.
     * @param quantity Ilość produktów w transakcji.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Zwraca cenę jednostkową produktu.
     * @return Cena jednostkowa produktu.
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Ustawia cenę jednostkową produktu.
     * @param amount Cena jednostkowa produktu.
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Zwraca całkowitą kwotę za produkt.
     * @return Całkowita kwota za produkt.
     */
    public BigDecimal getTotal() {
        return total;
    }

    /**
     * Ustawia całkowitą kwotę za produkt.
     * @param total Całkowita kwota za produkt.
     */
    public void setTotal(BigDecimal total) {
        this.total = total;
    }

}