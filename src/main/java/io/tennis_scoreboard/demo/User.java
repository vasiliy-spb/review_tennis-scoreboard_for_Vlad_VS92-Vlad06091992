package io.tennis_scoreboard.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "demo_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "demo_id")
    private Long id;

    @Column(name = "demo_username")
    private String username;

    @Column(name = "demo_password")
    private String password;

    @Column(name = "demo_role")
    private String role;

    protected User() {
    }

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "User{" +
               "id=" + id +
               ", username='" + username + "'" +
               ", password='[ЗАЩИЩЕНО]'" +
               ", role='" + role + "'" +
               '}';
    }
}
