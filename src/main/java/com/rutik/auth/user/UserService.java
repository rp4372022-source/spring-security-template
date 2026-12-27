package com.rutik.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepo repo;
    private final PasswordEncoder passwordEncoder;

    public UserResponse signUp(UserSignupRequest request){
        if(repo.existsByEmail(request.email())){
            throw new UserAlreadyExistsException("User found with email : "+request.email());
        }

        User user = repo.save(toUser(request));
        return toUserResponse(user);
    }

    public UserResponse login(UserRequest request){
        User user = repo.findByEmail(request.email())
                .orElseThrow(() -> new UserNotFoundException("User not found with email : "+request.email()));
        if(!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new InvalidCredentialsException("Wrong password");
        }

        return toUserResponse(user);
    }

    private User toUser(UserSignupRequest request){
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

    private UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getName()
        );
    }

    public User getEntityById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id : "+id));
    }
}
