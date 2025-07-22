package com.wattagam.backend.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;


@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Table(name = "emotions")
public class Emotion {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "emotion_id", columnDefinition = "UUID")
    private UUID emotionId;

    @Column(name = "emotion_type", nullable = false, unique = true, length = 50)
    private String emotionType;
}