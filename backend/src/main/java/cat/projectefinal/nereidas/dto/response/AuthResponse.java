package cat.projectefinal.nereidas.dto.response;

public record AuthResponse(
        String token,
        String username,
        String role
) {
}
