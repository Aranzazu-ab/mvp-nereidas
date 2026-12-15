package cat.projectefinal.nereidas.service;

import cat.projectefinal.nereidas.dto.register.LoginRequest;
import cat.projectefinal.nereidas.dto.register.RegisterRequest;
import cat.projectefinal.nereidas.dto.response.AuthResponse;
import cat.projectefinal.nereidas.entity.AppUser;
import cat.projectefinal.nereidas.entity.Role;
import cat.projectefinal.nereidas.repository.AppUserRepository;
import cat.projectefinal.nereidas.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public AuthService(AppUserRepository appUserRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserDetailsService userDetailsService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse register(RegisterRequest registerRequest) {
        if (appUserRepository.existsByUsername(registerRequest.username())) {
            throw new IllegalArgumentException("Username is already in use");
        }

        if (appUserRepository.existsByEmail(registerRequest.email())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        AppUser appUser = new AppUser();
        appUser.setUsername(registerRequest.username());
        appUser.setEmail(registerRequest.email());
        appUser.setPasswordHash(passwordEncoder.encode(registerRequest.password()));
        appUser.setRole(Role.DIVER);

        appUserRepository.save(appUser);

        UserDetails userDetails = userDetailsService.loadUserByUsername(appUser.getUsername());
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token, appUser.getUsername(), appUser.getPasswordHash());
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(),
                        loginRequest.password()
                )
        );

        AppUser appUser = appUserRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new IllegalStateException("Username not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(appUser.getUsername());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, appUser.getUsername(), appUser.getRole().name());
    }

}
