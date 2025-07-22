package com.wattagam.backend.repository;

import com.wattagam.backend.domain.FrequentPlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FrequentPlaceRepository extends JpaRepository<FrequentPlace, UUID> {
    List<FrequentPlace> findByUserUserIdOrderByVisitCountDesc(UUID userId);
    Optional<FrequentPlace> findByUserUserIdAndPlaceName(UUID userId, String placeName);
}