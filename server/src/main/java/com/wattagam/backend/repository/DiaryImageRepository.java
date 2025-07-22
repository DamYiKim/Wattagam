package com.wattagam.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.wattagam.backend.domain.DiaryImage;

@Repository
public interface DiaryImageRepository extends JpaRepository<DiaryImage, UUID> {
    List<DiaryImage> findAllByDiary_DiaryId(UUID diaryId);
}