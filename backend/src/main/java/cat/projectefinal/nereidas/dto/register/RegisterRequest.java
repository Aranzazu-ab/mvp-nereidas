package cat.projectefinal.nereidas.dto.register;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username cannot be blank")
        @Size(min = 5, max = 20, message = "Username must be between 5 and 20 characters")
        String username,

        @NotBlank(message = "Email cannot be blank")
        @Pattern(regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Email must have a valid domain")
        String email,

        @NotBlank (message = "Password cannot be blank")
        @Size(min = 6, max = 10, message = "Password must be between 6 and 10 characters")
        @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).*$",
        message = "Password most have at least a number, a Uppercase and a Lowercase")
        String password
) {
}
