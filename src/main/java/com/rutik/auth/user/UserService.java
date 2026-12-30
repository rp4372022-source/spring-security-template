package com.rutik.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public User add(UserSignupRequest request){
        if(repo.existsByEmail(request.email())){
            throw new UserAlreadyExistsException("User already exists");
        }
        User user = toUser(request);
        return repo.save(user);
    }

    public User toUser(UserSignupRequest request){
        return User.builder()
                .name(request.name())
                .email(request.email())
                .password(
                        passwordEncoder.encode(request.password())
                )
                .role(Role.EMPLOYEE)
                .jobTitle(request.jobTitle())
                .build();
    }

    public UserResponse toUserResponse(User user, String token){
        return new UserResponse(
                user.getId(),
                user.getName(),
                token
        );
    }
    public UserResponse1 toUserResponse1(User user){
        return new UserResponse1(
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

    public Page<UserResponse1> getAll(Pageable pageable) {
        return repo.findAll(pageable).map(this::toUserResponse1);
    }

    public Page<UserProfileResponse> getAllProfiles(Pageable pageable) {
        return repo.findAll(pageable)
                .map(this::toUserProfileResponse);
    }

    private UserProfileResponse toUserProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getJobTitle()
        );
    }

    public UserProfileResponse getUserProfile(Long id) {
        return toUserProfileResponse(getEntityById(id));
    }
}
