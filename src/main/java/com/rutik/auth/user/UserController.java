package com.rutik.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<UserProfileResponse> getProfile(@PathVariable  Long id){
        return ResponseEntity.ok(service.getUserProfile(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Page<UserProfileResponse>> getAllProfiles(
            @PageableDefault(size = 20, direction = Sort.Direction.DESC)Pageable pageable
    ){
        return ResponseEntity.ok(service.getAllProfiles(pageable));
    }


}
