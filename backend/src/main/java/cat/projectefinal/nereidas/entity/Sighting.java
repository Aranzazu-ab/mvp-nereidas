package cat.projectefinal.nereidas.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name= "sightings")
@NoArgsConstructor
public class Sighting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser appUser;

    @Setter
    @Column(name = "photo_url", nullable = false, length = 300)
    private String photoUrl;

    @Setter
    @Column(name = "location", nullable = false, length = 300)
    private String location;

    @Setter
    @Column(name = "latitude")
    private Double latitude;

    @Setter
    @Column(name = "longitude")
    private Double longitude;

    @Setter
    @Column(name = "sighting_date", nullable = false)
    private LocalDate sightingDate;

    @Setter
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SightingStatus status;

    @Column (name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column (name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "sighting", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiSuggestion> suggestions = new ArrayList<>();

    public Sighting(AppUser appUser, String photoUrl, String location, LocalDate sightingDate, SightingStatus status) {
        this.appUser = appUser;
        this.photoUrl = photoUrl;
        this.location = location;
        this.sightingDate = sightingDate;
        this.status = SightingStatus.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
