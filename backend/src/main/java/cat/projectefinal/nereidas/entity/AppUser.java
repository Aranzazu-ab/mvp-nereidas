package cat.projectefinal.nereidas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name ="users")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    @Setter
    private String username;

    @Column(nullable = false,unique = true, length = 200)
    @Setter
    private String email;

    @Column(nullable = false)
    @Setter
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Setter
    @Column (nullable = false, length=10)
    private Role role;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = LocalDateTime.now();
    }
}
