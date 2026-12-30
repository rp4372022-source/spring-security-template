package com.rutik.auth.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;

    @GetMapping
    ResponseEntity<Page<UserResponse1>> getAll(
            @PageableDefault(size = 20, direction = Sort.Direction.DESC)Pageable pageable
            ){
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @GetMapping("/admin/test")
    ResponseEntity<String> adminTest() {
        return ResponseEntity.ok("Admin access granted");
    }

}
