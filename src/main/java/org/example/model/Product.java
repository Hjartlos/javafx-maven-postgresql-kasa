package org.example.model;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Encja reprezentująca produkt w systemie.
 * Mapowana na tabelę 'products' w bazie danych.
 */
@Entity
@Table(name = "products")
public class Product {

    /** Identyfikator produktu. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "products_id_gen")
    @SequenceGenerator(name = "products_id_gen", sequenceName = "products_product_id_seq", allocationSize = 1)
    @Column(name = "product_id", nullable = false)
    private Integer id;

    /** Nazwa produktu. */
    @Column(name = "name", nullable = false)
    private String name;

    /** Cena produktu. */
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** Waga produktu. */
    @Column(name = "weight", nullable = false, precision = 10, scale = 2)
    private BigDecimal weight;

    /** Informacja o dostępności na magazynie */
    @Column(name = "stock", nullable = false)
    private Boolean stock = false;

    /**
     * Zwraca identyfikator produktu.
     * @return Identyfikator produktu.
     */
    public Integer getId() {
        return id;
    }

    /**
     * Ustawia identyfikator produktu.
     * @param id Identyfikator produktu.
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Zwraca nazwę produktu.
     * @return Nazwa produktu.
     */
    public String getName() {
        return name;
    }

    /**
     * Ustawia nazwę produktu.
     * @param name Nazwa produktu.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Zwraca cenę produktu.
     * @return Cena produktu.
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Ustawia cenę produktu.
     * @param price Cena produktu.
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Zwraca wagę produktu.
     * @return Waga produktu.
     */
    public BigDecimal getWeight() {
        return weight;
    }

    /**
     * Ustawia wagę produktu.
     * @param weight Waga produktu.
     */
    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    /**
     * Zwraca informację czy produkt jest na stanie.
     * @return Czy produkt jest na stanie.
     */
    public Boolean getStock() {
        return stock;
    }

    /**
     * Ustawia informację czy produkt jest na stanie.
     * @param stock Czy produkt jest na stanie.
     */
    public void setStock(Boolean stock) {
        this.stock = stock;
    }

}