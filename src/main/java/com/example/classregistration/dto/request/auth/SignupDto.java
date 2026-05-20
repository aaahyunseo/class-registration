package com.example.classregistration.dto.request.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SignupDto {
    @NotBlank(message = "사용하실 이메일을 입력해주세요.")
    @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{1,30}$", message = "이메일 형식이 올바르지 않습니다.")
    @Size(min = 1, max = 30, message = "이메일은 최소 1자에서 최대 30자까지 입력 가능합니다.")
    @Schema(description = "회원 이메일", example = "admin@gmail.com")
    private String email;

    @NotBlank(message = "영문과 숫자,특수기호를 조합하여 8~20글자 미만으로 입력해주세요.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*()])[A-Za-z\\d!@#$%^&*()]{8,20}$", message = "비밀번호는 영문과 숫자,특수기호를 조합하여 8~20글자 미만으로 입력해주세요.")
    @Size(min = 8, max = 20, message = "비밀번호는 최소 8자에서 최대 20자까지 입력 가능합니다.")
    @Schema(description = "회원 비밀번호", example = "admin1234!")
    private String password;

    @NotBlank(message = "사용하실 이름을 입력해주세요.")
    @Size(min = 1, max = 10, message = "이름은 최소 1자에서 최대 10자까지 입력 가능합니다.")
    @Schema(description = "회원 이름", example = "홍길동")
    private String name;

    @NotBlank(message = "CREATOR 또는 STUDENT를 선택해주세요")
    @Schema(description = "회원 역할 (CREATOR 또는 STUDENT 입력)", example = "STUDENT")
    private String role;
}
