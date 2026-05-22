package com.example.classregistration.dto.response.user;

import com.example.classregistration.domain.user.UserEntity;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponseDto {
    private String name;
    private String email;
    private String role;

    public static UserResponseDto of(UserEntity user) {
        return UserResponseDto.builder()
                .name(user.getName())
                .email(user.getEmail())
                .role(String.valueOf(user.getRole()))
                .build();
    }
}