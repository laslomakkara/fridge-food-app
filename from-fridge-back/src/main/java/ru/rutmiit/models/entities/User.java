package ru.rutmiit.models.entities;

import jakarta.persistence.*;
import ru.rutmiit.models.converters.UserRoleConverter;
import ru.rutmiit.models.enums.UserRoles;

import java.io.Serializable;

@Entity
@Table(name = "users")
public class User extends BaseEntity implements Serializable {

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    @Convert(converter = UserRoleConverter.class)
    private UserRoles role = UserRoles.USER;

    @Column(name = "is_blocked", nullable = false)
    private boolean blocked = false;

    public User() {}

    public User(String email, String passwordHash, String name) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public UserRoles getRole() { return role; }
    public void setRole(UserRoles role) { this.role = role; }
    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }
}
