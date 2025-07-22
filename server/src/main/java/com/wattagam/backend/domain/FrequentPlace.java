package com.wattagam.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "frequent_places")
public class FrequentPlace {

    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "place_id", columnDefinition = "UUID")
    private UUID placeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "latitude", columnDefinition = "DECIMAL(10, 8)")
    private Double latitude;

    @Column(name = "longitude", columnDefinition = "DECIMAL(11, 8)")
    private Double longitude;

    @Column(name = "place_name", length = 255)
    private String placeName;

    @Column(name = "visit_count", nullable = false)
    private Integer visitCount;

    @Column(name = "last_visited_at", nullable = false)
    private LocalDateTime lastVisitedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        if (this.visitCount == null) {
            this.visitCount = 1;
        }
        if (this.lastVisitedAt == null) {
            this.lastVisitedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void incrementVisitCount() {
        this.visitCount++;
        this.lastVisitedAt = LocalDateTime.now();
    }
}