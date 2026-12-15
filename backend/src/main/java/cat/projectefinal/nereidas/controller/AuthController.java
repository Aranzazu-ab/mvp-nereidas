package cat.projectefinal.nereidas.controller;

import cat.projectefinal.nereidas.dto.register.LoginRequest;
import cat.projectefinal.nereidas.dto.register.RegisterRequest;
import cat.projectefinal.nereidas.dto.response.AuthResponse;
import cat.projectefinal.nereidas.entity.AppUser;
import cat.projectefinal.nereidas.security.JwtService;
import cat.projectefinal.nereidas.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register (@RequestBody @Valid RegisterRequest registerRequest) throws Exception{
        AuthResponse authResponse = authService.register(registerRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(authResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login (@RequestBody @Valid LoginRequest loginRequest) throws Exception{
        AuthResponse authResponse = authService.login(loginRequest);

        return ResponseEntity.ok(authResponse);
    }
}
