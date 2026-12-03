package main.java.com.platform.ecom.user.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.user.dto.UserProfileResponseDto;
import main.java.com.platform.ecom.user.dto.UserProfileUpdateRequestDto;
import main.java.com.platform.ecom.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponseDto> getMyProfile() {
        return ResponseEntity.ok(userService.getMyProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponseDto> updateMyProfile(
            @Valid @RequestBody UserProfileUpdateRequestDto request
    ) {
        return ResponseEntity.ok(userService.updateMyProfile(request));
    }
}
