package com.rutik.auth.security;

import com.rutik.auth.user.UserRequest;
import com.rutik.auth.user.UserResponse;
import com.rutik.auth.user.UserSignupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final AuthService service;

    @PostMapping("/signup")
    ResponseEntity<UserResponse> signUp(@Valid @RequestBody UserSignupRequest request){
        return ResponseEntity.ok(service.signUp(request));
    }

    @PostMapping("/login")
    ResponseEntity<UserResponse> login(@Valid @RequestBody UserRequest request){
        UserResponse response = service.login(request);

        return ResponseEntity.ok(response);
    }
}
