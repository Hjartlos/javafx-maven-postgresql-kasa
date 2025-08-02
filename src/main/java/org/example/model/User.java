package org.example.model;

import javax.persistence.*;

/**
 * Encja reprezentująca użytkownika w systemie.
 * Mapowana na tabelę 'users' w bazie danych.
 */
@Entity
@Table(name = "users")
public class User {

    /** Identyfikator użytkownika. */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_id_gen")
    @SequenceGenerator(name = "users_id_gen", sequenceName = "users_user_id_seq", allocationSize = 1)
    @Column(name = "user_id", nullable = false)
    private Integer id;

    /** Login użytkownika. */
    @Column(name = "login", nullable = false)
    private String login;

    /** Hasło użytkownika. */
    @Column(name = "password", nullable = false)
    private String password;

    /** Czy użytkownik jest administratorem. */
    @Column(name = "admin", nullable = false)
    private Boolean admin = false;

    /**
     * Zwraca identyfikator użytkownika.
     * @return Identyfikator użytkownika.
     */
    public Integer getId() {
        return id;
    }

    /**
     * Ustawia identyfikator użytkownika.
     * @param id Identyfikator użytkownika.
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * Zwraca login użytkownika.
     * @return Login użytkownika.
     */
    public String getLogin() {
        return login;
    }

    /**
     * Ustawia login użytkownika.
     * @param login Login użytkownika.
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Zwraca hasło użytkownika.
     * @return Hasło użytkownika.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Ustawia hasło użytkownika.
     * @param password Hasło użytkownika.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Zwraca czy użytkownik jest administratorem.
     * @return Czy użytkownik jest administratorem.
     */
    public Boolean getAdmin() {
        return admin;
    }

    /**
     * Ustawia czy użytkownik jest administratorem.
     * @param admin Czy użytkownik jest administratorem.
     */
    public void setAdmin(Boolean admin) {
        this.admin = admin;
    }

}