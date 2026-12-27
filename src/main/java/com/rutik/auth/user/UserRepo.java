package com.rutik.auth.user;

import jakarta.validation.constraints.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

interface UserRepo extends JpaRepository<User, Long> {
    boolean existsByEmail(@Email String email);

    Optional<User> findByEmail(@Email String email);
}
