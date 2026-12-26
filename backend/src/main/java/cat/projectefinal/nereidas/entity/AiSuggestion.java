package cat.projectefinal.nereidas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Table(name = "ai_suggestions")
@NoArgsConstructor
@AllArgsConstructor
public class AiSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sighting_id", nullable = false)
    private Sighting sighting;

    @Setter
    @Column(name = "scientific_name", nullable = false)
    private String scientificName;

    @Setter
    @Column(name = "common_name")
    private String commonName;

    @Setter
    @Column(name = "confidence")
    private Double confidence;

    @Setter
    @Column(name = "is_primary", nullable = false)
    private Boolean isPrimary;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.isPrimary==null) {
            this.isPrimary=false;
        }
    }



}
