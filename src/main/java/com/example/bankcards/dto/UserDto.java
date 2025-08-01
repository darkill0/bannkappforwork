package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;

import java.util.Collections;
import java.util.Set;

public class UserDto {
    private Long id;
    private String username;
    private String password;
    private Set<Role> roles; // ← Оставь именно Set<Role>, Jackson справится

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Set<Role> getRoles() {
        return roles == null ? Collections.emptySet() : roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
}
