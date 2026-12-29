package com.rutik.auth.security;

import com.rutik.auth.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public UserResponse signUp(UserSignupRequest request){
        return userService.add(request);
    }

    public UserResponse login(UserRequest request){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        CustomUserDetails customUserDetails=  (CustomUserDetails) authentication.getPrincipal();
        User user = customUserDetails.getUser();
        return userService.toUserResponse(user);
    }
}
