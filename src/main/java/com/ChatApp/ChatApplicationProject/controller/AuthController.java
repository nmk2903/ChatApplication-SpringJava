package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.request.AuthRequest;
import com.ChatApp.ChatApplicationProject.dto.request.TokenRequest;
import com.ChatApp.ChatApplicationProject.dto.response.AuthResponse;
import com.ChatApp.ChatApplicationProject.dto.response.TokenResponse;
import com.ChatApp.ChatApplicationProject.service.AuthService;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {

    AuthService authService;

    @PostMapping("/login")
    ApiResponse<AuthResponse> login(@RequestBody AuthRequest request){
        var flag = authService.authenticate(request);

        return ApiResponse.<AuthResponse>builder()
                .result(flag)
                .build();
    }

    @PostMapping("/token")
    ApiResponse<TokenResponse> checkToken(@RequestBody TokenRequest request) throws ParseException, JOSEException {
        var flag = authService.checkToken(request);
        return ApiResponse.<TokenResponse>builder()
                .result(flag)
                .build();
    }
}
