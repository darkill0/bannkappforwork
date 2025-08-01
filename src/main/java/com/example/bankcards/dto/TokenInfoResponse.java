package com.example.bankcards.dto;

import java.util.Set;

public class TokenInfoResponse {
    public String username;
    public Long userId;
    public Set<String> roles;

    public TokenInfoResponse(String username, Long userId, Set<String> roles) {
        this.username = username;
        this.userId = userId;
        this.roles = roles;
    }
}
