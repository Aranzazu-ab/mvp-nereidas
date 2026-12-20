package cat.projectefinal.nereidas.service;

import cat.projectefinal.nereidas.dto.register.LoginRequest;
import cat.projectefinal.nereidas.dto.register.RegisterRequest;
import cat.projectefinal.nereidas.dto.response.AuthResponse;
import cat.projectefinal.nereidas.entity.AppUser;
import cat.projectefinal.nereidas.entity.Role;
import cat.projectefinal.nereidas.repository.AppUserRepository;
import cat.projectefinal.nereidas.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private AppUserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldCreateUserAndReturnToken() {
        RegisterRequest request = new RegisterRequest("new", "new@test.com", "Password123");
        when(userRepository.existsByUsername("new")).thenReturn(false);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("hashed");
        when(userDetailsService.loadUserByUsername("new")).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token123");

        AuthResponse response = authService.register(request);

        assertEquals("token123", response.token());
        assertEquals("new", response.username());
        assertEquals("DIVER", response.role());
        verify(userRepository).save(any(AppUser.class));
    }

    @Test
    void register_shouldThrowWhenUsernameExists() {
        RegisterRequest request = new RegisterRequest("exist", "x@test.com", "Password123");
        when(userRepository.existsByUsername("exist")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnTokenWhenCredentialsValid() {
        LoginRequest request = new LoginRequest("new", "Password123");
        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        user.setUsername("new");
        user.setRole(Role.DIVER);

        when(userRepository.findByUsername("new")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("new")).thenReturn(mock(UserDetails.class));
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("token123");

        AuthResponse response = authService.login(request);

        assertEquals("token123", response.token());
        assertEquals("DIVER", response.role());
        verify(authenticationManager).authenticate(any());
    }

    @Test
    void login_shouldThrowWhenBadCredentials() {
        LoginRequest request = new LoginRequest("new", "wrong");
        doThrow(new BadCredentialsException("bad")).when(authenticationManager).authenticate(any());
        assertThrows(BadCredentialsException.class, () -> authService.login(request));
    }
}
