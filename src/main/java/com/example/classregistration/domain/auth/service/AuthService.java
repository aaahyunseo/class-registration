package com.example.classregistration.domain.auth.service;

import com.example.classregistration.authentication.AccessTokenProvider;
import com.example.classregistration.authentication.PasswordHashEncryption;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.user.repository.UserRepository;
import com.example.classregistration.domain.user.service.UserService;
import com.example.classregistration.domain.user.type.UserRole;
import com.example.classregistration.dto.request.auth.LoginDto;
import com.example.classregistration.dto.request.auth.SignupDto;
import com.example.classregistration.dto.response.TokenResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordHashEncryption passwordHashEncryption;
    private final UserRepository userRepository;
    private final AccessTokenProvider accessTokenProvider;
    private final UserService userService;

    public TokenResponseDto signup(SignupDto signupDto) {
        userService.validateIsDuplicatedEmail(signupDto.getEmail());

        String plainPassword = signupDto.getPassword();
        String hashedPassword = passwordHashEncryption.encrypt(plainPassword);

        UserEntity newUser = UserEntity.builder()
                .email(signupDto.getEmail())
                .password(hashedPassword)
                .name(signupDto.getName())
                .role(UserRole.valueOf(signupDto.getRole().toUpperCase()))
                .build();
        userRepository.save(newUser);

        return createToken(newUser);
    }

    public TokenResponseDto login(LoginDto loginDto) {
        UserEntity user = userService.findExistingUserByEmail(loginDto.getEmail());

        userService.validateIsPasswordMatches(loginDto.getPassword(), user.getPassword());

        return createToken(user);
    }

    private TokenResponseDto createToken(UserEntity user) {
        String payload = String.valueOf(user.getId());
        String accessToken = accessTokenProvider.createToken(payload);

        return new TokenResponseDto(accessToken);
    }
}
