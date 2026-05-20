package com.example.classregistration.domain.auth.controller;

import com.example.classregistration.authentication.JwtEncoder;
import com.example.classregistration.domain.auth.service.AuthService;
import com.example.classregistration.domain.auth.service.CookieService;
import com.example.classregistration.dto.request.auth.LoginDto;
import com.example.classregistration.dto.request.auth.SignupDto;
import com.example.classregistration.dto.response.ResponseDto;
import com.example.classregistration.dto.response.TokenResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;

    @Operation(summary = "회원가입", description = "이메일, 비밀번호, 이름, 역할(CREATOR 또는 STUDENT)을 입력 받아 회원가입을 합니다.")
    @PostMapping("/signup")
    public ResponseEntity<ResponseDto<Void>> signup(@RequestBody @Valid SignupDto signupDto, HttpServletResponse response) {
        TokenResponseDto tokenResponseDto = authService.signup(signupDto);
        cookieService.setCookie(response, JwtEncoder.encode(tokenResponseDto.getAccessToken()));
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.CREATED, "회원가입 완료"), HttpStatus.CREATED);
    }

    @Operation(summary = "로그인", description = "이메일, 비밀번호를 입력 받아 로그인을 합니다.")
    @PostMapping("/login")
    public ResponseEntity<ResponseDto<Void>> login(@RequestBody @Valid LoginDto loginDto, HttpServletResponse response) {
        TokenResponseDto tokenResponseDto = authService.login(loginDto);
        cookieService.setCookie(response, JwtEncoder.encode(tokenResponseDto.getAccessToken()));
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "로그인 완료"), HttpStatus.OK);
    }

    @Operation(summary = "로그아웃", description = "현재 로그인 되어 있는 사용자의 정보를 로그아웃 합니다.")
    @GetMapping("/logout")
    public ResponseEntity<ResponseDto<Void>> logout(final HttpServletResponse response) {
        cookieService.clearCookies(response);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "로그아웃 완료"), HttpStatus.OK);
    }
}
