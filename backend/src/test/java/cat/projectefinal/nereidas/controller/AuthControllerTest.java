package cat.projectefinal.nereidas.controller;

import cat.projectefinal.nereidas.dto.register.LoginRequest;
import cat.projectefinal.nereidas.dto.register.RegisterRequest;
import cat.projectefinal.nereidas.dto.response.AuthResponse;
import cat.projectefinal.nereidas.security.CustomUserDetailsService;
import cat.projectefinal.nereidas.security.JwtService;
import cat.projectefinal.nereidas.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void register_shouldReturn201AndAuthResponse_whenRequestIsValid() throws Exception {
        RegisterRequest request = new RegisterRequest("diver01", "diver01@test.com", "Pass1234");
        AuthResponse response = new AuthResponse("jwt-token", "diver01", "DIVER");

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.username").value("diver01"))
                .andExpect(jsonPath("$.role").value("DIVER"));

        verify(authService).register(request);
    }

    @Test
    void login_shouldReturn200AndAuthResponse_whenRequestIsValid() throws Exception {
        LoginRequest request = new LoginRequest("diver01", "Pass1234");
        AuthResponse response = new AuthResponse("jwt-token", "diver01", "DIVER");

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.username").value("diver01"))
                .andExpect(jsonPath("$.role").value("DIVER"));

        verify(authService).login(request);
    }

    @Test
    void register_shouldReturn400_whenPasswordExceedsMaxLength() throws Exception {
        RegisterRequest request = new RegisterRequest("diver01", "diver01@test.com", "Password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Fail validation"));

        verify(authService, never()).register(any());
    }

    @Test
    void register_shouldReturn400_whenPasswordDoesNotMeetPattern() throws Exception {
        RegisterRequest request = new RegisterRequest("diver01", "diver01@test.com", "password");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Fail validation"));

        verify(authService, never()).register(any());
    }

    @Test
    void register_shouldReturn400_whenUsernameIsTooShort() throws Exception {
        RegisterRequest request = new RegisterRequest("new", "diver01@test.com", "Pass1234");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Fail validation"));

        verify(authService, never()).register(any());
    }

    @Test
    void register_shouldReturn400_whenEmailIsInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest("diver01", "correo-invalido", "Pass1234");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Fail validation"));

        verify(authService, never()).register(any());
    }

    @Test
    void login_shouldReturn400_whenFieldsAreBlank() throws Exception {
        LoginRequest request = new LoginRequest("", "");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Fail validation"));

        verify(authService, never()).login(any());
    }

    @Test
    void login_shouldReturn401_whenBadCredentials() throws Exception {
        LoginRequest request = new LoginRequest("diver01", "Wrong123");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid credentials"));
    }
}
