package com.wattagam.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "diary")
public class Diary {

    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "diary_id", columnDefinition = "UUID")
    private UUID diaryId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    private String title;

    private String content;

    @Column(name = "emotion", length = 50)
    private String emotion;

    private LocalDate date;

    private double latitude;

    private double longitude;

    private Boolean bookmark;

    private String googlePlace;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(name = "is_shared", nullable = false)
    private Boolean isShared;

    @Column(name = "share_url", length = 500)
    private String shareUrl;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
        if (isShared == null) {
            isShared = false;
        }
        if (bookmark == null) {
            bookmark = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}