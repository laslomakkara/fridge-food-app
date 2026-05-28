package ru.rutmiit.views;

import ru.rutmiit.models.enums.UserRoles;

public class UserProfileView {

    private String email;
    private String name;
    private UserRoles role;
    private boolean blocked;

    public UserProfileView(String email, String name, UserRoles role, boolean blocked) {
        this.email = email;
        this.name = name;
        this.role = role;
        this.blocked = blocked;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public UserRoles getRole() {
        return role;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(UserRoles role) {
        this.role = role;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }
}
