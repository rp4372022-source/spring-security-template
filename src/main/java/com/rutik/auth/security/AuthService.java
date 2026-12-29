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
    private final JwtService jwtService;

    public UserResponse signUp(UserSignupRequest request){
        User user = userService.add(request);
        String token = jwtService.generateToken(user.getEmail());
        return userService.toUserResponse(user,token);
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
        String token = jwtService.generateToken(user.getEmail());

        return userService.toUserResponse(user, token);
    }
}
