package com.wattagam.backend.domain;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Emotion {
    @Id
    private UUID emotionId;
    private String emotionType;
}