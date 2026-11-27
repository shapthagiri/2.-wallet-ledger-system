package com.wallet.auth;

import com.wallet.user.UserService;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.user.dto.RegisterResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.wallet.auth.dto.LoginRequest;
import com.wallet.auth.dto.LoginResponse;

@RestController     // Declares a REST API controller
@RequestMapping("/api/v1/auth")  // Defines the common URL prefix
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService){

        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")       // Maps HTTP POST requests
    public ResponseEntity<RegisterResponse> register(      // @RequestBody - 	Converts JSON into a Java object
            @Valid @RequestBody RegisterRequest request    // valid - 	Triggers DTO validation
    ){
        RegisterResponse response = userService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }
}