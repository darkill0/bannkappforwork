package com.example.bankcards.dto;

import com.example.bankcards.entity.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Collections;
import java.util.Set;

public class UserCreateDto {
    @Schema(description = "Имя пользователя", example = "admin")
    private String username;
    @Schema(description = "Пароль", example = "secret", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;
    @Schema(description = "Роль", example = "ADMIN or USER")
    private String role;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    @JsonIgnore
    public Set<Role> getRoles() {
        try {
            return Collections.singleton(Role.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException("Некорректная роль: " + role);
        }
    }
}
