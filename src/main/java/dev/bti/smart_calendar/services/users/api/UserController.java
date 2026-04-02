package dev.bti.smart_calendar.services.users.api;

import dev.bti.smart_calendar.common.dto.SuccessResponse;
import dev.bti.smart_calendar.services.users.api.dto.UserDto;
import dev.bti.smart_calendar.services.users.api.dto.UserRequestDto;
import dev.bti.smart_calendar.services.users.domain.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> getUserProfile(@PathVariable String userId) {
        return userService.getUserById(userId)
                .map(user -> ResponseEntity.ok(
                        SuccessResponse.<UserDto>builder()
                                .success(true)
                                .message("User profile retrieved successfully")
                                .payload(user)
                                .build()
                ));
    }

    @GetMapping("/username/{username}")
    public Mono<ResponseEntity<SuccessResponse<?>>> getUserByUsername(@PathVariable String username) {
        return userService.getUserByUsername(username)
                .map(user -> ResponseEntity.ok(
                        SuccessResponse.<UserDto>builder()
                                .success(true)
                                .message("User profile retrieved successfully")
                                .payload(user)
                                .build()
                ));
    }

    @PutMapping("/{userId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> updateUserProfile(
            @PathVariable String userId,
            @RequestBody UserRequestDto updateRequest) {
        return userService.updateUser(userId, updateRequest)
                .map(user -> ResponseEntity.ok(
                        SuccessResponse.<UserDto>builder()
                                .success(true)
                                .message("User profile updated successfully")
                                .payload(user)
                                .build()
                ));
    }

    @DeleteMapping("/{userId}")
    public Mono<ResponseEntity<SuccessResponse<?>>> deleteUser(@PathVariable String userId) {
        return userService.deleteUser(userId)
                .then(Mono.just(ResponseEntity.ok(
                        SuccessResponse.<Void>builder()
                                .success(true)
                                .message("User deleted successfully")
                                .build()
                )));
    }
}