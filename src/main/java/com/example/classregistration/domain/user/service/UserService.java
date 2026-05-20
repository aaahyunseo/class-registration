package com.example.classregistration.domain.user.service;

import com.example.classregistration.authentication.PasswordHashEncryption;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.user.repository.UserRepository;
import com.example.classregistration.dto.response.user.UserResponseDto;
import com.example.classregistration.exception.ConflictException;
import com.example.classregistration.exception.NotFoundException;
import com.example.classregistration.exception.UnauthorizedException;
import com.example.classregistration.exception.code.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordHashEncryption passwordHashEncryption;

    public UserResponseDto getUserInfo(UserEntity user) {
        UserResponseDto userResponseDto = UserResponseDto.builder()
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
        return userResponseDto;
    }

    public void validateIsPasswordMatches(String requestedPassword, String userPassword) {
        if (!passwordHashEncryption.matches(requestedPassword, userPassword)) {
            throw new UnauthorizedException(ErrorCode.INVALID_TOKEN);
        }
    }

    public void validateIsDuplicatedEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(ErrorCode.DUPLICATED_EMAIL);
        }
    }

    public UserEntity findExistingUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException(ErrorCode.INVALID_TOKEN));
    }
}
