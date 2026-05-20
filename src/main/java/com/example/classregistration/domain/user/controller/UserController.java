package com.example.classregistration.domain.user.controller;

import com.example.classregistration.authentication.AuthenticatedUser;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.user.service.UserService;
import com.example.classregistration.dto.response.ResponseDto;
import com.example.classregistration.dto.response.user.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @Operation(summary = "사용자 정보 조회", description = "현재 로그인한 사용자의 정보를 조회합니다. (사용자가 CREATOR일 경우 강사 본인의 강의 목록 리스트가, STUDENT일 경우 수강 중인 강의 목록 리스트가 출력됩니다.")
    @GetMapping("/info")
    public ResponseEntity<ResponseDto<UserResponseDto>> getUserInfo(@Parameter(hidden = true) @AuthenticatedUser UserEntity user) {
        UserResponseDto userResponseDto = userService.getUserInfo(user);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "유저 정보 조회 완료", userResponseDto), HttpStatus.OK);
    }
}
