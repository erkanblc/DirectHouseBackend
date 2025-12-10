package com.housesbackend.housesbackend.model;


import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // kullanıcı adı (benzersiz)
    @Column(nullable = false, unique = true)
    private String username;

    // şifre (örnek için plain, normalde hash)
    @Column(nullable = false)
    private String password;

    /**
     * role:
     * 1 = ADMIN
     * 2 = USER
     */
    @Column(nullable = false)
    private Integer role;

    // email (unique)
    @Column(nullable = false, unique = true)
    private String email;

    // GETTER / SETTER

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
