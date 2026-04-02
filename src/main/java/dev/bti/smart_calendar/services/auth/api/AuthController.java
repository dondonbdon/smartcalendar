package dev.bti.smart_calendar.services.auth.api;

import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.services.auth.api.dto.AuthDto;
import dev.bti.smart_calendar.services.auth.api.dto.LoginRequestDto;
import dev.bti.smart_calendar.services.auth.domain.AuthService;
import dev.bti.smart_calendar.services.users.api.dto.UserRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/create")
    public Mono<ResponseEntity<SuccessResponse<AuthDto>>> createUser(@RequestBody UserRequestDto request) {
        return service.createUser(request)
                .map(user -> ResponseEntity.status(HttpStatus.CREATED).body(
                        SuccessResponse.<AuthDto>builder()
                                .success(true)
                                .message("User created successfully")
                                .payload(user)
                                .build()
                ));
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<SuccessResponse<?>>> login(@RequestBody LoginRequestDto request) {
        return service.loginUser(request)
                .map(auth -> ResponseEntity.ok(
                        SuccessResponse
                                .<AuthDto>builder()
                                .success(true)
                                .message("User logged in successfully")
                                .payload(auth)
                                .build()
                ));
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<SuccessResponse<?>>> refresh(
            @RequestHeader("Authorization") String refreshToken,
            @RequestHeader("X-Device-Id") String deviceId) {
        return service.refresh(refreshToken, deviceId)
                .map(auth -> ResponseEntity.ok(
                        SuccessResponse.<AuthDto>builder()
                                .success(true)
                                .message("Token refreshed successfully")
                                .payload(auth)
                                .build()
                ));
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<SuccessResponse<?>>> logout(
            @RequestHeader("Authorization") String token,
            @RequestHeader("X-Device-Id") String deviceId) {
        return service.logout(token, deviceId)
                .then(Mono.just(ResponseEntity.ok(
                        SuccessResponse.
                                <AuthDto>builder()
                                .success(true)
                                .message("Logged out successfully")
                                .build()
                )));
    }
}