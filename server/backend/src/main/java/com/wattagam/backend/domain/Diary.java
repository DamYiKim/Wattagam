package com.wattagam.backend.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Diary {

    @Id
    @GeneratedValue
    private UUID diaryId;

    private UUID userId;

    private String title;

    private String content;

    private String emotion;

    private LocalDate date;

    private double latitude;

    private double longitude;

    private boolean bookmark;

    private String googlePlace;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
