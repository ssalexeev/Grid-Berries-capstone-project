package org.capstone.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.capstone.domain.User;
import org.capstone.dto.request.UserAuthRequest;
import org.capstone.dto.request.UserRegistrationRequest;
import org.capstone.dto.response.user.UserTokenAuthenticationResponse;
import org.capstone.security.AuthenticationService;
import org.capstone.service.UserService;
import org.capstone.util.mapper.user.UserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthenticationController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody @Valid UserRegistrationRequest registrationRequest){
        log.info("Received request to register user");
        User user = userMapper.toEntity(registrationRequest);
        userService.registerUser(user);
        log.info("User registered successfully");

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<UserTokenAuthenticationResponse> login(@RequestBody @Valid UserAuthRequest authRequest){
        log.info("Received request to login user");
        return ResponseEntity.ok(authenticationService.authenticate(authRequest));
    }

  /*  @PostMapping("/refresh")
    public ResponseEntity<UserTokenAuthenticationResponse> refreshToken(
            @RequestBody @Valid RefreshTokenRequest refreshTokenRequest) {
        return ResponseEntity.ok(authenticationService.refreshToken(refreshTokenRequest.refreshToken()));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid RefreshTokenRequest logoutRequest) {
        User user = authenticationService.getUserFromAuthenticationContext();
        authenticationService.logout(logoutRequest.refreshToken(), user.getId());
        return ResponseEntity.noContent().build();
    }*/
}

