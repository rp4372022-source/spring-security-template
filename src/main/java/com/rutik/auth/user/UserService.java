package com.rutik.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepo repo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse add(UserSignupRequest request){
        if(repo.existsByEmail(request.email())){
            throw new UserAlreadyExistsException("User already exists");
        }
        User user = toUser(request);
        return toUserResponse(repo.save(user));
    }

    public User toUser(UserSignupRequest request){
        return User.builder()
                .name(request.name())
                .email(request.email())
                .password(
                        passwordEncoder.encode(request.password())
                )
                .role(Role.USER)
                .jobTitle(request.jobTitle())
                .build();
    }

    public UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getName()
        );
    }

    public User getEntityById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id : "+id));
    }

    public User getEntityByEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email : "+email));
    }
}
