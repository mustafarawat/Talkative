package com.mustafa.chatapp.DTO.ResponseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private long expiresInSeconds;
    private String refreshToken;
    private long refreshExpiresInSeconds;
    private Long userId;
    private String phoneNumber;
    private String name;

    public AuthResponse(String token, long expiresInSeconds, String refreshToken,
                        long refreshExpiresInSeconds, Long userId, String phoneNumber, String name) {
        this.token = token;
        this.expiresInSeconds = expiresInSeconds;
        this.refreshToken = refreshToken;
        this.refreshExpiresInSeconds = refreshExpiresInSeconds;
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.name = name;
    }
}