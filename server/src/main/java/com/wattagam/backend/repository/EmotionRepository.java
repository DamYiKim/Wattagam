package com.wattagam.backend.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wattagam.backend.domain.Emotion;

public interface EmotionRepository extends JpaRepository<Emotion, UUID> {
}